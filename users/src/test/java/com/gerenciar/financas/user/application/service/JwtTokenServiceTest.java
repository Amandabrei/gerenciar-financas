package com.gerenciar.financas.user.application.service;

import com.gerenciar.financas.user.core.model.User;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class JwtTokenServiceTest {

    @Autowired
    private JwtTokenService jwtTokenService;

    @Autowired
    private JwtDecoder jwtDecoder;

    @Test
    void deveGerarTokenComClaimsCorretasEAssinaturaValida() {

        UUID userId = UUID.randomUUID();

        User user = new User(
                userId,
                "Usuário Teste",
                "teste@email.com",
                "senha"
        );

        String token = jwtTokenService.generateToken(user);

        Jwt decodedToken = jwtDecoder.decode(token);

        assertEquals(userId.toString(), decodedToken.getSubject());
        assertEquals(
                "gerenciar-financas-users",
                decodedToken.getClaimAsString("iss")
        );
        assertEquals("USER", decodedToken.getClaimAsStringList("roles").get(0));
        assertNotNull(decodedToken.getIssuedAt());
        assertNotNull(decodedToken.getExpiresAt());

        assertEquals(
                900,
                Duration.between(
                        decodedToken.getIssuedAt(),
                        decodedToken.getExpiresAt()
                ).getSeconds()
        );
    }

    @Test
    void deveInformarValidadeDe900Segundos() {
        assertEquals(900, jwtTokenService.getExpiration());
    }
}
