package com.gerenciar.financas.transactions.application.service;

import com.gerenciar.financas.transactions.application.port.in.FindAccountBalanceUseCase;
import com.gerenciar.financas.transactions.application.port.out.UserValidationPort;
import com.gerenciar.financas.transactions.application.port.out.account.AccountFinancialInfo;
import com.gerenciar.financas.transactions.application.port.out.account.AccountFinancialPort;
import com.gerenciar.financas.transactions.core.exception.AccountNotFoundException;
import com.gerenciar.financas.transactions.core.exception.UserNotFoundException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.util.UUID;

public class FindAccountBalanceService implements FindAccountBalanceUseCase {

    private static final Logger log =
            LoggerFactory.getLogger(FindAccountBalanceService.class);

    private final AccountFinancialPort accountFinancialPort;
    private final UserValidationPort userValidationPort;

    public FindAccountBalanceService(
            AccountFinancialPort accountFinancialPort,
            UserValidationPort userValidationPort) {
        this.accountFinancialPort = accountFinancialPort;
        this.userValidationPort = userValidationPort;
    }

    @Override
    public BigDecimal findBalance(UUID userId) {

        log.info("Iniciando consulta de saldo da conta.");

        if (userId == null || !userValidationPort.userExists(userId)) {

            log.warn("Consulta de saldo não realizada: usuário não encontrado.");

            throw new UserNotFoundException(
                    "Usuário não encontrado para o identificador informado."
            );
        }

        log.debug("Usuário validado. Consultando informações da conta financeira.");

        AccountFinancialInfo financialInfo =
                accountFinancialPort.getAccountFinancialInfo(userId);

        if (financialInfo == null || financialInfo.balance() == null) {

            log.warn("Consulta de saldo não realizada: conta financeira não encontrada.");

            throw new AccountNotFoundException(
                    "Conta financeira não encontrada para o usuário informado."
            );
        }

        log.info("Consulta de saldo concluída com sucesso.");

        return financialInfo.balance();
    }
}
