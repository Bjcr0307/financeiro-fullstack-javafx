# Financeiro Fullstack (Spring Boot + PostgreSQL + JavaFX)

Projeto de portfólio com:
- **Backend**: Spring Boot (API REST) + PostgreSQL + Swagger
- **Frontend**: Desktop **JavaFX** consumindo a API via HTTP

## Requisitos
- Java 17+
- Maven
- PostgreSQL

## 1) Criar o banco
No pgAdmin ou psql:

```sql
CREATE DATABASE financeiro_db;
```

Ajuste usuário/senha em: `financeiro-backend/src/main/resources/application.properties`

## 2) Rodar o backend (Spring Boot)
Na raiz do projeto:

```bash
cd financeiro-backend
mvn spring-boot:run
```

Swagger:
- http://localhost:8081/swagger-ui/index.html

## 3) Rodar o frontend (JavaFX)
Em outro terminal:

```bash
cd financeiro-desktop
mvn javafx:run
```

### Dica de uso
1. Na aba **Usuários**, crie um usuário (ex.: Ana / ana@email.com).
2. Clique **Usar ID selecionado** (define o usuário atual no topo).
3. Na aba **Categorias**, crie categorias (RECEITA e DESPESA).
4. Na aba **Transações**, registre receitas/despesas e veja o **Saldo** no topo.

## Observação
O frontend usa um parser JSON simples (sem bibliotecas) só para manter o exemplo leve.
Para produção, recomendo usar **Jackson** e DTOs completos.
