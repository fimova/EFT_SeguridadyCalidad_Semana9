package com.duoc.backend;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.List;

public class JwtTestUtils {

    private static final String SECRET =
            "01234567890123456789012345678901"; // 32 bytes OK

    public static SecretKey key() {
        return Keys.hmacShaKeyFor(SECRET.getBytes());
    }

    public static String createToken(String user, List<String> roles, boolean expired) {

        long now = System.currentTimeMillis();

        return Jwts.builder()
                .subject(user)
                .claim("authorities", roles)
                .issuedAt(new Date(now))
                .expiration(new Date(expired ? now - 10000 : now + 60000))
                .signWith(key(), Jwts.SIG.HS256)
                .compact();
    }
}
