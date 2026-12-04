package com.gerenciar.financas.transactions.adapter.out.account;

import com.gerenciar.financas.transactions.application.port.out.account.AccountFinancialInfo;
import com.gerenciar.financas.transactions.application.port.out.account.AccountFinancialPort;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.UUID;

@Component
public class AccountFinancialAdapter implements AccountFinancialPort {

    private static final Logger log =
            LoggerFactory.getLogger(AccountFinancialAdapter.class);

    private final RestClient restClient;

    public AccountFinancialAdapter(
            RestClient.Builder restClientBuilder,
            @Value("${services.account.base-url}") String accountBaseUrl) {

        this.restClient = restClientBuilder
                .baseUrl(accountBaseUrl)
                .build();
    }

    @Override
    public AccountFinancialInfo getAccountFinancialInfo(UUID userId) {

        log.info("Iniciando consulta de informações da conta financeira.");

        AccountResponse account = findAccount(userId);

        if (account == null) {
            log.warn("Conta financeira não encontrada na consulta.");
            return null;
        }

        AccountFinancialInfo accountInfo = new AccountFinancialInfo(
                account.balance(),
                account.dailyLimit(),
                account.transactionLimit(),
                account.dailySpent()
        );

        log.info("Consulta de informações da conta financeira concluída.");

        return accountInfo;
    }

    @Override
    public void updateBalance(UUID userId, BigDecimal newBalance) {

        log.info("Iniciando atualização da conta financeira.");

        AccountResponse account = findAccount(userId);

        if (account == null || account.id() == null || account.id().isBlank()) {

            log.warn(
                    "Atualização não realizada: conta financeira não encontrada."
            );

            throw new IllegalStateException(
                    "Conta financeira não encontrada para atualizar o saldo."
            );
        }

        restClient.patch()
                .uri("/{id}", account.id())
                .body(new BalanceUpdateRequest(newBalance))
                .retrieve()
                .toBodilessEntity();

        log.info("Atualização da conta financeira concluída com sucesso.");
    }

    private AccountResponse findAccount(UUID userId) {

        log.debug("Iniciando consulta à API externa de contas.");

        AccountResponse[] accounts;

        try {
            accounts = restClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .queryParam("userId", userId)
                            .build())
                    .retrieve()
                    .body(AccountResponse[].class);

        } catch (RestClientResponseException exception) {

            if (exception.getStatusCode().value() == 404) {
                return null;
            }

            throw exception;
        }

        if (accounts == null || accounts.length == 0) {
            return null;
        }

        AccountResponse account = Arrays.stream(accounts)
                .filter(item -> userId.toString().equals(item.userId()))
                .findFirst()
                .orElse(null);

        log.debug(
                "Consulta à API externa de contas finalizada. Conta encontrada: {}",
                account != null
        );

        return account;
    }

    public record AccountResponse(
            String userId,
            BigDecimal balance,
            BigDecimal dailyLimit,
            BigDecimal transactionLimit,
            BigDecimal dailySpent,
            String id
    ) {
    }

    public record BalanceUpdateRequest(BigDecimal balance) {
    }
}
