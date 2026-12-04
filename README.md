# API de Gestão Financeira

Projeto desenvolvido como parte do programa **BECA Bradesco – Java Beginner**, com mentoria da **NTT DATA**, com o objetivo de construir uma aplicação de gestão financeira utilizando arquitetura de microsserviços e tecnologias modernas.

A aplicação permite o gerenciamento de usuários e operações financeiras, incluindo depósitos, saques, transferências, compras, consulta de saldo, conversão de moedas, análises e relatórios. Possui também uma interface web para interação com as funcionalidades do sistema.

## 1. Visão geral

O projeto é organizado em três componentes principais:

### Frontend – Gerenciar Finanças
Aplicação web desenvolvida com React e TypeScript, responsável pela interface do usuário e pela comunicação com os microsserviços.

Principais funcionalidades:
- Cadastro e autenticação de usuários.
- Visualização do dashboard financeiro.
- Consulta de saldo e movimentações.
- Realização de operações financeiras.
- Visualização de gráficos e análises.
- Consulta e acompanhamento de transações.

### MS1 – User Service
Microsserviço responsável pelo gerenciamento de usuários.

Principais funcionalidades:
- Cadastro de usuários.
- Consulta, atualização e exclusão de usuários.
- Autenticação de usuários.
- Emissão de tokens JWT para autenticação na aplicação.
- Persistência dos dados em banco PostgreSQL.

### MS2 – Transactions
Microsserviço responsável pelas operações financeiras.

Principais funcionalidades:
- Depósitos.
- Saques.
- Transferências entre usuários.
- Compras.
- Consulta de saldo.
- Histórico de transações.
- Conversão de moedas.
- Análises financeiras.
- Exportação de relatórios em CSV.

O MS2 utiliza integrações externas para consulta e atualização de informações financeiras.

## 2. Tecnologias utilizadas

### Backend
- Java 25
- Spring Boot 4
- Spring Data JPA
- Spring Security
- Spring Security OAuth2 Resource Server
- JWT (JSON Web Token)
- RSA (chaves pública e privada)
- PostgreSQL 16
- Maven
- Flyway
- JUnit 5
- Mockito
- Swagger / OpenAPI

### Frontend
- React 19
- TypeScript
- Vite 8
- Material UI (MUI)
- Axios
- React Router
- Recharts
- ESLint

### Infraestrutura
- Docker
- Docker Compose
- PostgreSQL
- Rancher Desktop (ambiente local utilizado no desenvolvimento)

### APIs externas
- MockAPI – consulta e atualização de informações de saldo.
- BrasilAPI – consulta de cotações de moedas.

## 3. Arquitetura

O projeto utiliza arquitetura de microsserviços com separação de responsabilidades e arquitetura hexagonal no backend.

Cada microsserviço possui seu próprio banco de dados PostgreSQL, mantendo o isolamento e a responsabilidade sobre seus respectivos dados.

**Fluxo geral da aplicação:**

1. O usuário acessa o frontend.
2. O frontend realiza a autenticação no MS1.
3. O MS1 valida as credenciais e emite um JWT assinado com RSA.
4. O frontend utiliza o token para acessar os endpoints protegidos do MS2.
5. O MS2 valida o JWT utilizando a chave pública.
6. Quando necessário, o MS2 consulta o MS1 utilizando autenticação técnica Basic Auth.
7. O MS2 acessa as integrações externas para operações de saldo e cotação.

A comunicação entre os componentes é realizada por chamadas HTTP síncronas.

## 4. Estrutura do projeto

```text
gerenciar-financas/
│
├── frontend/
│   ├── src/
│   ├── public/
│   ├── package.json
│   ├── package-lock.json
│   ├── vite.config.ts
│   └── ...
│
├── users/
│   ├── src/
│   ├── keys/
│   ├── Dockerfile
│   ├── pom.xml
│   └── mvnw
│
├── transactions/
│   ├── src/
│   ├── certs/
│   ├── Dockerfile
│   ├── pom.xml
│   └── mvnw
│
├── examples/
│
├── docker-compose.yml
├── .env.example
├── .gitignore
└── README.md
```

## 5. Pré-requisitos

Para executar o projeto, é necessário ter:

- Git
- Java 25
- Maven (ou utilizar o Maven Wrapper disponibilizado nos microsserviços)
- Node.js e npm
- Docker
- Docker Compose

## 6. Configuração do ambiente

Na raiz do projeto, crie o arquivo `.env` a partir do arquivo de exemplo:

```bash
cp .env.example .env
```

No Windows, também é possível copiar o arquivo manualmente.

Configure as variáveis de ambiente no arquivo `.env`:

| Variável | Descrição |
|---|---|
| USERS_POSTGRES_DB | Banco de dados do MS1 |
| USERS_POSTGRES_USER | Usuário do PostgreSQL do MS1 |
| USERS_POSTGRES_PASSWORD | Senha do PostgreSQL do MS1 |
| TRANSACTIONS_POSTGRES_DB | Banco de dados do MS2 |
| TRANSACTIONS_POSTGRES_USER | Usuário do PostgreSQL do MS2 |
| TRANSACTIONS_POSTGRES_PASSWORD | Senha do PostgreSQL do MS2 |
| USER_SERVICE_CLIENT_USERNAME | Usuário técnico de comunicação entre MS1 e MS2 |
| USER_SERVICE_CLIENT_PASSWORD | Senha técnica de comunicação entre MS1 e MS2 |
| ACCOUNT_API_URL | URL da API externa de saldo |
| EXCHANGE_API_URL | URL da BrasilAPI para consulta de cotações |

Utilize senhas próprias para o ambiente local e não compartilhe credenciais reais.

### Chaves RSA

O MS1 utiliza um par de chaves RSA para assinar os tokens JWT.

Os arquivos são disponibilizados no diretório:

```text
users/keys/
├── private.pem
└── public.pem
```

O MS1 utiliza a chave privada para assinar os tokens, enquanto o MS2 utiliza a chave pública para validá-los.

As chaves são montadas nos containers como volume somente leitura.

**Importante:** não compartilhe nem versione chaves privadas ou credenciais reais.

## 7. Executando com Docker Compose

Na raiz do projeto, execute:

```bash
docker compose up -d --build
```

O Docker Compose inicia:

- PostgreSQL do MS1.
- PostgreSQL do MS2.
- Microsserviço Users.
- Microsserviço Transactions.

Para verificar os containers:

```bash
docker compose ps
```

Para acompanhar os logs:

```bash
docker compose logs -f user
```

```bash
docker compose logs -f transactions
```

Para acompanhar todos os serviços:

```bash
docker compose logs -f
```

Para parar os containers:

```bash
docker compose down
```

Atenção: o comando abaixo também remove os volumes dos bancos de dados e, consequentemente, os dados persistidos:

```bash
docker compose down -v
```

Utilize-o somente quando realmente desejar apagar os dados locais.

## 8. Portas e URLs

| Serviço | Porta local |
|---|---:|
| PostgreSQL Users | 5434 |
| PostgreSQL Transactions | 5435 |
| MS1 – Users | 8082 |
| MS2 – Transactions | 8083 |

### Swagger

- Users: http://localhost:8082/swagger-ui/index.html
- Transactions: http://localhost:8083/swagger-ui/index.html

### Documentação OpenAPI

- Users: http://localhost:8082/v3/api-docs
- Transactions: http://localhost:8083/v3/api-docs

### Health Check

- Transactions: http://localhost:8083/actuator/health

## 9. Executando o frontend localmente

O frontend é executado separadamente dos containers do backend.

Acesse o diretório:

```bash
cd frontend
```

Instale as dependências:

```bash
npm install
```

Inicie o servidor de desenvolvimento:

```bash
npm run dev
```

O Vite disponibiliza o endereço local no terminal. Por padrão, a aplicação pode ser acessada em:

http://localhost:5173

### Proxy de comunicação

Durante o desenvolvimento, o Vite encaminha as requisições do frontend para os microsserviços:

| Caminho no frontend | Destino |
|---|---|
| `/api/users` | `http://localhost:8082/users` |
| `/api` | `http://localhost:8083` |

Essa configuração permite que o frontend utilize caminhos relativos para acessar as APIs durante o desenvolvimento.

### Outros comandos do frontend

Verificar o código com ESLint:

```bash
npm run lint
```

Gerar a versão de produção:

```bash
npm run build
```

Visualizar a versão de produção localmente:

```bash
npm run preview
```

## 10. Segurança e autenticação

A aplicação utiliza Spring Security e JWT para autenticação e autorização.

### Autenticação de usuários

O processo funciona da seguinte forma:

1. O usuário informa e-mail e senha no frontend.
2. O frontend envia as credenciais para o endpoint de autenticação do MS1.
3. O MS1 valida as credenciais utilizando BCrypt.
4. Após a autenticação, o MS1 emite um JWT assinado com RSA.
5. O frontend utiliza o token no cabeçalho `Authorization`, no formato Bearer.
6. O MS2 valida a assinatura, o emissor e a validade do token antes de permitir o acesso aos endpoints protegidos.

### Comunicação técnica entre microsserviços

A comunicação interna entre MS2 e MS1 utiliza Basic Auth, exclusivamente para a conta técnica configurada no ambiente.

A arquitetura separa as responsabilidades:

- JWT Bearer: autenticação dos usuários da aplicação.
- Basic Auth: autenticação técnica na comunicação MS2 → MS1.

O token JWT possui tempo de expiração configurado em 900 segundos (15 minutos).

As credenciais e chaves devem ser mantidas fora do controle de versão.

## 11. Logging e observabilidade

O backend utiliza SLF4J integrado ao sistema de logging do Spring Boot.

Os logs foram organizados por níveis para facilitar o acompanhamento da execução e a identificação de problemas.

| Nível | Utilização |
|---|---|
| INFO | Início e conclusão de operações importantes, autenticações e persistências |
| DEBUG | Detalhes de execução e diagnóstico |
| WARN | Situações esperadas, validações recusadas e condições recuperáveis |
| ERROR | Falhas inesperadas e exceções |

Os logs contemplam eventos relevantes dos fluxos de usuários e transações, incluindo persistência, validações, consultas e integrações externas.

Também foram adotados cuidados para evitar a exposição de informações sensíveis, como senhas, tokens JWT, credenciais técnicas e dados financeiros.

A configuração evita a impressão desnecessária de comandos SQL e parâmetros de consultas no console.

## 12. Testes automatizados

Os microsserviços possuem testes automatizados utilizando JUnit e Mockito, incluindo testes de segurança e validação dos principais comportamentos da aplicação.

Para executar os testes do MS1:

```bash
cd users
./mvnw test
```

Para executar os testes do MS2:

```bash
cd transactions
./mvnw test
```

### Resultado dos testes

Última execução validada:

| Microsserviço | Testes aprovados |
|---|---:|
| Users | 54 |
| Transactions | 104 |
| **Total** | **158** |

Todos os 158 testes foram executados com sucesso, sem falhas ou erros.

## 13. Integrações externas

### MockAPI

Utilizada para consulta e atualização de informações de saldo das contas.

A URL é configurada pela variável:

```text
ACCOUNT_API_URL
```

### BrasilAPI

Utilizada para consulta de cotações de moedas e conversão de valores.

A URL é configurada pela variável:

```text
EXCHANGE_API_URL
```

Quando a cotação externa não está disponível, o sistema trata a indisponibilidade conforme as regras implementadas no MS2.

**Observação:** as informações de saldo mantidas pela API externa MockAPI e o histórico de transações persistido no banco do MS2 possuem responsabilidades distintas. Não existe reconciliação automática entre essas fontes externas e internas.

## 14. Considerações finais

O projeto reúne conceitos e práticas de desenvolvimento backend e frontend, arquitetura de microsserviços, arquitetura hexagonal, segurança com JWT, persistência de dados, integração entre APIs, testes automatizados, logging e containerização.

A solução foi desenvolvida com foco em organização, separação de responsabilidades, segurança e facilidade de manutenção.

## 15. Repositório

GitHub:

https://github.com/Amandabrei/gerenciar-financas