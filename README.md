# Barbearia API

Sistema de agendamento de clientes para uma barbearia, desenvolvido em Java como projeto de estudo e portfólio.

> **Status: em desenvolvimento.** O projeto ainda não está pronto — a API de agendamento está sendo construída passo a passo.

## Sobre o projeto

A ideia é permitir que clientes agendem horários com barbeiros pelo site, escolhendo o serviço desejado, com validação para evitar conflito de horários (dois agendamentos no mesmo horário com o mesmo barbeiro).

Entidades principais do domínio:

- **Cliente** — quem agenda o horário
- **Barbeiro** — profissional que realiza o serviço
- **Serviço** — corte, barba etc., com preço e duração
- **Agendamento** — ligação entre cliente, barbeiro e serviço, com data, hora e status

## Tecnologias

- Java 21
- Spring Boot
- Spring Data JPA / Hibernate
- PostgreSQL (via Docker)
- Maven

## O que já foi feito

- [x] Ambiente de desenvolvimento e estrutura inicial do projeto Spring Boot
- [x] Modelagem das entidades (Cliente, Barbeiro, Serviço e Agendamento)
- [x] Repositories com consulta de conflito de horário
- [x] Regra de criação de agendamento no service

## Próximos passos

- [ ] Controller `POST /agendamentos` com DTO
- [ ] Tratamento de erros (409 para conflito de horário, 404 para cliente/barbeiro/serviço inexistente)
- [ ] Listar, confirmar e cancelar agendamentos
- [ ] Testes automatizados
- [ ] Login com JWT
- [ ] Documentação da API com Swagger

## Como rodar (em breve)

As instruções completas de execução serão adicionadas quando a primeira versão da API estiver pronta.

---

Projeto de estudo de [Cauã Santos](https://github.com/CauaSantos26), estudante de Engenharia de Software.
