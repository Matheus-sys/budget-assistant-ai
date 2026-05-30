# Budget Assistant AI

API REST inteligente em Java com Spring Boot e Spring AI para um assistente de controle de orcamento financeiro. A aplicacao integra um modelo de linguagem (LLM) capaz de conversar com contexto, chamar funcoes reais do sistema (Tool Calling), transcrever audio para texto (Whisper) e sintetizar voz a partir de texto (Text-to-Speech), persistindo as transacoes em um banco PostgreSQL via Docker.

## Visao geral

O usuario conversa com o assistente em linguagem natural, por texto ou por voz. Quando menciona um gasto ou um ganho, a IA aciona funcoes Java reais para registrar a transacao no banco. Quando pergunta sobre o saldo ou as ultimas movimentacoes, a IA consulta os dados de verdade antes de responder. O ciclo de voz e completo: o usuario envia um audio, a aplicacao transcreve, processa no assistente e ainda pode devolver a resposta em audio.

## Stack

- Java 17 e Spring Boot 3.4
- Spring AI 1.0 com integracao OpenAI
- OpenAI Chat (gpt-4o-mini), Whisper (whisper-1) e Text-to-Speech (tts-1)
- Spring Data JPA e PostgreSQL
- Docker e Docker Compose
- Spring MVC para os endpoints REST

## Topicos do desafio e onde estao implementados

| Topico | Implementacao |
|---|---|
| 1. Configuracao do Spring AI com LLMs | [pom.xml](pom.xml) e [application.yml](src/main/resources/application.yml) com a dependencia spring-ai-starter-model-openai e as propriedades de modelo |
| 2. ChatModel e modelos de linguagem | Modelo configurado via propriedades (gpt-4o-mini), usado pelo ChatClient |
| 3. ChatClient com fluencia e contexto | [AssistantService](src/main/java/com/matheussys/budget/service/AssistantService.java) usa ChatClient com memoria de conversa por conversationId |
| 4. Tool Calling | [BudgetTools](src/main/java/com/matheussys/budget/ai/BudgetTools.java) expoe funcoes anotadas com @Tool que a IA chama |
| 5. Transcription API | [TranscriptionService](src/main/java/com/matheussys/budget/service/TranscriptionService.java) usa o OpenAiAudioTranscriptionModel (Whisper) |
| 6. Speech API | [SpeechService](src/main/java/com/matheussys/budget/service/SpeechService.java) usa o OpenAiAudioSpeechModel (TTS) |
| 7. Integracao do assistente com o fluxo de budget | AssistantService orquestra ChatClient, memoria e BudgetTools sobre o dominio financeiro |
| 8. Persistencia com Docker | [docker-compose.yml](docker-compose.yml) sobe PostgreSQL e a aplicacao; entidade [Transaction](src/main/java/com/matheussys/budget/domain/Transaction.java) |
| 9. TransactionController | [TransactionController](src/main/java/com/matheussys/budget/web/TransactionController.java) com endpoints REST de transacoes |
| 10. Endpoint de transcricao no controller | [AssistantController](src/main/java/com/matheussys/budget/web/AssistantController.java) recebe audio, transcreve e processa no assistente |
| 11. Roadmap e auditoria | [RequestAuditFilter](src/main/java/com/matheussys/budget/audit/RequestAuditFilter.java) registra cada requisicao; proximos passos na secao Roadmap |

## Arquitetura

```
Cliente (texto ou audio)
        |
        v
AssistantController / TransactionController
        |
        v
AssistantService  ---->  ChatClient (Spring AI)
        |                     |  memoria de conversa (ChatMemory)
        |                     |  Tool Calling
        |                     v
        |                 BudgetTools  ---->  TransactionService  ---->  PostgreSQL
        |
        +-- TranscriptionService (Whisper)
        +-- SpeechService (Text-to-Speech)
```

## Endpoints

Transacoes:

- POST /api/transactions cria uma transacao
- GET /api/transactions lista todas as transacoes
- GET /api/transactions/{id} busca uma transacao
- GET /api/transactions/balance retorna receitas, despesas e saldo
- DELETE /api/transactions/{id} remove uma transacao

Assistente:

- POST /api/assistant/chat conversa por texto com o assistente
- POST /api/assistant/transcribe recebe um arquivo de audio e devolve o texto transcrito
- POST /api/assistant/voice-chat recebe um audio, transcreve e processa no assistente
- POST /api/assistant/speech recebe um texto e devolve o audio sintetizado

## Como executar

Pre-requisitos: Docker e uma OpenAI API key.

1. Defina a variavel de ambiente com a sua chave da OpenAI:

```
set OPENAI_API_KEY=sk-sua-chave-aqui
```

2. Suba o banco e a aplicacao:

```
docker compose up --build
```

A API fica disponivel em http://localhost:8080.

Para rodar apenas o banco no Docker e a aplicacao local pela IDE ou pelo Maven:

```
docker compose up -d db
mvn spring-boot:run
```

## Exemplos de uso

Criar uma transacao por REST:

```
curl -X POST http://localhost:8080/api/transactions ^
  -H "Content-Type: application/json" ^
  -d "{\"description\":\"Mercado\",\"amount\":250.00,\"type\":\"EXPENSE\",\"category\":\"alimentacao\"}"
```

Conversar com o assistente (ele registra a transacao via Tool Calling):

```
curl -X POST http://localhost:8080/api/assistant/chat ^
  -H "Content-Type: application/json" ^
  -d "{\"conversationId\":\"matheus-1\",\"message\":\"Gastei 80 reais com gasolina hoje\"}"
```

Consultar o saldo em linguagem natural:

```
curl -X POST http://localhost:8080/api/assistant/chat ^
  -H "Content-Type: application/json" ^
  -d "{\"conversationId\":\"matheus-1\",\"message\":\"Qual e o meu saldo atual?\"}"
```

Transcrever um audio:

```
curl -X POST http://localhost:8080/api/assistant/transcribe ^
  -F "file=@audio.mp3"
```

## Testes

Os testes unitarios cobrem as regras de negocio do servico de transacoes sem dependencia de rede ou banco.

```
mvn test
```

## Roadmap

- Persistir a trilha de auditoria em uma tabela dedicada alem do log
- Adicionar autenticacao e isolamento de orcamento por usuario
- Resumos e relatorios mensais por categoria
- Streaming de respostas do assistente
- Cache de respostas e metricas de uso de tokens
- Suporte a outros provedores de modelo

## Estrutura do projeto

```
budget-assistant-ai/
├── pom.xml
├── Dockerfile
├── docker-compose.yml
├── .env.example
├── README.md
└── src/
    ├── main/java/com/matheussys/budget/
    │   ├── BudgetAssistantApplication.java
    │   ├── config/        configuracao do Spring AI e memoria de conversa
    │   ├── domain/        entidade Transaction e enum TransactionType
    │   ├── repository/    TransactionRepository
    │   ├── service/       TransactionService, AssistantService, TranscriptionService, SpeechService
    │   ├── ai/            BudgetTools com as funcoes de Tool Calling
    │   ├── web/           controllers REST e DTOs
    │   └── audit/         RequestAuditFilter
    ├── main/resources/
    │   └── application.yml
    └── test/java/com/matheussys/budget/
        └── TransactionServiceTest.java
```

Autor: Matheus - github.com/Matheus-sys
