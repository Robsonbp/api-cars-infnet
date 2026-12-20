package com.acme.cars.service;

import com.acme.cars.model.Usuario;
import com.auth0.jwt.JWT;
import com.auth0.jwt.JWTVerifier;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.interfaces.DecodedJWT;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Objects;

@Service
public class TokenService {
    private final String issuer;
    private final long expirationSeconds;
    private final Algorithm algorithm;
    private final JWTVerifier verifier;

    public TokenService(
            @Value("${jwt.secret}") String secret,
            @Value("${jwt.issuer}") String issuer,
            @Value("${jwt.expiration-seconds:3600}") long expirationSeconds) {
        if (secret == null || secret.isBlank()) {
            throw new IllegalArgumentException("A propriedade jwt.secret não pode estar vazia.");
        }
        if (expirationSeconds <= 0) {
            throw new IllegalArgumentException("A propriedade jwt.expiration-seconds deve ser maior que zero.");
        }
        this.issuer = issuer;
        this.expirationSeconds = expirationSeconds;
        this.algorithm = Algorithm.HMAC512(secret);
        this.verifier = JWT.require(this.algorithm)
                .withIssuer(this.issuer)
                .build();
    }

    public String generateToken(Usuario usuario) {
        Objects.requireNonNull(usuario, "Usuário não pode ser nulo.");
        Objects.requireNonNull(usuario.getId(), "ID do usuário não pode ser nulo.");

        Instant agora = Instant.now();
        return JWT.create()
                .withIssuer(issuer)
                .withSubject(usuario.getId().toString())
                .withIssuedAt(agora)
                .withExpiresAt(agora.plusSeconds(expirationSeconds))
                .withClaim("email", usuario.getEmail())
                .sign(algorithm);
    }

    public DecodedJWT validarToken(String token) {
        return verifier.verify(token);
    }
}