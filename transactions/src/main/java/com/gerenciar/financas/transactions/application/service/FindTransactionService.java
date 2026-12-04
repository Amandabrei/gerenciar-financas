package com.gerenciar.financas.transactions.application.service;

import com.gerenciar.financas.transactions.application.port.in.FindTransactionUseCase;
import com.gerenciar.financas.transactions.application.port.out.TransactionRepositoryPort;
import com.gerenciar.financas.transactions.core.enums.TransactionType;
import com.gerenciar.financas.transactions.core.model.Transaction;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class FindTransactionService implements FindTransactionUseCase {

    private static final Logger log =
            LoggerFactory.getLogger(FindTransactionService.class);

    private final TransactionRepositoryPort transactionRepositoryPort;

    public FindTransactionService(
            TransactionRepositoryPort transactionRepositoryPort) {
        this.transactionRepositoryPort = transactionRepositoryPort;
    }

    @Override
    public Optional<Transaction> findById(UUID transactionId) {

        log.debug("Iniciando consulta de transação por identificador.");

        Optional<Transaction> transaction =
                transactionRepositoryPort.findById(transactionId);

        log.info(
                "Consulta de transação concluída. Registro encontrado: {}",
                transaction.isPresent()
        );

        return transaction;
    }

    @Override
    public List<Transaction> findAllByOwnerId(
            UUID ownerId,
            LocalDateTime startDate,
            LocalDateTime endDate,
            TransactionType type) {

        log.debug("Iniciando consulta de transações com filtros.");

        List<Transaction> transactions = transactionRepositoryPort
                .findAllByOwnerId(ownerId)
                .stream()
                .filter(transaction ->
                        startDate == null ||
                                !transaction.getCreatedAt().isBefore(startDate))
                .filter(transaction ->
                        endDate == null ||
                                !transaction.getCreatedAt().isAfter(endDate))
                .filter(transaction ->
                        type == null || transaction.getType() == type)
                .toList();

        log.info(
                "Consulta de transações concluída. Registros encontrados: {}",
                transactions.size()
        );

        return transactions;
    }
}
