# Barbearia API

API REST de agendamento para barbearias, com regra de negócio para evitar conflito de horários do mesmo barbeiro.

> **Status:** em desenvolvimento. Veja o [roadmap](#roadmap) para o que já existe e o que vem a seguir.

## O que o projeto faz

Um cliente agenda um serviço (corte, barba...) com um barbeiro em um horário. A API calcula o fim do atendimento pela duração do serviço e **recusa o pedido se o barbeiro já estiver ocupado** naquele intervalo.

## Stack

- Java 21
- Spring Boot 4 (Web, Data JPA, Validation)
- PostgreSQL 16
- Docker (banco de dados)
- Maven
- Lombok

## Arquitetura

Arquitetura em camadas, cada uma com uma responsabilidade:

```
controller  ->  service  ->  repository  ->  banco de dados
   (HTTP)     (regras)      (consultas)         (PostgreSQL)
```

- `model`: entidades JPA (`Cliente`, `Barbeiro`, `Servico`, `Agendamento`) e o enum `StatusAgendamento`
- `repository`: interfaces Spring Data, incluindo a consulta de conflito de horário
- `service`: regras de negócio (`AgendamentoService`)
- `controller`: endpoints REST (`AgendamentoController`)
- `dto`: formatos de entrada e saída da API (`AgendamentoRequest`, `AgendamentoResponse`)
- `exception`: tratamento global de erros (`TratadorDeErros`)

## Regra de conflito de horário

Cada agendamento ocupa um intervalo, do início até o fim (início mais a duração do serviço). Dois agendamentos do mesmo barbeiro conflitam quando os intervalos se sobrepõem:

```
conflita se:  inicioNovo < fimExistente  E  fimNovo > inicioExistente
```

Horários que apenas se encostam (um termina quando o outro começa) **não** conflitam. Agendamentos cancelados são ignorados na verificação.

A consulta é feita no banco, com parâmetros nomeados (JPQL):

```java
@Query("""
    select count(a) > 0
    from Agendamento a
    where a.barbeiro.id = :barbeiroId
      and a.status <> com.caua.barbearia.model.StatusAgendamento.CANCELADO
      and a.inicio < :fim
      and a.fim > :inicio
    """)
boolean existeConflito(Long barbeiroId, LocalDateTime inicio, LocalDateTime fim);
```

## Endpoint

### `POST /agendamentos`

Corpo do pedido:

```json
{
  "clienteId": 1,
  "barbeiroId": 1,
  "servicoId": 1,
  "inicio": "2026-12-18T14:00:00"
}
```

Resposta `201 Created`:

```json
{
  "id": 1,
  "inicio": "2026-12-18T14:00:00",
  "fim": "2026-12-18T14:45:00",
  "status": "AGENDADO"
}
```

O cliente **não** envia `fim` nem `status`: o servidor calcula o fim pela duração do serviço e define o status inicial.

### Respostas de erro

| Código | Quando | Exemplo de corpo |
|---|---|---|
| 400 | Pedido inválido (campo faltando, data no passado) | resposta de validação do Spring |
| 404 | Cliente, barbeiro ou serviço inexistente | `{"erro":"Cliente não encontrado"}` |
| 409 | Horário já ocupado para o barbeiro | `{"erro":"Horário indisponível para este barbeiro"}` |

### Exemplos

**Agendamento criado**

![Agendamento criado](docs/img/agendamento-criado.png)

**Conflito de horário recusado (409)**

![Conflito 409](docs/img/conflito-409.png)

**Cliente inexistente (404)**

![Cliente inexistente 404](docs/img/cliente-404.png)

## Segurança

- **Consultas parametrizadas** (JPA/JPQL com parâmetros nomeados): sem concatenação de texto, o que previne SQL injection
- **Validação de entrada** no DTO (`@NotNull`, `@Positive`, `@Future`) antes de chegar à regra de negócio
- **O servidor decide o que o cliente não pode decidir**: `fim` e `status` nunca vêm do pedido (prevenção de mass assignment)
- **Respostas de erro controladas**: mensagens próprias, sem *stack trace*
- **Segredos fora do código**: usuário e senha do banco vêm de variáveis de ambiente
- **Integridade no banco**: chaves estrangeiras `not null` e restrição de valores do status

## Como rodar

Pré-requisitos: JDK 21 e Docker.

**1. Subir o PostgreSQL** (PowerShell; troque pela senha que quiser):

```powershell
$env:DB_PASSWORD = '<sua-senha>'

docker run --name barbearia-db `
  -e POSTGRES_DB=barbearia `
  -e POSTGRES_USER=barbearia_user `
  -e POSTGRES_PASSWORD="$env:DB_PASSWORD" `
  -p 127.0.0.1:5433:5432 `
  -v barbearia-data:/var/lib/postgresql/data `
  -d postgres:16
```

**2. Rodar a aplicação** com as variáveis de ambiente do banco:

```powershell
$env:DB_USER = 'barbearia_user'
$env:DB_PASSWORD = '<sua-senha>'
.\mvnw.cmd spring-boot:run
```

(Em Linux ou macOS: `export DB_USER=...`, `export DB_PASSWORD=...` e `./mvnw spring-boot:run`.)

A API sobe em `http://localhost:8080`. As tabelas são criadas automaticamente na primeira execução.

**3. Criar dados de teste** (fictícios):

```powershell
docker exec -it barbearia-db psql -U barbearia_user -d barbearia -c "INSERT INTO clientes (nome, telefone) VALUES ('Cliente Teste', '11999990000');"
docker exec -it barbearia-db psql -U barbearia_user -d barbearia -c "INSERT INTO barbeiros (nome, telefone) VALUES ('Barbeiro Teste', '11988880000');"
docker exec -it barbearia-db psql -U barbearia_user -d barbearia -c "INSERT INTO servicos (nome, duracao_minutos, preco) VALUES ('Corte', 45, 35.00);"
```

**4. Fazer um agendamento:**

```powershell
$body = @{ clienteId = 1; barbeiroId = 1; servicoId = 1; inicio = "2026-12-18T14:00:00" } | ConvertTo-Json
Invoke-RestMethod -Method Post -Uri http://localhost:8080/agendamentos -ContentType "application/json" -Body $body
```

Repita o mesmo pedido, ou use um horário que se sobreponha (por exemplo 14:30), para ver o erro 409.

## Roadmap

- [x] Modelagem do domínio (cliente, barbeiro, serviço, agendamento)
- [x] Regra de conflito de horário
- [x] Endpoint de criação de agendamento com validação de entrada
- [x] Tratamento global de erros (404 e 409)
- [ ] Testes automatizados da regra de conflito
- [ ] Listar, confirmar e cancelar agendamentos
- [ ] Autenticação com JWT e perfis ADMIN e BARBEIRO
- [ ] Documentação interativa com Swagger/OpenAPI
- [ ] Docker Compose (banco e API com um comando)
- [ ] Pipeline de CI (GitHub Actions) com scan de dependências
- [ ] Migrations com Flyway
- [ ] Proteção contra condição de corrida com restrição de exclusão no PostgreSQL

## Autor

Cauã Santos, estudante de Engenharia de Software, com foco em segurança de aplicações e back-end.

[GitHub](https://github.com/CauaSantos26)
