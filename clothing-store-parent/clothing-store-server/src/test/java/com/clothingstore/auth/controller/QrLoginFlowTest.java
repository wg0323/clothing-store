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

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class QrLoginFlowTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void should_login_web_when_app_confirms_qr() throws Exception {
        String accessToken = login("alice", "Alice@123456");

        JsonNode created = postJson("/api/auth/qr/sessions", null, null);
        String ticket = created.get("ticket").asText();
        String secret = created.get("secret").asText();

        mockMvc.perform(get("/api/auth/qr/sessions/{ticket}", ticket).header("X-QR-Secret", secret))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("WAITING"));

        mockMvc.perform(post("/api/auth/qr/sessions/{ticket}/scan", ticket)
                        .header("Authorization", "Bearer " + accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"device\":\"Pixel 10 Pro XL Android 16\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.webAgent").isNotEmpty());

        mockMvc.perform(post("/api/auth/qr/sessions/{ticket}/confirm", ticket)
                        .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/auth/qr/sessions/{ticket}", ticket).header("X-QR-Secret", secret))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("CONFIRMED"))
                .andExpect(jsonPath("$.data.nickname").value("alice"));

        MvcResult exchange = mockMvc.perform(post("/api/auth/qr/sessions/{ticket}/exchange", ticket)
                        .header("X-QR-Secret", secret))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.nickname").value("alice"))
                .andReturn();

        Cookie[] cookies = exchange.getResponse().getCookies();
        mockMvc.perform(get("/api/auth/me").cookie(cookies))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.username").value("alice"));

        mockMvc.perform(post("/api/auth/qr/sessions/{ticket}/exchange", ticket)
                        .header("X-QR-Secret", secret))
                .andExpect(status().isNotFound());
    }

    @Test
    void should_reject_when_exchange_with_wrong_secret() throws Exception {
        String accessToken = login("alice", "Alice@123456");
        JsonNode created = postJson("/api/auth/qr/sessions", null, null);
        String ticket = created.get("ticket").asText();

        mockMvc.perform(post("/api/auth/qr/sessions/{ticket}/scan", ticket)
                        .header("Authorization", "Bearer " + accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"device\":\"Pixel 10 Pro XL Android 16\"}"))
                .andExpect(status().isOk());
        mockMvc.perform(post("/api/auth/qr/sessions/{ticket}/confirm", ticket)
                        .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/auth/qr/sessions/{ticket}/exchange", ticket)
                        .header("X-QR-Secret", "not-the-secret"))
                .andExpect(status().isForbidden());
    }

    @Test
    void should_reject_when_other_user_confirms() throws Exception {
        String aliceToken = login("alice", "Alice@123456");
        String bobToken = login("bob", "Bob@123456");
        JsonNode created = postJson("/api/auth/qr/sessions", null, null);
        String ticket = created.get("ticket").asText();

        mockMvc.perform(post("/api/auth/qr/sessions/{ticket}/scan", ticket)
                        .header("Authorization", "Bearer " + aliceToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"device\":\"Pixel 10 Pro XL Android 16\"}"))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/auth/qr/sessions/{ticket}/confirm", ticket)
                        .header("Authorization", "Bearer " + bobToken))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value(40902));
    }

    @Test
    void should_reject_when_scan_without_token() throws Exception {
        JsonNode created = postJson("/api/auth/qr/sessions", null, null);
        String ticket = created.get("ticket").asText();

        mockMvc.perform(post("/api/auth/qr/sessions/{ticket}/scan", ticket)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"device\":\"Pixel 10 Pro XL Android 16\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void should_return_unauthorized_when_no_cookie() throws Exception {
        mockMvc.perform(get("/api/auth/me")).andExpect(status().isUnauthorized());
    }

    private String login(String username, String password) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new LoginBody(username, password))))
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

    private record LoginBody(String username, String password) {
    }
}
