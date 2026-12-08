package com.clothingstore.auth.store;

import cn.hutool.crypto.digest.DigestUtil;
import com.clothingstore.auth.enums.QrStatus;
import com.clothingstore.auth.store.QrSessionStore.ExchangeResult;
import com.clothingstore.auth.store.QrSessionStore.Transition;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.redis.core.StringRedisTemplate;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

@SpringBootTest
class QrSessionStoreTest {

    private static final long ALICE = 1L;
    private static final long BOB = 2L;
    private static final String SECRET = "test-secret-value";
    private static final Duration TTL = Duration.ofSeconds(120);
    private static final Duration CONFIRM_TTL = Duration.ofSeconds(30);

    @Autowired
    private QrSessionStore sessionStore;

    @Autowired
    private StringRedisTemplate redisTemplate;

    @Test
    void should_reach_confirmed_when_scan_and_confirm() {
        String ticket = createSession();

        assertEquals(Transition.OK, sessionStore.scan(ticket, ALICE, "Pixel 10 Pro XL", "10.0.0.2"));
        assertEquals(Transition.OK, sessionStore.confirm(ticket, ALICE, CONFIRM_TTL));

        QrSessionStore.QrSession session = sessionStore.read(ticket);
        assertEquals(QrStatus.CONFIRMED, session.status());
        assertEquals(ALICE, session.userId());
        assertEquals("Pixel 10 Pro XL", session.device());
    }

    @Test
    void should_reject_when_scanned_by_another_user() {
        String ticket = createSession();
        sessionStore.scan(ticket, ALICE, "Pixel", "10.0.0.2");

        assertEquals(Transition.SCANNED_BY_OTHER, sessionStore.scan(ticket, BOB, "Mi 15", "10.0.0.3"));
        assertEquals(Transition.SCANNED_BY_OTHER, sessionStore.confirm(ticket, BOB, CONFIRM_TTL));
    }

    @Test
    void should_be_idempotent_when_same_user_scans_and_confirms() {
        String ticket = createSession();

        assertEquals(Transition.OK, sessionStore.scan(ticket, ALICE, "Pixel", "10.0.0.2"));
        assertEquals(Transition.OK, sessionStore.scan(ticket, ALICE, "Pixel", "10.0.0.2"));
        assertEquals(Transition.OK, sessionStore.confirm(ticket, ALICE, CONFIRM_TTL));
        assertEquals(Transition.OK, sessionStore.confirm(ticket, ALICE, CONFIRM_TTL));
    }

    @Test
    void should_return_not_found_when_session_expired() {
        String ticket = createSession();
        redisTemplate.delete("cs:auth:qr:" + ticket);

        assertNull(sessionStore.read(ticket));
        assertEquals(Transition.NOT_FOUND, sessionStore.scan(ticket, ALICE, "Pixel", "10.0.0.2"));
        assertEquals(Transition.NOT_FOUND, sessionStore.confirm(ticket, ALICE, CONFIRM_TTL));
    }

    @Test
    void should_reject_when_canceled() {
        String ticket = createSession();
        sessionStore.scan(ticket, ALICE, "Pixel", "10.0.0.2");

        assertEquals(Transition.OK, sessionStore.cancel(ticket, ALICE));
        assertEquals(QrStatus.CANCELED, sessionStore.read(ticket).status());
        assertEquals(Transition.STATE_CONFLICT, sessionStore.confirm(ticket, ALICE, CONFIRM_TTL));
    }

    @Test
    void should_forbid_when_exchange_with_wrong_secret() {
        String ticket = createSession();
        sessionStore.scan(ticket, ALICE, "Pixel", "10.0.0.2");
        sessionStore.confirm(ticket, ALICE, CONFIRM_TTL);

        ExchangeResult result = sessionStore.exchange(ticket, DigestUtil.sha256Hex("wrong"));
        assertEquals(Transition.FORBIDDEN, result.transition());
        assertEquals(QrStatus.CONFIRMED, sessionStore.read(ticket).status());
    }

    @Test
    void should_consume_once_when_exchange_twice() {
        String ticket = createSession();
        sessionStore.scan(ticket, ALICE, "Pixel", "10.0.0.2");
        sessionStore.confirm(ticket, ALICE, CONFIRM_TTL);

        ExchangeResult first = sessionStore.exchange(ticket, DigestUtil.sha256Hex(SECRET));
        ExchangeResult second = sessionStore.exchange(ticket, DigestUtil.sha256Hex(SECRET));

        assertEquals(Transition.OK, first.transition());
        assertEquals(ALICE, first.userId());
        assertEquals(Transition.NOT_FOUND, second.transition());
    }

    @Test
    void should_exchange_exactly_once_when_20_threads_race() throws Exception {
        String ticket = createSession();
        sessionStore.scan(ticket, ALICE, "Pixel", "10.0.0.2");
        sessionStore.confirm(ticket, ALICE, CONFIRM_TTL);

        int threads = 20;
        ExecutorService pool = Executors.newFixedThreadPool(threads);
        CountDownLatch start = new CountDownLatch(1);
        List<Future<Transition>> futures = new ArrayList<>();
        try {
            for (int i = 0; i < threads; i++) {
                Callable<Transition> task = () -> {
                    start.await();
                    return sessionStore.exchange(ticket, DigestUtil.sha256Hex(SECRET)).transition();
                };
                futures.add(pool.submit(task));
            }
            start.countDown();
            int success = 0;
            for (Future<Transition> future : futures) {
                if (future.get() == Transition.OK) {
                    success++;
                }
            }
            assertEquals(1, success);
        } finally {
            pool.shutdownNow();
        }
    }

    private String createSession() {
        String ticket = "test-" + UUID.randomUUID();
        sessionStore.create(ticket, DigestUtil.sha256Hex(SECRET), "Chrome 141 · Windows", "10.0.0.*", TTL);
        return ticket;
    }
}
