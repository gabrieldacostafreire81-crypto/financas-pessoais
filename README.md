# Sistema Financeiro Pessoal

Sistema de finanças pessoais de uso individual, desenvolvido como projeto de estudo com Java e Spring Boot.

> **Status: em desenvolvimento (Sprint 1, Fundação).**
> Hoje o projeto tem a base pronta: a aplicação sobe, conecta ao PostgreSQL, o Flyway cria o esquema inicial do banco (quatro tabelas) e há testes automatizados rodando em um banco separado.
> **Nenhuma funcionalidade financeira foi implementada ainda.**

## Objetivo

Centralizar receitas, despesas, contas, caixinhas com metas e cartão de crédito, apoiando o planejamento mensal.

Isso é o que está **planejado**, e não o que existe hoje. O andamento está no [roteiro](#roteiro) abaixo.

## Tecnologias

| Item               | Versão ou detalhe                                                   |
| ------------------ | ------------------------------------------------------------------- |
| Linguagem          | Java 21 (Temurin)                                                   |
| Framework          | Spring Boot 4.2.0                                                   |
| Banco de dados     | PostgreSQL 18                                                       |
| Migrações do banco | Flyway                                                              |
| Acesso a dados     | Spring Data JPA (Hibernate)                                         |
| Testes             | JUnit 5 e Spring Boot Test, em um banco separado (`financas_teste`) |
| Build              | Maven, pelo wrapper (`mvnw`), sem instalação própria                |

## Requisitos

- JDK 21
- PostgreSQL 18, com o `psql` disponível no terminal
- Git

## Como rodar

Os comandos abaixo são para Windows (Prompt de Comando).

### 1. Obter o código

```text
git clone https://github.com/gabrieldacostafreire81-crypto/financas-pessoais.git
cd financas-pessoais
```

### 2. Criar os bancos e o usuário da aplicação

A aplicação usa um usuário próprio, e não o administrador `postgres`. São dois bancos: `financas`, para o uso normal, e `financas_teste`, só para os testes automatizados, que assim nunca tocam nos dados reais. Entre no PostgreSQL:

```text
psql -U postgres
```

Dentro do `psql`, rode um comando por vez, trocando `defina_uma_senha` por uma senha sua:

```sql
create database financas;
create user financas_app with password 'defina_uma_senha';
grant all privileges on database financas to financas_app;
create database financas_teste owner financas_app;
\c financas
grant all on schema public to financas_app;
```

O `create user` precisa vir antes do `create database financas_teste`, porque o dono do banco tem que existir. Como o `financas_app` é dono do `financas_teste`, ele já pode criar tabelas ali.

O último comando precisa ser executado **dentro do banco `financas`**. A partir do PostgreSQL 15, o usuário comum não tem permissão de criar tabelas no esquema `public`, e sem isso o Flyway falha ao iniciar.

### 3. Configurar as variáveis de ambiente

A aplicação lê o usuário e a senha do banco de variáveis de ambiente. Nada disso fica no código.

```text
setx DB_USER financas_app
setx DB_PASSWORD "defina_uma_senha"
```

Feche e abra o terminal (e o editor) de novo para as variáveis valerem.

### 4. Subir a aplicação

```text
cd financas
.\mvnw.cmd spring-boot:run
```

A primeira execução baixa as dependências e demora mais. O sinal de sucesso é uma linha com `Started FinancasApplication`.

Duas coisas esperadas neste momento:

- Na primeira execução com o banco vazio, o Flyway aplica a migração V1. Procure a linha `Successfully applied 1 migration`.
- Abrir `http://localhost:8080` mostra uma página de erro 404, porque ainda não existe nenhum endpoint.

Para parar a aplicação, use `Ctrl+C`.

### 5. Rodar os testes

Na pasta `financas`:

```text
.\mvnw.cmd test
```

Os testes usam o banco `financas_teste`, criado no passo 2 e configurado em `financas/src/test/resources/application-test.properties`. Na primeira execução, o Flyway monta o esquema nele automaticamente. As variáveis do passo 3 precisam estar definidas.

## Banco de dados

O esquema é versionado com o Flyway, em `financas/src/main/resources/db/migration`.

| Migração                     | O que faz                                                                                                                                                                                                    |
| ---------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------ |
| `V1__criar_tabelas_base.sql` | Cria as tabelas `usuario`, `conta`, `categoria` e `lancamento`, com as restrições de integridade: e-mail único e em minúsculas, tipos válidos, nome único por usuário e valor de lançamento sempre positivo. |

Regra do projeto: uma migração já aplicada nunca é editada. Qualquer mudança no esquema vira uma migração nova.

## Estrutura do projeto

```text
.
├── README.md
├── .gitignore
└── financas/
    ├── pom.xml                  configuração do Maven e dependências
    ├── mvnw, mvnw.cmd           Maven Wrapper
    └── src/
        ├── main/
        │   ├── java/            código da aplicação
        │   └── resources/
        │       ├── application.properties   configuração (lê as variáveis de ambiente)
        │       └── db/migration/            migrações do Flyway
        └── test/
            ├── java/                        testes automatizados
            └── resources/
                └── application-test.properties   aponta os testes para o banco de testes
```

## Segurança

- Senhas e segredos não ficam no código nem no repositório. A conexão com o banco usa as variáveis `DB_USER` e `DB_PASSWORD`.
- O Hibernate só valida o esquema (`ddl-auto=validate`). Quem cria e altera as tabelas é o Flyway.
- Os testes rodam em um banco separado, para nunca alterar os dados reais.
- Arquivos `.env` e a pasta `.vscode/` estão no `.gitignore`.

## Roteiro

| Sprint | Nome                                                           | Situação     |
| ------ | -------------------------------------------------------------- | ------------ |
| 0      | Preparação (requisitos, modelo de dados e telas)               | Concluída    |
| 1      | Fundação (ambiente, banco, login, conta e primeiro lançamento) | Em andamento |
| 2      | Núcleo do dinheiro                                             | Planejada    |
| 3      | Planejamento                                                   | Planejada    |
| 4      | Cartão                                                         | Planejada    |
| 5      | Visão geral                                                    | Planejada    |

### Andamento da Sprint 1

- [x] Ambiente (JDK, PostgreSQL, projeto Spring Boot e Git)
- [x] Banco com Flyway (esquema inicial e testes)
- [ ] Login de usuário único
- [ ] Conta com saldo inicial
- [ ] Receita e despesa com saldo calculado

## Documentação

Os documentos de requisitos, modelo de dados, telas e backlog estão sendo mantidos fora deste repositório por enquanto.
