package com.gerenciar.financas.transactions.adapter.out.persistence;

import com.gerenciar.financas.transactions.adapter.out.persistence.entity.TransactionEntity;
import com.gerenciar.financas.transactions.adapter.out.persistence.mapper.TransactionMapper;
import com.gerenciar.financas.transactions.adapter.out.persistence.repository.SpringDataTransactionRepository;
import com.gerenciar.financas.transactions.application.port.out.TransactionRepositoryPort;
import com.gerenciar.financas.transactions.core.model.Transaction;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
public class TransactionPersistenceAdapter implements TransactionRepositoryPort {

    private static final Logger log =
            LoggerFactory.getLogger(TransactionPersistenceAdapter.class);

    private final SpringDataTransactionRepository repository;
    private final TransactionMapper mapper;

    public TransactionPersistenceAdapter(
            SpringDataTransactionRepository repository,
            TransactionMapper mapper
    ) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    public Transaction save(Transaction transaction) {

        log.info("Iniciando persistência de transação.");

        TransactionEntity entity = mapper.toEntity(transaction);
        TransactionEntity savedEntity = repository.save(entity);

        Transaction savedTransaction = mapper.toDomain(savedEntity);

        log.info(
                "Transação persistida com sucesso. ID: {}",
                savedTransaction.getId()
        );

        return savedTransaction;
    }

    @Override
    public Optional<Transaction> findById(UUID id) {

        log.debug("Iniciando consulta de transação por ID: {}", id);

        Optional<Transaction> transaction = repository.findById(id)
                .map(mapper::toDomain);

        log.debug(
                "Consulta de transação finalizada. Encontrada: {}",
                transaction.isPresent()
        );

        return transaction;
    }

    @Override
    public List<Transaction> findAllByOwnerId(UUID ownerId) {

        log.debug("Iniciando consulta de transações do usuário.");

        List<Transaction> transactions = repository
                .findAllByOwnerId(ownerId)
                .stream()
                .map(mapper::toDomain)
                .toList();

        log.info(
                "Consulta de transações finalizada. Registros encontrados: {}",
                transactions.size()
        );

        return transactions;
    }

    @Override
    public boolean existsByOriginalTransactionId(UUID originalTransactionId) {

        log.debug("Verificando existência de transação original.");

        boolean exists = repository.existsByOriginalTransactionId(
                originalTransactionId
        );

        log.debug(
                "Verificação de transação original finalizada. Encontrada: {}",
                exists
        );

        return exists;
    }
}
