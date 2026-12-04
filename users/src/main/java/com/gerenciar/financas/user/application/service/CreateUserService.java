package com.gerenciar.financas.user.application.service;

import com.gerenciar.financas.user.application.port.in.CreateUserUseCase;
import com.gerenciar.financas.user.application.port.out.UserRepositoryPort;
import com.gerenciar.financas.user.core.exception.EmailAlreadyExistsException;
import com.gerenciar.financas.user.core.model.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Locale;

@Service
public class CreateUserService implements CreateUserUseCase {

    private static final Logger logger =
            LoggerFactory.getLogger(CreateUserService.class);

    private final UserRepositoryPort userRepositoryPort;
    private final PasswordEncoder passwordEncoder;

    public CreateUserService(
            UserRepositoryPort userRepositoryPort,
            PasswordEncoder passwordEncoder) {

        this.userRepositoryPort = userRepositoryPort;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public User createUser(String name, String email, String password) {

        logger.info("Iniciando processo de cadastro de usuário.");

        email = email.trim().toLowerCase(Locale.ROOT);

        userRepositoryPort.findByEmail(email)
                .ifPresent(user -> {
                    logger.warn("Cadastro não realizado: e-mail já cadastrado.");
                    throw new EmailAlreadyExistsException(
                            "Já existe um usuário cadastrado com este e-mail"
                    );
                });

        String encodedPassword = passwordEncoder.encode(password);

        User user = new User(
                null,
                name,
                email,
                encodedPassword
        );

        User savedUser = userRepositoryPort.save(user);

        logger.info("Cadastro de usuário concluído com sucesso. ID: {}",
                savedUser.getId());

        return savedUser;
    }
}
