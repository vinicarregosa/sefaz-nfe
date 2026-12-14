# SEFAZ-SE NF-e

Simulação do fluxo de autorização e auditoria fiscal de Nota Fiscal Eletrônica (NF-e) utilizando **Spring Modulith**, **PostgreSQL** e **Apache Kafka**.

## Arquitetura

O sistema segue o modelo de **Monólito Modular** (arquitetura modular), onde os domínios de negócio são organizados em módulos isolados dentro de uma única unidade de deploy. Em vez de dependências diretas entre classes de serviço ou repositórios de domínios diferentes, os módulos interagem apenas por meio de contratos públicos e eventos assíncronos.

- **Encapsulamento estrito:** o módulo `autorizacao` mantém suas entidades e repositórios protegidos no subpacote `autorizacao.internal`. O Spring Modulith valida em tempo de teste (`ApplicationModules.verify()`) que nenhum outro módulo acesse esses componentes internos.
- **Comunicação orientada a eventos e Transactional Outbox:** ao autorizar uma NF-e, o registro no PostgreSQL e a gravação do evento `NfeAutorizadaEvent` na tabela `event_publication` ocorrem na mesma transação ACID. Após o commit, o Spring Modulith encaminha o evento para o Apache Kafka, garantindo entrega confiável sem perda de mensagens.
- **Auditoria desacoplada:** o módulo `fiscalizacao` consome o tópico Kafka de forma independente, processando as regras de malha fina sem impactar a latência da API de autorização.

### Módulos

- **`autorizacao`**: expõe o endpoint `POST /api/v1/nfe/autorizar`, verifica idempotência pela chave de acesso, persiste a nota no PostgreSQL e publica `NfeAutorizadaEvent` no tópico `sefaz-nfe-autorizadas`.
- **`fiscalizacao`**: escuta o tópico `sefaz-nfe-autorizadas` (`groupId: sefaz-malha-fiscal-group`) via `MalhaFiscalListener` e aplica regras de fiscalização sobre operações interestaduais e notas de alto valor.

## Stack

- Java 21+ / Spring Boot 4.2
- Spring Modulith (Event Publication Registry + testes arquiteturais e geração de PlantUML)
- Spring Data JPA / PostgreSQL 16
- Spring Kafka / Apache Kafka 3.8 (KRaft) com `JacksonJsonSerializer` / `JacksonJsonDeserializer`
- Docker & Docker Compose

## Como rodar

### 1. Subir PostgreSQL e Kafka

```bash
cd nfe
docker compose up -d
```

- **PostgreSQL:** `localhost:5435` (`sefaz_nfe_db`)
- **Kafka:** `localhost:9092`

### 2. Rodar testes de arquitetura modular

Valida as fronteiras entre os módulos e gera os diagramas PlantUML em `nfe/target/spring-modulith-docs`:

```bash
./mvnw test -Dtest=ModularityTests
```

### 3. Iniciar a aplicação

```bash
./mvnw spring-boot:run
```

A API sobe na porta `8081`.

## Exemplos de requisição

**Autorizar NF-e interestadual de alto valor (dispara alerta na malha fiscal):**

```bash
curl -X POST http://localhost:8081/api/v1/nfe/autorizar \
  -H "Content-Type: application/json" \
  -d '{
    "chaveAcesso": "28261212345678000199550010000001011234567890",
    "cnpjEmitente": "12345678000199",
    "ufDestino": "SP",
    "valorTotal": 25000.00,
    "valorIcms": 3000.00
  }'
```

**Autorizar NF-e interna (SE):**

```bash
curl -X POST http://localhost:8081/api/v1/nfe/autorizar \
  -H "Content-Type: application/json" \
  -d '{
    "chaveAcesso": "28261212345678000199550010000001021234567891",
    "cnpjEmitente": "12345678000199",
    "ufDestino": "SE",
    "valorTotal": 450.00,
    "valorIcms": 81.00
  }'
```