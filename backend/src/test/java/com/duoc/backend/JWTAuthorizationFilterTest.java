package com.duoc.backend;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.test.util.ReflectionTestUtils;
import static com.duoc.backend.Constants.TOKEN_BEARER_PREFIX;
import static com.duoc.backend.Constants.HEADER_AUTHORIZACION_KEY;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

import jakarta.servlet.FilterChain;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.Authentication;

class JWTAuthorizationFilterTest {

    private JWTAuthorizationFilter filter;

    private static final String TEST_SECRET =
            "01234567890123456789012345678901";

    @BeforeEach
    void setUp() {
        SecurityContextHolder.clearContext();
        filter = new JWTAuthorizationFilter();

        ReflectionTestUtils.setField(filter, "jwtSecret", TEST_SECRET);
    }

    // =========================
    // 1. JWT válido
    // =========================
    @Test
    void shouldAuthenticateValidJwt() throws Exception {

        MockHttpServletRequest request = new MockHttpServletRequest();
        MockHttpServletResponse response = new MockHttpServletResponse();
        FilterChain chain = new MockFilterChain();

        String token = JwtTestUtils.createToken(
                "test-user",
                List.of("ROLE_USER", "ROLE_ADMIN"),
                false
        );

        request.addHeader(HEADER_AUTHORIZACION_KEY, TOKEN_BEARER_PREFIX + token);

        filter.doFilter(request, response, chain);

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        assertNotNull(auth);
        assertEquals("test-user", auth.getPrincipal());
        assertEquals(2, auth.getAuthorities().size());
    }

    // =========================
    // 2. Header ausente
    // =========================
    @Test
    void shouldClearContextWhenHeaderMissing() throws Exception {

        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("user", null, List.of())
        );

        MockHttpServletRequest request = new MockHttpServletRequest();
        MockHttpServletResponse response = new MockHttpServletResponse();
        FilterChain chain = new MockFilterChain();

        filter.doFilter(request, response, chain);

        assertNull(SecurityContextHolder.getContext().getAuthentication());
    }

    // =========================
    // 3. JWT malformado
    // =========================
    @Test
    void shouldFailMalformedJwt() throws Exception {

        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader(HEADER_AUTHORIZACION_KEY,
                TOKEN_BEARER_PREFIX + "bad-token");

        MockHttpServletResponse response = new MockHttpServletResponse();

        filter.doFilter(request, response, new MockFilterChain());

        assertEquals(403, response.getStatus());
    }

    // =========================
    // 4. JWT expirado
    // =========================
    @Test
    void shouldFailExpiredJwt() throws Exception {

        String token = JwtTestUtils.createToken(
                "user",
                List.of("ROLE_USER"),
                true
        );

        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader(HEADER_AUTHORIZACION_KEY,
                TOKEN_BEARER_PREFIX + token);

        MockHttpServletResponse response = new MockHttpServletResponse();

        filter.doFilter(request, response, new MockFilterChain());

        assertEquals(403, response.getStatus());
    }
}
