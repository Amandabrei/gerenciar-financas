package com.gerenciar.financas.user.infrastructure.security;

import com.gerenciar.financas.user.application.service.JwtTokenService;
import com.gerenciar.financas.user.application.port.in.CreateUserUseCase;
import com.gerenciar.financas.user.core.model.User;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.UUID;

import org.springframework.mock.web.MockMultipartFile;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = {
        "security.service.username=ms2-service-test",
        "security.service.password=SenhaServico123!"
})
class UserSecurityIntegrationTest {

    private static final String USER_PASSWORD = "SenhaUsuario123";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private CreateUserUseCase createUserUseCase;

    @Autowired
    private JwtTokenService jwtTokenService;

    @Test
    void deveRetornar401QuandoUsuarioNaoEstiverAutenticado()
            throws Exception {

        User user = createUser();

        mockMvc.perform(get("/users/{id}", user.getId()))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void devePermitirConsultaDoProprioUsuario()
            throws Exception {

        User user = createUser();

        mockMvc.perform(get("/users/{id}", user.getId())
                        .header(HttpHeaders.AUTHORIZATION,
                                basicAuth(user.getEmail(), USER_PASSWORD)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(user.getId().toString()))
                .andExpect(jsonPath("$.email").value(user.getEmail()))
                .andExpect(jsonPath("$.password").doesNotExist());
    }

    @Test
    void deveRetornar403AoConsultarOutroUsuario()
            throws Exception {

        User authenticatedUser = createUser();
        User anotherUser = createUser();

        mockMvc.perform(get("/users/{id}", anotherUser.getId())
                        .header(HttpHeaders.AUTHORIZATION,
                                basicAuth(authenticatedUser.getEmail(),
                                        USER_PASSWORD)))
                .andExpect(status().isForbidden());
    }

    @Test
    void devePermitirAtualizacaoDoProprioUsuario()
            throws Exception {

        User user = createUser();

        mockMvc.perform(put("/users/{id}", user.getId())
                        .header(HttpHeaders.AUTHORIZATION,
                                basicAuth(user.getEmail(), USER_PASSWORD))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Nome Atualizado",
                                  "email": "%s"
                                }
                                """.formatted(user.getEmail())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Nome Atualizado"));
    }

    @Test
    void deveRetornar403AoAtualizarOutroUsuario()
            throws Exception {

        User authenticatedUser = createUser();
        User anotherUser = createUser();

        mockMvc.perform(put("/users/{id}", anotherUser.getId())
                        .header(HttpHeaders.AUTHORIZATION,
                                basicAuth(authenticatedUser.getEmail(),
                                        USER_PASSWORD))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Tentativa Indevida",
                                  "email": "%s"
                                }
                                """.formatted(anotherUser.getEmail())))
                .andExpect(status().isForbidden());
    }

    @Test
    void deveRetornar403AoExcluirOutroUsuario()
            throws Exception {

        User authenticatedUser = createUser();
        User anotherUser = createUser();

        mockMvc.perform(delete("/users/{id}", anotherUser.getId())
                        .header(HttpHeaders.AUTHORIZATION,
                                basicAuth(authenticatedUser.getEmail(),
                                        USER_PASSWORD)))
                .andExpect(status().isForbidden());
    }

    @Test
    void devePermitirExclusaoDoProprioUsuario()
            throws Exception {

        User user = createUser();

        mockMvc.perform(delete("/users/{id}", user.getId())
                        .header(HttpHeaders.AUTHORIZATION,
                                basicAuth(user.getEmail(), USER_PASSWORD)))
                .andExpect(status().isNoContent());
    }

    @Test
    void devePermitirListagemParaContaDeServico()
            throws Exception {

        mockMvc.perform(get("/users")
                        .header(HttpHeaders.AUTHORIZATION,
                                basicAuth("ms2-service-test",
                                        "SenhaServico123!")))
                .andExpect(status().isOk());
    }

    @Test
    void deveRetornar403QuandoUsuarioTentarListarTodosOsUsuarios()
            throws Exception {

        User user = createUser();

        mockMvc.perform(get("/users")
                        .header(HttpHeaders.AUTHORIZATION,
                                basicAuth(user.getEmail(), USER_PASSWORD)))
                .andExpect(status().isForbidden());
    }

    @Test
    void devePermitirCadastroSemAutenticacao()
            throws Exception {

        mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                              "name": "Novo Usuário",
                              "email": "novo-%s@email.com",
                              "password": "SenhaUsuario123"
                            }
                            """.formatted(UUID.randomUUID())))
                .andExpect(status().isCreated());
    }

    @Test
    void deveNegarImportacaoCsvParaUsuarioComum() throws Exception {

        User user = createUser();

        MockMultipartFile file = new MockMultipartFile(
                "file",
                "usuarios.csv",
                "text/csv",
                "name,email,password\nPedro,pedro.csv@email.com,Senha123"
                        .getBytes(StandardCharsets.UTF_8)
        );

        mockMvc.perform(multipart("/users/import")
                        .file(file)
                        .header(HttpHeaders.AUTHORIZATION,
                                basicAuth(user.getEmail(), USER_PASSWORD)))
                .andExpect(status().isForbidden());
    }

    @Test
    void devePermitirImportacaoCsvParaContaDeServico()
            throws Exception {

        MockMultipartFile file = new MockMultipartFile(
                "file",
                "usuarios.csv",
                "text/csv",
                "name,email,password\nMaria,maria.csv@email.com,Senha123"
                        .getBytes(StandardCharsets.UTF_8)
        );

        mockMvc.perform(multipart("/users/import")
                        .file(file)
                        .header(HttpHeaders.AUTHORIZATION,
                                basicAuth("ms2-service-test",
                                        "SenhaServico123!")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.successCount").value(1))
                .andExpect(jsonPath("$.failureCount").value(0));
    }

    @Test
    void deveRetornar401QuandoNaoAutenticadoTentarImportarCsv()
            throws Exception {

        MockMultipartFile file = new MockMultipartFile(
                "file",
                "usuarios.csv",
                "text/csv",
                "name,email,password\nJoao,joao.csv@email.com,Senha123"
                        .getBytes(StandardCharsets.UTF_8)
        );

        mockMvc.perform(multipart("/users/import")
                        .file(file))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void deveAutenticarUsuarioERetornarTokenJwt() throws Exception {

        User user = createUser();

        mockMvc.perform(post("/users/authenticate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                              "email": "%s",
                              "password": "%s"
                            }
                            """.formatted(user.getEmail(), USER_PASSWORD)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").isNotEmpty())
                .andExpect(jsonPath("$.tokenType").value("Bearer"))
                .andExpect(jsonPath("$.expiresIn").value(900))
                .andExpect(jsonPath("$.id").value(user.getId().toString()))
                .andExpect(jsonPath("$.email").value(user.getEmail()))
                .andExpect(jsonPath("$.name").value(user.getName()))
                .andExpect(jsonPath("$.password").doesNotExist());
    }

    @Test
    void deveRetornar401QuandoSenhaDoLoginEstiverIncorreta()
            throws Exception {

        User user = createUser();

        mockMvc.perform(post("/users/authenticate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                              "email": "%s",
                              "password": "SenhaIncorreta"
                            }
                            """.formatted(user.getEmail())))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void deveRetornar401QuandoEmailDoLoginNaoExistir()
            throws Exception {

        mockMvc.perform(post("/users/authenticate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                              "email": "inexistente@email.com",
                              "password": "SenhaUsuario123"
                            }
                            """))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void devePermitirConsultaDoProprioUsuarioComJwt()
            throws Exception {

        User user = createUser();
        String token = jwtTokenService.generateToken(user);

        mockMvc.perform(get("/users/{id}", user.getId())
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(user.getId().toString()))
                .andExpect(jsonPath("$.email").value(user.getEmail()));
    }

    @Test
    void deveRetornar403QuandoJwtTentarConsultarOutroUsuario()
            throws Exception {

        User authenticatedUser = createUser();
        User anotherUser = createUser();

        String token = jwtTokenService.generateToken(authenticatedUser);

        mockMvc.perform(get("/users/{id}", anotherUser.getId())
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isForbidden());
    }

    @Test
    void deveRetornar401QuandoTokenJwtEstiverAdulterado()
            throws Exception {

        User user = createUser();
        String token = jwtTokenService.generateToken(user);

        String[] tokenParts = token.split("\\.");

        String signature = tokenParts[2];

        String tamperedSignature =
                (signature.charAt(0) == 'A' ? "B" : "A")
                        + signature.substring(1);

        String tamperedToken = tokenParts[0]
                + "."
                + tokenParts[1]
                + "."
                + tamperedSignature;

        mockMvc.perform(get("/users/{id}", user.getId())
                        .header(HttpHeaders.AUTHORIZATION,
                                "Bearer " + tamperedToken))
                .andExpect(status().isUnauthorized());
    }

    private User createUser() {
        return createUserUseCase.createUser(
                "Usuário de Teste",
                "teste-" + UUID.randomUUID() + "@email.com",
                USER_PASSWORD
        );
    }

    private String basicAuth(String username, String password) {
        String credentials = username + ":" + password;

        return "Basic " + Base64.getEncoder().encodeToString(
                credentials.getBytes(StandardCharsets.UTF_8)
        );
    }
}
