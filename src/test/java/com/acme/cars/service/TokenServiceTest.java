package com.acme.cars.service;

import com.acme.cars.model.Usuario;
import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.IncorrectClaimException;
import com.auth0.jwt.exceptions.SignatureVerificationException;
import com.auth0.jwt.exceptions.TokenExpiredException;
import com.auth0.jwt.interfaces.DecodedJWT;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class TokenServiceTest {

    private static final String SECRET = "chave-secreta-somente-para-testes-unitarios-hmac512-123456";
    private static final String ISSUER = "ACME.COM";
    private static final long EXPIRACAO_SEGUNDOS = 3600L;

    private TokenService tokenService;

    @BeforeEach
    void setUp() {
        tokenService = new TokenService(SECRET, ISSUER, EXPIRACAO_SEGUNDOS);
    }

    @Test
    void deveGerarEValidarTokenComClaimsEsperadas() {
        Usuario usuario = criarUsuarioFake(1L, "wile@acme.com");

        String token = tokenService.generateToken(usuario);
        DecodedJWT decoded = tokenService.validarToken(token);

        assertEquals(ISSUER, decoded.getIssuer());
        assertEquals("1", decoded.getSubject());
        assertEquals("wile@acme.com", decoded.getClaim("email").asString());
        assertTrue(decoded.getExpiresAtAsInstant().isAfter(decoded.getIssuedAtAsInstant()));
    }

    @Test
    void deveRejeitarTokenExpirado() {
        String tokenExpirado = JWT.create()
                .withIssuer(ISSUER)
                .withSubject("1")
                .withIssuedAt(Instant.now().minusSeconds(120))
                .withExpiresAt(Instant.now().minusSeconds(60))
                .sign(Algorithm.HMAC512(SECRET));

        assertThrows(TokenExpiredException.class, () -> tokenService.validarToken(tokenExpirado));
    }

    @Test
    void deveRejeitarTokenAssinadoComOutroSegredo() {
        String tokenComOutroSegredo = JWT.create()
                .withIssuer(ISSUER)
                .withSubject("1")
                .withExpiresAt(Instant.now().plusSeconds(300))
                .sign(Algorithm.HMAC512("outro-segredo-diferente-para-teste-de-assinatura-123456"));

        assertThrows(SignatureVerificationException.class, () -> tokenService.validarToken(tokenComOutroSegredo));
    }

    @Test
    void deveRejeitarTokenDeOutroIssuer() {
        String tokenOutroIssuer = JWT.create()
                .withIssuer("OUTRO.ISSUER")
                .withSubject("1")
                .withExpiresAt(Instant.now().plusSeconds(300))
                .sign(Algorithm.HMAC512(SECRET));

        assertThrows(IncorrectClaimException.class, () -> tokenService.validarToken(tokenOutroIssuer));
    }

    @Test
    void deveFalharAoConstruirComConfiguracaoInvalida() {
        assertThrows(IllegalArgumentException.class, () -> new TokenService("   ", ISSUER, EXPIRACAO_SEGUNDOS));
        assertThrows(IllegalArgumentException.class, () -> new TokenService(SECRET, ISSUER, 0));
    }

    private Usuario criarUsuarioFake(Long id, String email) {
        Usuario usuario = mock(Usuario.class);
        when(usuario.getId()).thenReturn(id);
        when(usuario.getEmail()).thenReturn(email);
        return usuario;
    }
}
