package com.nicolas.chatapp.config;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtParser;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;

import java.nio.charset.StandardCharsets;
import java.util.Date;

@Slf4j
@Service
public class TokenProvider {

    private final SecretKey key;
    private final long jwtExpirationMs;
    private final JwtParser jwtParser;

    public TokenProvider(
            @Value("${jwt.secret:f74463f962b6695f98ad10c04084383f6b60bff0d52330285e3fbf934ddb5fc0ba5148ddf71d83d22096b62f24c55cd29749bb4f23bf5b2cc6c8dad0f44e6033}") String secretKey,
            @Value("${jwt.expiration-ms:3600000}") long jwtExpirationMs) {
        this.key = Keys.hmacShaKeyFor(secretKey.getBytes(StandardCharsets.UTF_8));
        this.jwtExpirationMs = jwtExpirationMs;
        this.jwtParser = Jwts.parser()
                .verifyWith(key)
                .build();
    }

    public String generateToken(Authentication authentication) {
        log.info("Generating token");
        return Jwts.builder()
                .issuer(JwtConstants.ISSUER)
                .issuedAt(new Date())
                .expiration(new Date(new Date().getTime() + jwtExpirationMs))
                .claim(JwtConstants.EMAIL, authentication.getName())
                .signWith(key, Jwts.SIG.HS256)
                .compact();
    }

    public Claims getClaimsFromToken(String jwt) {
        jwt = jwt.substring(JwtConstants.TOKEN_PREFIX.length());
        return jwtParser.parseSignedClaims(jwt).getPayload();
    }

}
