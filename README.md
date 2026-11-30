# MovieFlix

## Sobre o projeto

O MovieFlix é uma API REST para gerenciamento de um catálogo de filmes, categorias e serviços de streaming.

O projeto foi desenvolvido com foco na implementação de autenticação e autorização com Spring Security e JWT, testes unitários e de integração, documentação de APIs e organização do código em uma arquitetura em camadas.

## Funcionalidades

- Cadastro e autenticação de usuários.
- Geração e validação de tokens JWT.
- Controle de acesso por perfil de usuário.
- Cadastro e consulta de filmes.
- Atualização de filmes.
- Cadastro e consulta de categorias.
- Cadastro e consulta de serviços de streaming.
- Consulta de filmes por categoria.
- Validação de dados.
- Tratamento centralizado de exceções.
- Documentação dos endpoints com Swagger/OpenAPI.

## Tecnologias utilizadas

| Tecnologia | Finalidade |
|---|---|
| Java 21 | Linguagem de programação |
| Spring Boot | Desenvolvimento da aplicação |
| Spring Web MVC | API REST |
| Spring Security | Autenticação e autorização |
| JWT / JJWT | Geração e validação de tokens |
| BCrypt | Hash de senhas |
| Spring Data JPA / Hibernate | Persistência de dados |
| PostgreSQL | Banco de dados relacional |
| Flyway | Versionamento do banco de dados |
| Bean Validation | Validação de dados |
| MapStruct | Mapeamento de objetos |
| Lombok | Redução de código repetitivo |
| Swagger / OpenAPI | Documentação da API |
| JUnit / Mockito | Testes unitários |
| MockMvc / Testcontainers | Testes de integração |
| Docker Compose | Infraestrutura local |
| Maven | Gerenciamento de dependências |

## Arquitetura

O projeto utiliza arquitetura em camadas, separando as responsabilidades de apresentação, regras de negócio e persistência.

### Responsabilidades

| Componente | Responsabilidade |
|---|---|
| Controller | Recebimento de requisições HTTP |
| Service | Regras de negócio |
| Repository | Acesso e persistência de dados |
| DTO | Contratos de entrada e saída da API |
| Mapper | Conversão entre entidades e DTOs |
| Config | Configurações da aplicação e segurança |
| Exception | Tratamento de exceções |
| Docs | Documentação dos endpoints |

## Diferenciais técnicos

### Autenticação e autorização

A aplicação utiliza Spring Security e JWT para autenticação stateless.

As senhas são armazenadas utilizando BCrypt, e as operações administrativas são protegidas por controle de acesso baseado em perfil.

As consultas públicas ao catálogo não exigem autenticação, enquanto as operações de escrita são restritas ao perfil ADMIN.

### Testes automatizados

O projeto possui testes unitários e de integração para as funcionalidades de filmes, categorias e serviços de streaming.

Os testes unitários utilizam JUnit e Mockito para validar o comportamento dos serviços.

Os testes de integração utilizam MockMvc e Testcontainers, executando operações com uma instância PostgreSQL provisionada através do Docker.

### Documentação da API

Os contratos dos endpoints são documentados com Swagger/OpenAPI.

As definições de documentação são mantidas em interfaces separadas dos controllers, evitando o acúmulo de anotações nas classes responsáveis pelas requisições.

### Versionamento do banco de dados

O schema do PostgreSQL é gerenciado através de migrations com Flyway.

O Hibernate é configurado para validar a estrutura do banco, sem realizar alterações automáticas.

## Endpoints

### Autenticação

| Método | Endpoint | Descrição |
|---|---|---|
| POST | `/movieflix/auth/cadastro` | Cadastrar usuário |
| POST | `/movieflix/auth/login` | Realizar login |

### Filmes

| Método | Endpoint | Descrição |
|---|---|---|
| GET | `/movieflix/filmes` | Listar filmes |
| GET | `/movieflix/filmes/{id}` | Consultar filme |
| GET | `/movieflix/filmes/categoria/{categoriaId}` | Listar filmes por categoria |
| POST | `/movieflix/filmes` | Cadastrar filme |
| PUT | `/movieflix/filmes/{id}` | Atualizar filme |

### Categorias

| Método | Endpoint | Descrição |
|---|---|---|
| GET | `/movieflix/categorias` | Listar categorias |
| GET | `/movieflix/categorias/{id}` | Consultar categoria |
| POST | `/movieflix/categorias` | Cadastrar categoria |

### Serviços de streaming

| Método | Endpoint | Descrição |
|---|---|---|
| GET | `/movieflix/streamings` | Listar serviços de streaming |
| GET | `/movieflix/streamings/{id}` | Consultar serviço de streaming |
| POST | `/movieflix/streamings` | Cadastrar serviço de streaming |

## Como executar

### Pré-requisitos

- Java 21
- Docker e Docker Compose
- Git

O projeto utiliza Maven Wrapper, não sendo necessária a instalação manual do Maven.

### 1. Clonar o repositório

```bash
git clone https://github.com/FelipeBernall/MovieFlix.git
cd MovieFlix
```

### 2. Configurar as variáveis de ambiente

```bash
cp .env.example .env
```

Preencha as variáveis conforme seu ambiente local:

| Variável | Descrição |
|---|---|
| POSTGRES_DB | Nome do banco de dados |
| POSTGRES_USER | Usuário do PostgreSQL |
| POSTGRES_PASSWORD | Senha do PostgreSQL |
| POSTGRES_PORT | Porta local do banco |
| POSTGRES_URL | URL JDBC de conexão |
| JWT_SECRET | Chave de assinatura JWT em Base64 |
| JWT_EXPIRATION_SECONDS | Tempo de expiração do token em segundos |
| JWT_TEST_SECRET | Chave JWT exclusiva para testes |

Formato da URL JDBC:

```text
jdbc:postgresql://localhost:PORTA/BANCO
```

Substitua PORTA e BANCO pelos valores configurados no seu ambiente.

Para gerar as chaves JWT, execute o comando abaixo duas vezes, utilizando uma chave diferente para cada variável:

```bash
openssl rand -base64 64
```

O arquivo .env não deve ser versionado.

### 3. Iniciar o banco de dados

```bash
docker compose up -d
```

### 4. Executar a aplicação

```bash
./mvnw spring-boot:run
```

A API estará disponível em:

http://localhost:8080

## Documentação da API

A documentação pode ser acessada através do Swagger UI:

http://localhost:8080/swagger-ui/index.html

Para realizar operações protegidas, obtenha um token de um usuário com as permissões necessárias e envie-o no cabeçalho Authorization:

```http
Authorization: Bearer <token>
```

## Executar os testes

Mantenha o Docker em execução e configure a variável JWT_TEST_SECRET.

```bash
./mvnw clean verify
```

O Testcontainers provisiona uma instância PostgreSQL para os testes de integração.

## Créditos

Projeto desenvolvido a partir dos estudos de Java e Spring Boot no curso Java10x, com adaptações na implementação e organização do código.

## Autor

**Felipe Bernal**

[GitHub](https://github.com/FelipeBernall)