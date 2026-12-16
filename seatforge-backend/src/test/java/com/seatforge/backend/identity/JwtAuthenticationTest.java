package com.seatforge.backend.identity;

import com.seatforge.backend.identity.service.JwtService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class JwtAuthenticationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtService jwtService;

    private static final String TEST_URL = "/api/v1/test/protected";

    @Test
    void requestWithoutTokenShouldReturn401() throws Exception {
        mockMvc.perform(get(TEST_URL))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void requestWithInvalidTokenShouldReturn401() throws Exception {
        mockMvc.perform(get(TEST_URL)
                        .header("Authorization", "Bearer invalid.token.here"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void validTokenShouldPassAuthentication() throws Exception {
        String token = jwtService.generateToken(
                1L,
                "test@seatforge.com"
        );

        mockMvc.perform(get(TEST_URL)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isNotFound());
    }
}
