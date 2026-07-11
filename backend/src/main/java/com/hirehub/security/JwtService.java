package com.hirehub.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

/**
 * Creates and validates JSON Web Tokens (JWTs).
 *
 * A JWT has 3 parts:  header.payload.signature
 *   - header:    algorithm (HS256)
 *   - payload:   "claims" — e.g. subject (the user's email), issuedAt, expiration, role
 *   - signature: HMAC of header+payload using our SECRET key
 *
 * Because the signature is verified with our secret, nobody can tamper with the payload.
 * The token is STATELESS: the server stores nothing — everything needed is inside the token.
 * That is exactly what makes JWT scale horizontally (any server instance can validate it).
 */
@Service
public class JwtService {

    @Value("${app.jwt.secret}")
    private String secret;

    @Value("${app.jwt.expiration-ms}")
    private long expirationMs;

    /** Build a token for a logged-in user (subject = email, plus a "role" claim). */
    public String generateToken(UserDetails user) {
        Map<String, Object> claims = new HashMap<>();
        user.getAuthorities().stream().findFirst()
                .ifPresent(a -> claims.put("role", a.getAuthority()));
        return Jwts.builder()
                .claims(claims)
                .subject(user.getUsername())                              // the email
                .issuedAt(new Date(System.currentTimeMillis()))
                .expiration(new Date(System.currentTimeMillis() + expirationMs))
                .signWith(signingKey())
                .compact();
    }

    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    /** True if the token belongs to this user AND is not expired. */
    public boolean isTokenValid(String token, UserDetails user) {
        final String username = extractUsername(token);
        return username.equals(user.getUsername()) && !isExpired(token);
    }

    // ---- internals ----

    private boolean isExpired(String token) {
        return extractClaim(token, Claims::getExpiration).before(new Date());
    }

    private <T> T extractClaim(String token, Function<Claims, T> resolver) {
        return resolver.apply(extractAllClaims(token));
    }

    private Claims extractAllClaims(String token) {
        return Jwts.parser()
                .verifyWith(signingKey())     // verifies the signature; throws if tampered/expired
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    private SecretKey signingKey() {
        // HS256 requires a key of at least 256 bits (32 bytes). Our configured secret is longer.
        return Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }
}
