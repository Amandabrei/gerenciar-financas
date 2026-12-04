package com.gerenciar.financas.transactions.adapter.out.user;

import com.gerenciar.financas.transactions.adapter.out.dto.UserResponse;
import com.gerenciar.financas.transactions.application.port.out.UserValidationPort;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import java.util.UUID;

@Component
public class UserValidationAdapter implements UserValidationPort {

    private static final Logger log =
            LoggerFactory.getLogger(UserValidationAdapter.class);

    private final RestClient restClient;

    public UserValidationAdapter(
            RestClient.Builder restClientBuilder,
            @Value("${services.user.base-url}") String userServiceBaseUrl,
            @Value("${services.user.client-username}") String username,
            @Value("${services.user.client-password}") String password) {

        this.restClient = restClientBuilder
                .baseUrl(userServiceBaseUrl)
                .defaultHeaders(headers -> headers.setBasicAuth(username, password))
                .build();
    }

    @Override
    public boolean userExists(UUID userId) {

        log.debug("Iniciando validação de existência do usuário no MS1.");

        try {
            UserResponse response = restClient.get()
                    .uri("/users/{id}", userId)
                    .retrieve()
                    .body(UserResponse.class);

            boolean exists = response != null
                    && userId.equals(response.getId());

            log.info(
                    "Validação de usuário concluída. Usuário encontrado: {}",
                    exists
            );

            return exists;

        } catch (RestClientResponseException exception) {

            if (exception.getStatusCode().value() == 404) {
                log.debug("Usuário não encontrado no MS1.");
                return false;
            }

            throw exception;
        }
    }
}
