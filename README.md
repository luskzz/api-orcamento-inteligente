# API de Orçamento Inteligente

Segundo projeto desenvolvido durante o bootcamp Itaú na DIO.

A ideia é facilitar o controle financeiro pessoal usando comandos de texto ou de voz. A pessoa pode informar uma despesa, registrar uma receita ou consultar o saldo sem precisar preencher vários campos.

## Tecnologias

- Java 17 ou superior
- Spring Boot 3.5 e Spring AI 1.0
- Spring Data JPA e H2
- API OpenAI: GPT-4o mini, Whisper e Text-to-Speech
- Maven e JUnit

## Como funciona

```mermaid
flowchart TD
    A[Arquivo de áudio] --> B[Whisper: transcrição]
    B --> C[ChatClient]
    D[Comando de texto] --> C
    C --> E[Tool Calling]
    E --> F[Serviço de orçamento]
    F --> G[(Banco H2)]
    F --> E
    E --> C
    C --> H[Resposta em texto]
    H --> I[Text-to-Speech: MP3]
```

O Spring AI interpreta o comando e chama métodos Java anotados com `@Tool`. As operações são executadas pelo mesmo serviço usado na API REST. O saldo é calculado com os valores gravados no banco, usando BigDecimal.

## Executando

É necessário instalar o JDK 17 (ou 21) e o Maven.

### Sem usar inteligência artificial

```bash
mvn test
mvn spring-boot:run
```

A API de orçamento funciona em http://localhost:8080 e guarda os dados no arquivo H2 dentro da pasta `data/`. O assistente retorna HTTP 503 até que a IA seja ativada.

### Com inteligência artificial

Crie uma chave na plataforma de desenvolvedores da OpenAI e configure o acesso à API. O uso da API pode gerar cobranças; uma assinatura do ChatGPT não inclui automaticamente créditos da API.

No PowerShell (Windows):

```powershell
$env:OPENAI_API_KEY = "SUA_CHAVE"
mvn spring-boot:run "-Dspring-boot.run.profiles=ia"
```

No Linux ou macOS:

```bash
export OPENAI_API_KEY="SUA_CHAVE"
mvn spring-boot:run -Dspring-boot.run.profiles=ia
```

Não coloque a chave no código, no README ou em um repositório público.

## Endpoints

| Método | Rota | Função |
|---|---|---|
| POST | /api/orcamento/lancamentos | Registrar receita ou despesa |
| GET | /api/orcamento/lancamentos | Listar os lançamentos |
| GET | /api/orcamento/resumo | Consultar receitas, despesas e saldo |
| POST | /api/assistente/texto | Interpretar um comando de texto |
| POST | /api/assistente/voz | Interpretar um arquivo de áudio e responder em voz |

### Exemplos no Postman
Importe o arquivo `teste-local/Orcamento.postman_collection.json` no Postman para ter todas as requisições prontas.


**1. Criar uma receita**

POST `http://localhost:8080/api/orcamento/lancamentos`

Body > raw > JSON:

```json
{
  "tipo": "RECEITA",
  "descricao": "Salário",
  "valor": 2500.00
}
```

**2. Criar uma despesa**

Na mesma rota:

```json
{
  "tipo": "DESPESA",
  "descricao": "Mercado",
  "valor": 150.50
}
```

**3. Consultar o resumo**

GET `http://localhost:8080/api/orcamento/resumo`

Exemplo esperado com o banco inicialmente vazio:

```json
{
  "receitas": 2500.00,
  "despesas": 150.50,
  "saldo": 2349.50
}
```

**4. Comando de texto (perfil ia)**

POST `http://localhost:8080/api/assistente/texto`

```json
{
  "texto": "Registre uma despesa de 30 reais com almoço."
}
```

**5. Comando de voz (perfil ia)**

Grave um áudio dizendo, por exemplo: "Qual é o meu saldo?"

No Postman, faça um POST para `http://localhost:8080/api/assistente/voz`. Em Body > form-data, adicione a chave `audio` do tipo File e selecione o arquivo MP3, WAV ou M4A (limite de 20 MB).

A resposta contém a transcrição, o texto e o áudio em Base64 (formato MP3). Para ouvir a resposta no Windows, também é possível usar o PowerShell:

```powershell
curl.exe -sS -f -X POST -F "audio=@comando.mp3" http://localhost:8080/api/assistente/voz -o resposta.json
if ($LASTEXITCODE -eq 0) {
    $r = Get-Content resposta.json -Raw | ConvertFrom-Json
    $r.transcricao
    $r.resposta
    [IO.File]::WriteAllBytes("$PWD/resposta.mp3", [Convert]::FromBase64String($r.audioBase64))
    Invoke-Item resposta.mp3
}
```

A resposta falada é gerada por IA. Use áudios e informações financeiras de exemplo: o conteúdo enviado ao assistente é processado pela OpenAI.

## Organização do código

- `controller`: recebe as requisições REST.
- `dto`: define os dados de entrada e resumo do orçamento.
- `model`: representa os lançamentos.
- `repository`: acessa o banco de dados.
- `service`: concentra as regras do orçamento.
- `ai`: integra o ChatClient, Tool Calling, transcrição e síntese de voz.

## Testes

Execute `mvn test`. Os testes cobrem registros, saldo, validação de valores, execução da ferramenta e fluxo de voz. Um servidor HTTP local simula a OpenAI para testar o Spring AI de ponta a ponta, sem chamadas pagas.

Projeto de estudo para uso local (sem autenticação). Não realiza transferências nem se conecta a contas bancárias. Para produção seria necessário adicionar segurança, autorização, idempotência de comandos, limites de uso e proteção dos dados. Se uma chamada de voz falhar após registrar um lançamento, consulte o histórico antes de tentar novamente para evitar duplicidade.

## Referências

- [Spring AI — Tool Calling](https://docs.spring.io/spring-ai/reference/1.0/api/tools.html)
- [Spring AI — Transcrição](https://docs.spring.io/spring-ai/reference/1.0/api/audio/transcriptions/openai-transcriptions.html)
- [Spring AI — Síntese de voz](https://docs.spring.io/spring-ai/reference/1.0/api/audio/speech/openai-speech.html)

Lucas Santos Alves — estudante de Análise e Desenvolvimento de Sistemas. Projeto de estudo com apoio de IA.
