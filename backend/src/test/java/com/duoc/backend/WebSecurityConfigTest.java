package com.duoc.backend;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(TestSecurityEndpointsController.class)
@AutoConfigureMockMvc(addFilters = true)
@Import({WebSecurityConfig.class, JWTAuthorizationFilter.class})
class WebSecurityConfigTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void shouldAllowProtectedWithValidJwt() throws Exception {

        String token = JwtTestUtils.createToken(
                "security-user",
                List.of("ROLE_USER"),
                false
        );

        mockMvc.perform(get("/private/test")
                        .header(Constants.HEADER_AUTHORIZACION_KEY,
                                Constants.TOKEN_BEARER_PREFIX + token))
                .andExpect(status().isOk());
    }

    @Test
    void shouldRejectMalformedJwt() throws Exception {

        mockMvc.perform(get("/private/test")
                        .header(Constants.HEADER_AUTHORIZACION_KEY,
                                Constants.TOKEN_BEARER_PREFIX + "bad"))
                .andExpect(status().isForbidden());
    }
}
