# 📋 Agendador de Tarefas — Microsserviço de Tarefas

![Java](https://img.shields.io/badge/Java-21-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-4.2-6DB33F?style=for-the-badge&logo=springboot&logoColor=white)
![MongoDB](https://img.shields.io/badge/MongoDB-47A248?style=for-the-badge&logo=mongodb&logoColor=white)
![OpenFeign](https://img.shields.io/badge/Spring_Cloud-OpenFeign-6DB33F?style=for-the-badge&logo=spring&logoColor=white)
![Docker](https://img.shields.io/badge/Docker-2496ED?style=for-the-badge&logo=docker&logoColor=white)

Microsserviço responsável por **criar, consultar, atualizar e excluir tarefas agendadas** dos usuários. Os dados ficam em um banco **NoSQL (MongoDB)**.

Cada tarefa tem uma data de evento e um **status de notificação** (`PENDENTE`, `NOTIFICADO` ou `CANCELADO`). O BFF usa esse status para saber quais lembretes por e-mail ainda precisam ser enviados.

> Faz parte de uma arquitetura de microsserviços. Veja o projeto completo no [BFF Agendador de Tarefas](https://github.com/leonardo-righeto/bff-agendador-tarefas).

---

## 🧩 Onde ele se encaixa

```mermaid
flowchart LR
    C[Cliente] --> BFF[BFF<br/>:8083]
    BFF --> T[Agendador de Tarefas<br/>:8081]
    T -- OpenFeign: valida usuário --> U[Usuário<br/>:8080]
    T --> M[(MongoDB)]
    style T fill:#47A248,color:#fff
```

---

## ✨ Funcionalidades

- Cadastro de tarefas vinculadas ao usuário logado (o e-mail é lido **direto do token JWT**)
- Listagem das tarefas do usuário
- Busca de tarefas **pendentes dentro de um período**, usada pelo BFF para disparar os lembretes
- Alteração do **status de notificação** (`PENDENTE`, `NOTIFICADO`, `CANCELADO`)
- Atualização e exclusão de tarefas
- **Autenticação JWT entre serviços**: o token é validado e os dados do usuário são consultados no microsserviço de Usuário com **Spring Cloud OpenFeign**
- Conversão Entity ↔ DTO com **MapStruct**
- **Tratamento global de exceções**

---

## 🛠️ Tecnologias

| Camada | Tecnologia |
|---|---|
| Linguagem | Java 21 |
| Framework | Spring Boot 4.2 (Spring Web MVC) |
| Banco de dados | MongoDB (Spring Data MongoDB) |
| Comunicação entre serviços | Spring Cloud OpenFeign |
| Segurança | Spring Security + JWT (jjwt 0.13) |
| Mapeamento | MapStruct 1.6 + Lombok |
| Build | Gradle |
| Infra | Docker |
| CI | GitHub Actions (build a cada Pull Request para `master`) |

---

## 📁 Estrutura do projeto

```
src/main/java/com/leonardorigheto/agendadortarefas
├── controller/          # TarefasController
├── bussiness/           # TarefasService (regras de negócio)
│   ├── dto/             # TarefasDTO, UsuarioDTO
│   └── mapper/          # Conversores MapStruct
└── infrastructure/
    ├── client/          # UsuarioClient (OpenFeign → microsserviço de Usuário)
    ├── entity/          # TarefasEntity (documento MongoDB)
    ├── enums/           # StatusNotificacaoEnum
    ├── repository/      # TarefasRepository (MongoRepository)
    ├── security/        # SecurityConfig, JwtUtil, JwtRequestFilter
    └── exceptions/      # Tratamento global de erros
```

---

## 🔌 Endpoints

Base URL: `http://localhost:8081`. Todas as rotas exigem o header `Authorization: Bearer <token>`.

| Método | Rota | Descrição |
|---|---|---|
| `POST` | `/tarefas` | Cria uma tarefa para o usuário logado |
| `GET` | `/tarefas` | Lista as tarefas do usuário logado |
| `GET` | `/tarefas/eventos?dataInicial=...&dataFinal=...` | Lista as tarefas **pendentes** no período (datas em ISO 8601) |
| `PUT` | `/tarefas?id={id}` | Atualiza uma tarefa |
| `PATCH` | `/tarefas?status={status}&id={id}` | Altera o status de notificação |
| `DELETE` | `/tarefas?id={id}` | Exclui uma tarefa |

### Exemplo: criar tarefa

```http
POST /tarefas
Authorization: Bearer eyJhbGciOiJIUzI1NiJ9...
Content-Type: application/json

{
  "nomeTarefa": "Reunião com o time",
  "descricao": "Revisar as entregas da sprint",
  "dataEvento": "15-01-2027 14:30:00"
}
```

Resposta:

```json
{
  "id": "6789abcd...",
  "nomeTarefa": "Reunião com o time",
  "descricao": "Revisar as entregas da sprint",
  "dataCriacao": "31-12-2026 10:00:00",
  "dataEvento": "15-01-2027 14:30:00",
  "emailUsuario": "maria@email.com",
  "statusNotificacaoEnum": "PENDENTE"
}
```

> As datas usam o formato `dd-MM-yyyy HH:mm:ss`.

---

## ▶️ Como rodar

### Pré-requisitos
- Java 21
- MongoDB rodando na porta `27017`
- O microsserviço de [Usuário](https://github.com/leonardo-righeto/usuario) rodando, porque é ele que valida o token

### Localmente

```bash
./gradlew bootRun
```

A aplicação sobe na porta `8081`.

### Configuração

| Propriedade | Variável de ambiente | Descrição |
|---|---|---|
| `spring.mongodb.uri` | `SPRING_MONGODB_URI` | URI do MongoDB (padrão `mongodb://localhost:27017/db_agendador`) |
| `usuario.url` | `USUARIO_URL` | Endereço do microsserviço de Usuário |
| `secret.key` | `SECRET_KEY` | Chave do JWT (precisa ser **a mesma** do microsserviço de Usuário) |

Para subir o sistema inteiro (os 4 microsserviços e os bancos) com um único comando, veja o [Docker Compose do BFF](https://github.com/leonardo-righeto/bff-agendador-tarefas), na seção "Como rodar o sistema completo".

---

## 📚 O que eu aprendi neste projeto

- Modelar dados em um banco **NoSQL** com Spring Data MongoDB e *query methods* (`findByDataEventoBetweenAndStatusNotificacaoEnum`)
- Fazer **comunicação síncrona entre microsserviços** com OpenFeign
- **Validar um JWT em outro serviço**, consultando o dono do token no microsserviço de Usuário
- Usar **MapStruct** para eliminar código repetitivo de conversão
- Controlar o ciclo de vida de uma tarefa com **enum de status**

---

## 🔗 Projetos relacionados

| Serviço | Papel |
|---|---|
| [bff-agendador-tarefas](https://github.com/leonardo-righeto/bff-agendador-tarefas) | Porta de entrada única e agendamento das notificações |
| [usuario](https://github.com/leonardo-righeto/usuario) | Usuários e autenticação JWT |
| **agendador-tarefas** (este) | Cadastro e consulta de tarefas (MongoDB) |
| [notificacao](https://github.com/leonardo-righeto/notificacao) | Envio de e-mails de lembrete |

---

## 👨‍💻 Autor

**Leonardo Righeto**, Desenvolvedor Back-End Java

[![LinkedIn](https://img.shields.io/badge/LinkedIn-0A66C2?style=for-the-badge&logo=linkedin&logoColor=white)](https://www.linkedin.com/in/leonardo-righeto/)
[![GitHub](https://img.shields.io/badge/GitHub-181717?style=for-the-badge&logo=github&logoColor=white)](https://github.com/leonardo-righeto)
