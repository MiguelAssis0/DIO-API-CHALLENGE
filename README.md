# API de Orçamento

A API de Orçamento é uma aplicação Spring Boot para gerenciamento de transações financeiras. Ela também inclui um fluxo de comandos por voz alimentado pelo Spring AI: a API recebe um arquivo de áudio, transcreve seu conteúdo, utiliza um modelo de linguagem para compreender a intenção da pessoa usuária, executa operações reais através de tool calling e pode retornar uma resposta em JSON ou áudio sintetizado.

Todas as mensagens da API voltadas ao usuário são escritas em português.

## Principais Funcionalidades

* Criar, listar, atualizar e excluir transações financeiras.
* Armazenar transações utilizando JPA.
* Processar comandos de voz relacionados a operações financeiras.
* Transcrever áudios enviados pela pessoa usuária para texto.
* Utilizar ChatClient com Spring AI e Tool Calling.
* Executar casos de uso reais da aplicação através de ferramentas de IA.
* Gerar respostas em áudio utilizando Text-to-Speech (TTS).
* Auditar operações de transações disparadas via REST ou comandos de voz com IA.
* Validar operações inseguras ou ambíguas antes da execução.

---

## Fluxo de Comando por Voz

1. A pessoa usuária envia um arquivo de áudio.
2. O Spring AI transcreve o áudio para texto em português.
3. O ChatClient envia a transcrição para o modelo de linguagem configurado.
4. O modelo decide se alguma ferramenta da aplicação deve ser executada.
5. O caso de uso selecionado cria, atualiza, remove ou consulta transações.
6. A operação é registrada para auditoria.
7. A API retorna uma resposta final em português, em formato JSON ou áudio MP3.

Operações destrutivas, como atualização e exclusão, exigem um ID explícito da transação. Caso o comando esteja incompleto ou ambíguo, o assistente deve solicitar as informações faltantes em vez de executar a ação.

---

## Stack Tecnológica

* Java 25
* Spring Boot 4
* Spring Web
* Spring Data JPA
* Spring AI OpenAI
* MySQL para persistência local
* H2 para testes
* Gradle

---

## Estrutura do Projeto

```text
src/main/java/dio/budgeting
├── application       # Casos de uso, validações e orquestração de auditoria
├── domain            # Modelo de domínio e contratos de repositório
├── infrastructure
│   ├── ai            # Configuração do Spring AI e serviço de comandos por voz
│   ├── http          # Controllers REST e tratamento de erros
│   └── persistence   # Entidades JPA e repositórios
└── BudgetingApplication.java
```

---

## Configuração

A chave da API da OpenAI deve ser fornecida através de uma variável de ambiente:

```bash
export OPENAI_API_KEY=sua_chave_aqui
```

### Variáveis de Ambiente Opcionais

| Variável                       | Valor Padrão    |
| ------------------------------ | --------------- |
| OPENAI_CHAT_MODEL              | gpt-4o-mini     |
| OPENAI_TRANSCRIPTION_MODEL     | whisper-1       |
| OPENAI_TRANSCRIPTION_LANGUAGE  | pt              |
| OPENAI_SPEECH_MODEL            | gpt-4o-mini-tts |
| OPENAI_SPEECH_VOICE            | nova            |
| OPENAI_SPEECH_SPEED            | 1.2             |
| VOICE_COMMAND_MAX_FILE_SIZE    | 10MB            |
| VOICE_COMMAND_MAX_REQUEST_SIZE | 10MB            |
| APP_LOG_LEVEL                  | INFO            |
| SPRING_AI_LOG_LEVEL            | INFO            |
| JPA_SHOW_SQL                   | false           |

---

## Executando Localmente

Inicie o banco de dados MySQL:

```bash
docker compose up -d
```

Execute a aplicação:

```bash
./gradlew bootRun
```

A aplicação será iniciada na porta padrão do Spring Boot:

```text
http://localhost:8080
```

---

## API REST

### Criar Transação

**POST** `/transactions`

```json
{
  "description": "Mercado",
  "category": "GROCERIES",
  "amount": 8050
}
```

O campo `amount` é representado em centavos. Por exemplo:

```text
8050 = R$ 80,50
```

---

### Listar Todas as Transações

**GET**

```http
/transactions
```

---

### Listar Transações por Categoria

**GET**

```http
/transactions/categories/GROCERIES
```

A rota legada também continua funcionando:

```http
/transactions/GROCERIES
```

---

### Atualizar Transação

**PUT** `/transactions/{id}`

```json
{
  "description": "Farmácia",
  "category": "PHARMA",
  "amount": 3210
}
```

---

### Excluir Transação

**DELETE**

```http
/transactions/{id}
```

---

### Processar Comando de Voz (Resposta JSON)

**POST** `/transactions/voice`

**Content-Type:** `multipart/form-data`

Campo do formulário:

```text
file=<arquivo de áudio>
```

Exemplo de resposta:

```json
{
  "transcription": "gastei oitenta reais no mercado",
  "message": "Transação criada com sucesso."
}
```

---

### Processar Comando de Voz (Resposta em Áudio)

**POST** `/transactions/ai`

**Content-Type:** `multipart/form-data`

**Accept:** `audio/mp3`

Campo do formulário:

```text
file=<arquivo de áudio>
```

O corpo da resposta será um arquivo MP3 contendo a resposta final do assistente.

---

## Categorias

Categorias atualmente suportadas:

* **GROCERIES**: mercado, supermercado, compras para casa.
* **PHARMA**: farmácia, medicamentos e itens de saúde.
* **AUTO**: combustível, estacionamento, manutenção de veículos e despesas automotivas.

---

## Tool Calling com IA

O modelo de IA pode executar casos de uso reais da aplicação através de ferramentas expostas com anotações do Spring AI:

* `persist-transaction`
* `list-transactions`
* `list-transactions-by-category`
* `update-transaction`
* `delete-transaction`

O prompt principal está armazenado em:

```text
src/main/resources/prompts/system-message.st
```

Os nomes dos modelos e as chaves da API são configurados através de variáveis de ambiente em `application.properties` e não devem ser definidos diretamente no código Java.

---

## Auditoria e Segurança

As operações financeiras são auditadas com as seguintes informações:

* Origem (`REST` ou `AI_VOICE`)
* Operação (`create`, `update`, `delete`, `list`)
* ID da transação, quando disponível
* Status (`success` ou `error`)
* Mensagem
* Timestamp

### Regras de Validação

* A descrição é obrigatória para criação e atualização.
* O valor deve ser maior que zero.
* A categoria deve ser válida.
* Atualizações e exclusões exigem um UUID válido da transação.
* Comandos de IA incompletos ou ambíguos não devem executar operações perigosas.

---

## Testes

Execute a suíte de testes:

```bash
./gradlew test
```

Os testes utilizam H2 em memória, portanto não é necessário executar um container MySQL localmente.

Os testes de integração com a OpenAI são habilitados apenas quando a variável `OPENAI_API_KEY` estiver configurada.
