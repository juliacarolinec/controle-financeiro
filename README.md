# 💰 API de Controle Financeiro

API REST desenvolvida com Java e Spring Boot para gerenciamento de finanças pessoais, permitindo o controle de receitas, despesas, categorias e saldo financeiro.

![Java](https://img.shields.io/badge/Java_21-007396?style=for-the-badge&logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-6DB33F?style=for-the-badge&logo=springboot&logoColor=white)
![Spring Security](https://img.shields.io/badge/Spring_Security-6DB33F?style=for-the-badge&logo=springsecurity&logoColor=white)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-4169E1?style=for-the-badge&logo=postgresql&logoColor=white)
![Docker](https://img.shields.io/badge/Docker-2496ED?style=for-the-badge&logo=docker&logoColor=white)

## Funcionalidades

- Gerenciamento de receitas e despesas.
- Organização de transações por categorias.
- Consulta de movimentações com filtros combinados, ordenação e paginação.
- Cálculo de receitas, despesas e saldo financeiro por período.
- Cadastro e autenticação de usuários.

## Arquitetura

A aplicação utiliza uma arquitetura em camadas, com separação de responsabilidades entre controllers, services e repositories.

O projeto adota DTOs, mapeamento de objetos com MapStruct, persistência relacional com Spring Data JPA, auditoria de entidades, validação de dados e tratamento centralizado de exceções.

## Segurança

A camada de segurança é implementada com Spring Security, contemplando:

- Autenticação via HTTP Basic.
- AuthenticationProvider customizado para validação de credenciais.
- Representação personalizada da identidade do usuário autenticado.
- Hash de senhas com BCrypt.
- Proteção de endpoints.
- Configuração inicial de OAuth2 com Google.
- Gerenciamento de credenciais sensíveis por variáveis de ambiente.

## Tecnologias

| Tecnologia | Finalidade |
| --- | --- |
| Java 21 | Linguagem de programação |
| Spring Boot | Desenvolvimento da aplicação |
| Spring Web | Desenvolvimento da API REST |
| Spring Data JPA | Persistência de dados |
| Spring Security | Autenticação e controle de acesso |
| PostgreSQL | Banco de dados relacional |
| MapStruct | Mapeamento de objetos |
| Lombok | Redução de código repetitivo |
| Docker | Containerização do banco de dados |
| Maven | Gerenciamento de dependências e build |

## Execução local

### Pré-requisitos

- Java 21
- Maven
- Docker

### Configuração

1. Clone o repositório.
2. Inicie o PostgreSQL via Docker.
3. Configure a conexão com o banco de dados no arquivo `application.yml`.
4. Configure as variáveis de ambiente:

   - `GOOGLE_CLIENT_ID`
   - `GOOGLE_CLIENT_SECRET`

5. Execute a aplicação:

    mvn spring-boot:run

A API estará disponível em `http://localhost:8080`.

## Projeto relacionado

A API é consumida por uma aplicação front-end desenvolvida em Angular, mantida em um repositório independente.

## Roadmap

- [x] Gerenciamento de transações e categorias
- [x] Consultas financeiras com filtros e paginação
- [x] Persistência de dados em PostgreSQL
- [x] Autenticação personalizada com Spring Security
- [ ] Integração completa com Google OAuth2
- [ ] Isolamento de dados por usuário
- [ ] Autenticação baseada em JWT
- [ ] Documentação com OpenAPI e Swagger
- [ ] Ampliação da cobertura de testes
- [ ] Logging, observabilidade e monitoramento
- [ ] Deploy com Docker e AWS

## Status

Em desenvolvimento ativo.

