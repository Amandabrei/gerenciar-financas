package com.gerenciar.financas.user.adapters.out.persistence.adapter;

import com.gerenciar.financas.user.adapters.out.persistence.entity.UserEntity;
import com.gerenciar.financas.user.adapters.out.persistence.repository.UserJpaRepository;
import com.gerenciar.financas.user.application.port.out.UserRepositoryPort;
import com.gerenciar.financas.user.core.model.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
public class UserPersistenceAdapter implements UserRepositoryPort {

    private static final Logger logger =
            LoggerFactory.getLogger(UserPersistenceAdapter.class);

    private final UserJpaRepository userJpaRepository;

    public UserPersistenceAdapter(UserJpaRepository userJpaRepository) {
        this.userJpaRepository = userJpaRepository;
    }

    @Override
    public User save(User user) {

        logger.info("Iniciando persistência de usuário.");

        UserEntity entity = UserEntity.fromDomain(user);
        UserEntity savedEntity = userJpaRepository.save(entity);

        logger.info("Usuário persistido com sucesso. ID: {}",
                savedEntity.getId());

        return savedEntity.toDomain();
    }

    @Override
    public List<User> findAll() {

        logger.info("Iniciando consulta de todos os usuários.");

        List<User> users = userJpaRepository.findAll()
                .stream()
                .map(UserEntity::toDomain)
                .toList();

        logger.info("Consulta de usuários concluída. Quantidade encontrada: {}",
                users.size());

        return users;
    }

    @Override
    public Optional<User> findById(UUID id) {

        logger.debug("Iniciando consulta de usuário por ID: {}", id);

        Optional<User> user = userJpaRepository.findById(id)
                .map(UserEntity::toDomain);

        if (user.isPresent()) {
            logger.debug("Usuário encontrado para o ID: {}", id);
        } else {
            logger.debug("Nenhum usuário encontrado para o ID: {}", id);
        }

        return user;
    }

    @Override
    public Optional<User> findByEmail(String email) {

        logger.debug("Iniciando consulta de usuário por e-mail.");

        Optional<User> user = userJpaRepository.findByEmail(email)
                .map(UserEntity::toDomain);

        if (user.isPresent()) {
            logger.debug("Usuário encontrado na consulta por e-mail.");
        } else {
            logger.debug("Nenhum usuário encontrado na consulta por e-mail.");
        }

        return user;
    }

    @Override
    public void deleteById(UUID id) {

        logger.info("Iniciando exclusão de usuário. ID: {}", id);

        userJpaRepository.deleteById(id);

        logger.info("Exclusão de usuário concluída. ID: {}", id);
    }
}
