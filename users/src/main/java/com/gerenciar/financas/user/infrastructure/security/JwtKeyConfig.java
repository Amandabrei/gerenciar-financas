package com.gerenciar.financas.user.infrastructure.security;

import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jose.jwk.source.ImmutableJWKSet;
import com.nimbusds.jose.proc.SecurityContext;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.KeyFactory;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;

@Configuration
public class JwtKeyConfig {

    @Bean
    public JwtEncoder jwtEncoder(
            @Value("${security.jwt.private-key-path:${JWT_PRIVATE_KEY_PATH:}}")
            String privateKeyPath,
            @Value("${security.jwt.public-key-path:${JWT_PUBLIC_KEY_PATH:}}")
            String publicKeyPath,
            ResourceLoader resourceLoader
    ) throws Exception {

        RSAPrivateKey privateKey = readPrivateKey(
                resolveResource(privateKeyPath, resourceLoader)
        );

        RSAPublicKey publicKey = readPublicKey(
                resolveResource(publicKeyPath, resourceLoader)
        );

        RSAKey rsaKey = new RSAKey.Builder(publicKey)
                .privateKey(privateKey)
                .build();

        ImmutableJWKSet<SecurityContext> jwkSource =
                new ImmutableJWKSet<>(new JWKSet(rsaKey));

        return new NimbusJwtEncoder(jwkSource);
    }

    @Bean
    public JwtDecoder jwtDecoder(
            @Value("${security.jwt.public-key-path:${JWT_PUBLIC_KEY_PATH:}}")
            String publicKeyPath,
            ResourceLoader resourceLoader
    ) throws Exception {

        RSAPublicKey publicKey = readPublicKey(
                resolveResource(publicKeyPath, resourceLoader)
        );

        return NimbusJwtDecoder.withPublicKey(publicKey).build();
    }

    private Resource resolveResource(
            String path,
            ResourceLoader resourceLoader
    ) {
        if (path == null || path.isBlank()) {
            throw new IllegalStateException(
                    "Caminho da chave JWT não configurado."
            );
        }

        if (path.startsWith("classpath:") || path.startsWith("file:")) {
            return resourceLoader.getResource(path);
        }

        return new FileSystemResource(path);
    }

    private RSAPrivateKey readPrivateKey(Resource resource)
            throws Exception {

        String pem = readPem(resource);

        byte[] decoded = Base64.getDecoder().decode(
                pem.replace("-----BEGIN PRIVATE KEY-----", "")
                        .replace("-----END PRIVATE KEY-----", "")
                        .replaceAll("\\s", "")
        );

        PKCS8EncodedKeySpec keySpec =
                new PKCS8EncodedKeySpec(decoded);

        return (RSAPrivateKey) KeyFactory.getInstance("RSA")
                .generatePrivate(keySpec);
    }

    private RSAPublicKey readPublicKey(Resource resource)
            throws Exception {

        String pem = readPem(resource);

        byte[] decoded = Base64.getDecoder().decode(
                pem.replace("-----BEGIN PUBLIC KEY-----", "")
                        .replace("-----END PUBLIC KEY-----", "")
                        .replaceAll("\\s", "")
        );

        X509EncodedKeySpec keySpec =
                new X509EncodedKeySpec(decoded);

        return (RSAPublicKey) KeyFactory.getInstance("RSA")
                .generatePublic(keySpec);
    }

    private String readPem(Resource resource) throws IOException {
        try (var inputStream = resource.getInputStream()) {
            return new String(
                    inputStream.readAllBytes(),
                    StandardCharsets.UTF_8
            );
        }
    }
}
