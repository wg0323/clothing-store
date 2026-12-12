package com.clothingstore.auth.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class QrLoginFlowTest {

    private static final String DEVICE_ID = "test-device-0001";
    private static final String WEB_COOKIE = "__Secure-co_rt_web";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void should_login_web_when_app_confirms_qr() throws Exception {
        String accessToken = appLogin("alice", "Alice@123456");

        JsonNode created = postJson("/api/auth/qr/sessions", null, null);
        String ticket = created.get("ticket").asText();
        String secret = created.get("secret").asText();

        mockMvc.perform(get("/api/auth/qr/sessions/{ticket}", ticket).header("X-QR-Secret", secret))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("WAITING"));

        mockMvc.perform(scan(ticket, accessToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.webAgent").isNotEmpty());

        mockMvc.perform(post("/api/app/qr/{ticket}/confirm", ticket)
                        .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/auth/qr/sessions/{ticket}", ticket).header("X-QR-Secret", secret))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("CONFIRMED"))
                .andExpect(jsonPath("$.data.nickname").value("alice"));

        MvcResult exchange = mockMvc.perform(post("/api/auth/qr/sessions/{ticket}/exchange", ticket)
                        .header("X-QR-Secret", secret))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.user.nickname").value("alice"))
                .andExpect(jsonPath("$.data.accessToken").isNotEmpty())
                .andReturn();

        Cookie refreshCookie = exchange.getResponse().getCookie(WEB_COOKIE);
        assertNotNull(refreshCookie, "兑换成功必须写入 web refresh Cookie");
        assertEquals("/api/web/auth", refreshCookie.getPath());

        String webAccessToken = objectMapper.readTree(exchange.getResponse().getContentAsString())
                .get("data").get("accessToken").asText();
        mockMvc.perform(get("/api/auth/me").header("Authorization", "Bearer " + webAccessToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.username").value("alice"));

        mockMvc.perform(post("/api/auth/qr/sessions/{ticket}/exchange", ticket)
                        .header("X-QR-Secret", secret))
                .andExpect(status().isNotFound());
    }

    @Test
    void should_reject_app_path_when_token_belongs_to_web() throws Exception {
        String appToken = appLogin("alice", "Alice@123456");
        JsonNode created = postJson("/api/auth/qr/sessions", null, null);
        String ticket = created.get("ticket").asText();
        String secret = created.get("secret").asText();

        mockMvc.perform(scan(ticket, appToken)).andExpect(status().isOk());
        mockMvc.perform(post("/api/app/qr/{ticket}/confirm", ticket)
                        .header("Authorization", "Bearer " + appToken))
                .andExpect(status().isOk());
        MvcResult exchange = mockMvc.perform(post("/api/auth/qr/sessions/{ticket}/exchange", ticket)
                        .header("X-QR-Secret", secret))
                .andExpect(status().isOk())
                .andReturn();
        String webToken = objectMapper.readTree(exchange.getResponse().getContentAsString())
                .get("data").get("accessToken").asText();

        mockMvc.perform(post("/api/app/qr/{ticket}/cancel", ticket)
                        .header("Authorization", "Bearer " + webToken))
                .andExpect(status().isForbidden());
    }

    @Test
    void should_reject_password_login_when_web_client_has_no_grant() throws Exception {
        mockMvc.perform(post("/api/web/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new LoginBody("password", "alice", "Alice@123456", DEVICE_ID))))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value(40108));
    }

    @Test
    void should_reject_when_exchange_with_wrong_secret() throws Exception {
        String accessToken = appLogin("alice", "Alice@123456");
        JsonNode created = postJson("/api/auth/qr/sessions", null, null);
        String ticket = created.get("ticket").asText();

        mockMvc.perform(scan(ticket, accessToken)).andExpect(status().isOk());
        mockMvc.perform(post("/api/app/qr/{ticket}/confirm", ticket)
                        .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/auth/qr/sessions/{ticket}/exchange", ticket)
                        .header("X-QR-Secret", "not-the-secret"))
                .andExpect(status().isForbidden());
    }

    @Test
    void should_reject_when_other_user_confirms() throws Exception {
        String aliceToken = appLogin("alice", "Alice@123456");
        String bobToken = appLogin("bob", "Bob@123456");
        JsonNode created = postJson("/api/auth/qr/sessions", null, null);
        String ticket = created.get("ticket").asText();

        mockMvc.perform(scan(ticket, aliceToken)).andExpect(status().isOk());

        mockMvc.perform(post("/api/app/qr/{ticket}/confirm", ticket)
                        .header("Authorization", "Bearer " + bobToken))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value(40902));
    }

    @Test
    void should_reject_when_scan_without_token() throws Exception {
        JsonNode created = postJson("/api/auth/qr/sessions", null, null);
        String ticket = created.get("ticket").asText();

        mockMvc.perform(scan(ticket, null)).andExpect(status().isUnauthorized());
    }

    @Test
    void should_reject_when_password_wrong() throws Exception {
        mockMvc.perform(post("/api/app/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new LoginBody("password", "alice", "wrong-password", DEVICE_ID))))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value(40104));
    }

    @Test
    void should_return_unauthorized_when_no_token() throws Exception {
        mockMvc.perform(get("/api/auth/me")).andExpect(status().isUnauthorized());
    }

    private MockHttpServletRequestBuilder scan(String ticket, String token) {
        var request = post("/api/app/qr/{ticket}/scan", ticket)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"device\":\"Pixel 10 Pro XL Android 16\"}");
        if (token != null) {
            request.header("Authorization", "Bearer " + token);
        }
        return request;
    }

    private String appLogin(String username, String password) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/app/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new LoginBody("password", username, password, DEVICE_ID))))
                .andExpect(status().isOk())
                .andReturn();
        return objectMapper.readTree(result.getResponse().getContentAsString())
                .get("data").get("accessToken").asText();
    }

    private JsonNode postJson(String path, String body, String token) throws Exception {
        var request = post(path).contentType(MediaType.APPLICATION_JSON);
        if (token != null) {
            request.header("Authorization", "Bearer " + token);
        }
        MvcResult result = mockMvc.perform(request)
                .andExpect(status().isOk())
                .andReturn();
        return objectMapper.readTree(result.getResponse().getContentAsString()).get("data");
    }

    private record LoginBody(String grantType, String username, String password, String deviceId) {
    }
}
