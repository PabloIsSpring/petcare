# Petcare API

API REST para gerenciamento de uma clinica veterinaria, com cadastro de tutores, animais, veterinarios, consultas, prontuarios e vacinacoes.

## Tecnologias

- Java 21
- Spring Boot
- Spring Web MVC
- Spring Data JPA
- H2 Database
- Maven

## Estrutura de pastas

```text
src/main/java/com/facens/petcare
├── controller
├── dto
│   ├── request
│   └── response
├── enums
├── exceptions
├── model
├── repository
└── service
```

## Regras de negocio

- Um tutor pode ter apenas um animal cadastrado.
- Um animal pertence a apenas um tutor.
- Ao cadastrar um animal, um prontuario e criado automaticamente.
- Um veterinario possui apenas uma especialidade.
- Uma consulta nao pode ser agendada se houver conflito de horario para o mesmo veterinario.
- Consultas canceladas nao bloqueiam novos agendamentos no mesmo horario.
- O historico da consulta e registrado no prontuario quando a consulta e finalizada.

## Como executar

```bash
./mvnw spring-boot:run
```

No Windows:

```bash
.\mvnw.cmd spring-boot:run
```

A API ficara disponivel em:

```text
http://localhost:8080
```

Console H2:

```text
http://localhost:8080/h2-console
```

Dados de conexao H2:

```text
JDBC URL: jdbc:h2:mem:petcare
User: sa
Password:
```

## Enums

### Especialidade

```text
CLINICA_GERAL
CIRURGIA
DERMATOLOGIA
CARDIOLOGIA
ORTOPEDIA
ODONTOLOGIA
```

### StatusConsulta

```text
AGENDADA
REALIZADA
CANCELADA
```

## Fluxo de salvamento dos dados

Para a aplicacao funcionar corretamente, os cadastros devem respeitar a ordem dos relacionamentos entre as entidades.

### Ordem recomendada dos POSTs

1. Criar um tutor.

```http
POST /tutores
```

O tutor precisa existir antes do animal, porque o cadastro de animal exige um `tutorId`.

2. Criar um animal.

```http
POST /animais
```

Ao criar o animal, informe o `tutorId` criado no passo anterior. Nesse momento, o sistema tambem cria automaticamente o prontuario do animal.

3. Criar um veterinario.

```http
POST /veterinarios
```

O veterinario precisa existir antes do agendamento da consulta, porque a consulta exige um `veterinarioId`.

4. Criar uma consulta.

```http
POST /consultas
```

Para criar a consulta, informe o `animalId` e o `veterinarioId`. A consulta sera vinculada automaticamente ao prontuario do animal.

5. Registrar o historico da consulta.

```http
PATCH /consultas/{id}/historico
```

Esse passo finaliza a consulta, muda o status para `REALIZADA` e registra diagnostico, tratamento e observacoes no historico do prontuario.

6. Registrar vacinacoes.

```http
POST /vacinacoes
```

Para registrar uma vacina, informe o `animalId`. Esse cadastro pode ser feito depois que o animal existir, independentemente da consulta.

### Resumo da ordem

```text
POST /tutores
POST /animais
POST /veterinarios
POST /consultas
PATCH /consultas/{id}/historico
POST /vacinacoes
```

Observacoes:

- `POST /animais` depende de um tutor ja cadastrado.
- `POST /consultas` depende de um animal e de um veterinario ja cadastrados.
- O prontuario nao precisa ser criado manualmente, pois ele nasce junto com o animal.
- `POST /vacinacoes` depende apenas de um animal ja cadastrado.
- Nao e possivel cadastrar dois animais para o mesmo tutor.
- Nao e possivel agendar duas consultas no mesmo horario para o mesmo veterinario.

## Endpoints

## Tutores

### Criar tutor

```http
POST /tutores
```

Request:

```json
{
  "nome": "Maria Silva",
  "cpf": "12345678900",
  "telefone": "11999999999",
  "email": "maria@email.com"
}
```

Response `201 Created`:

```json
{
  "id": 1,
  "nome": "Maria Silva",
  "cpf": "12345678900",
  "telefone": "11999999999",
  "email": "maria@email.com",
  "animal": null
}
```

### Listar tutores

```http
GET /tutores
```

### Buscar tutor por ID

```http
GET /tutores/{id}
```

### Atualizar tutor

```http
PUT /tutores/{id}
```

Request:

```json
{
  "nome": "Maria Silva",
  "cpf": "12345678900",
  "telefone": "11888888888",
  "email": "maria.silva@email.com"
}
```

Observacao: o CPF nao e alterado pelo service atual, pois ele identifica unicidade do tutor.

### Remover tutor

```http
DELETE /tutores/{id}
```

Response:

```text
204 No Content
```

## Animais

### Criar animal

```http
POST /animais
```

Request:

```json
{
  "nome": "Rex",
  "especie": "Cachorro",
  "raca": "Labrador",
  "dataNascimento": "2020-05-10",
  "tutorId": 1
}
```

Response `201 Created`:

```json
{
  "id": 1,
  "nome": "Rex",
  "especie": "Cachorro",
  "raca": "Labrador",
  "dataNascimento": "2020-05-10",
  "tutor": {
    "tutorId": 1,
    "tutorNome": "Maria Silva",
    "prontuarioId": 1
  }
}
```

### Listar animais

```http
GET /animais
```

### Buscar animal por ID

```http
GET /animais/{id}
```

### Atualizar animal

```http
PUT /animais/{id}
```

Request:

```json
{
  "nome": "Rex",
  "especie": "Cachorro",
  "raca": "Labrador",
  "dataNascimento": "2020-05-10",
  "tutorId": 1
}
```

### Remover animal

```http
DELETE /animais/{id}
```

## Veterinarios

### Criar veterinario

```http
POST /veterinarios
```

Request:

```json
{
  "nome": "Dr. Joao Souza",
  "crmv": "CRMV-SP-12345",
  "especialidade": "CLINICA_GERAL"
}
```

Response `201 Created`:

```json
{
  "id": 1,
  "nome": "Dr. Joao Souza",
  "crmv": "CRMV-SP-12345",
  "especialidade": "CLINICA_GERAL"
}
```

### Listar veterinarios

```http
GET /veterinarios
```

### Buscar veterinario por ID

```http
GET /veterinarios/{id}
```

### Atualizar veterinario

```http
PUT /veterinarios/{id}
```

Request:

```json
{
  "nome": "Dr. Joao Souza",
  "crmv": "CRMV-SP-12345",
  "especialidade": "CARDIOLOGIA"
}
```

Observacao: o CRMV nao e alterado pelo service atual, pois ele identifica unicidade do veterinario.

### Remover veterinario

```http
DELETE /veterinarios/{id}
```

## Consultas

### Agendar consulta

```http
POST /consultas
```

Request:

```json
{
  "animalId": 1,
  "veterinarioId": 1,
  "inicio": "2026-05-20T09:00:00",
  "fim": "2026-05-20T10:00:00",
  "motivo": "Consulta de rotina"
}
```

Response `201 Created`:

```json
{
  "id": 1,
  "animal": {
    "animalId": 1,
    "animalNome": "Rex"
  },
  "veterinario": {
    "veterinarioId": 1,
    "veterinarioNome": "Dr. Joao Souza"
  },
  "prontuario": {
    "prontuarioId": 1
  },
  "inicio": "2026-05-20T09:00:00",
  "fim": "2026-05-20T10:00:00",
  "motivo": "Consulta de rotina",
  "diagnostico": null,
  "tratamento": null,
  "observacoes": null,
  "status": "AGENDADA"
}
```

Regra de agenda:

```text
Nao e permitido criar consulta com sobreposicao de horario para o mesmo veterinario.
```

### Listar consultas

```http
GET /consultas
```

### Buscar consulta por ID

```http
GET /consultas/{id}
```

### Registrar historico da consulta

```http
PATCH /consultas/{id}/historico
```

Request:

```json
{
  "diagnostico": "Animal saudavel",
  "tratamento": "Manter rotina de cuidados",
  "observacoes": "Retorno em 6 meses"
}
```

Response:

```json
{
  "id": 1,
  "animal": {
    "animalId": 1,
    "animalNome": "Rex"
  },
  "veterinario": {
    "veterinarioId": 1,
    "veterinarioNome": "Dr. Joao Souza"
  },
  "prontuario": {
    "prontuarioId": 1
  },
  "inicio": "2026-05-20T09:00:00",
  "fim": "2026-05-20T10:00:00",
  "motivo": "Consulta de rotina",
  "diagnostico": "Animal saudavel",
  "tratamento": "Manter rotina de cuidados",
  "observacoes": "Retorno em 6 meses",
  "status": "REALIZADA"
}
```

### Cancelar consulta

```http
PATCH /consultas/{id}/cancelar
```

### Remover consulta

```http
DELETE /consultas/{id}
```

## Prontuarios

O prontuario e criado automaticamente quando um animal e cadastrado.

### Buscar prontuario por ID

```http
GET /prontuarios/{id}
```

Response:

```json
{
  "id": 1,
  "animal": {
    "animalId": 1,
    "animalNome": "Rex"
  },
  "observacoesGerais": "Paciente sem alergias conhecidas",
  "historicoConsultas": []
}
```

### Buscar prontuario pelo animal

```http
GET /prontuarios/animal/{animalId}
```

### Atualizar observacoes gerais do prontuario

```http
PATCH /prontuarios/{id}
```

Request:

```json
{
  "observacoesGerais": "Paciente sem alergias conhecidas"
}
```

## Vacinacoes

### Criar registro de vacinacao

```http
POST /vacinacoes
```

Request:

```json
{
  "animalId": 1,
  "nomeVacina": "V10",
  "dataAplicacao": "2026-05-13",
  "dataProximaDose": "2027-05-13",
  "lote": "LT-2026-001",
  "observacoes": "Aplicacao sem reacoes adversas"
}
```

Response `201 Created`:

```json
{
  "id": 1,
  "animal": {
    "animalId": 1,
    "animalNome": "Rex"
  },
  "nomeVacina": "V10",
  "dataAplicacao": "2026-05-13",
  "dataProximaDose": "2027-05-13",
  "lote": "LT-2026-001",
  "observacoes": "Aplicacao sem reacoes adversas"
}
```

### Listar vacinacoes

```http
GET /vacinacoes
```

### Buscar vacinacao por ID

```http
GET /vacinacoes/{id}
```

### Listar vacinacoes por animal

```http
GET /vacinacoes/animal/{animalId}
```

### Atualizar vacinacao

```http
PUT /vacinacoes/{id}
```

Request:

```json
{
  "animalId": 1,
  "nomeVacina": "V10",
  "dataAplicacao": "2026-05-13",
  "dataProximaDose": "2027-05-13",
  "lote": "LT-2026-001",
  "observacoes": "Registro atualizado"
}
```

### Remover vacinacao

```http
DELETE /vacinacoes/{id}
```

## Respostas de erro

Erros de negocio retornam `400 Bad Request`.

Exemplo:

```json
{
  "timestamp": "2026-05-13T10:30:00",
  "status": 400,
  "error": "Bad Request",
  "message": "Conflito de agenda: o veterinario ja possui consulta neste horario."
}
```

Recursos nao encontrados retornam `404 Not Found`.

Exemplo:

```json
{
  "timestamp": "2026-05-13T10:30:00",
  "status": 404,
  "error": "Not Found",
  "message": "Animal nao encontrado."
}
```

## Fluxo sugerido para testes

1. Criar um tutor em `POST /tutores`.
2. Criar um animal em `POST /animais` usando o `tutorId`.
3. Criar um veterinario em `POST /veterinarios`.
4. Agendar uma consulta em `POST /consultas`.
5. Registrar o historico em `PATCH /consultas/{id}/historico`.
6. Consultar o prontuario em `GET /prontuarios/animal/{animalId}`.
7. Registrar vacinas em `POST /vacinacoes`.
