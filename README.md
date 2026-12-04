# LogiTrack

Sistema de rastreamento de entregas em Java 21 e Spring Boot. Um cliente cria o pedido, um entregador recebe a atribuição pelo Kafka e o cliente acompanha o histórico até a entrega.

## Como iniciar

Use Docker com contêineres Linux e Docker Compose v2. A primeira compilação precisa de internet para baixar as imagens e as dependências Maven. Deixe livres as portas 8081 a 8085 e 4566. Abra o terminal na pasta que contém o arquivo `docker-compose.yml` e execute

```sh
docker compose config --quiet
docker compose up -d --build --wait --wait-timeout 180
```

O comando aguarda os healthchecks dos três PostgreSQL, do Kafka, do LocalStack e das cinco APIs. Os healthchecks das APIs consultam `/openapi.json` para verificar a prontidão HTTP; as integrações são verificadas pelo teste de ponta a ponta. Auth e Delivery aguardam o user-service saudável. O contêiner `init-dynamo` cria a tabela de histórico e deve encerrar com código zero. As APIs e o LocalStack ficam disponíveis apenas pela interface local. PostgreSQL e Kafka são acessíveis pela rede interna do Compose. Para encerrar, execute `docker compose down`. Os volumes nomeados são preservados; não use `down -v` para manter os dados.

No Windows, mantenha o Docker Desktop aberto com engine Linux e WSL2. Se o terminal não encontrar `docker` ou `docker-credential-desktop`, acrescente o diretório da instalação ao `PATH` da sessão antes de executar os comandos:

```powershell
$env:Path = "$env:ProgramFiles\Docker\Docker\resources\bin;$env:Path"
docker version
wsl --list --verbose
docker run --rm hello-world
```

## Serviços

| Serviço | Swagger UI | Responsabilidade | Dados |
| --- | --- | --- | --- |
| [user-service](user-service/README.md) | [8081](http://localhost:8081/swagger-ui.html) | Usuários, senhas e perfis | PostgreSQL userdb |
| [auth-service](auth-service/README.md) | [8082](http://localhost:8082/swagger-ui.html) | Login e emissão de JWT | Sem banco próprio |
| [order-service](order-service/README.md) | [8083](http://localhost:8083/swagger-ui.html) | Pedidos, transições e publicação de eventos | PostgreSQL orderdb |
| [delivery-service](delivery-service/README.md) | [8084](http://localhost:8084/swagger-ui.html) | Atribuição de entregadores | PostgreSQL deliverydb |
| [tracking-service](tracking-service/README.md) | [8085](http://localhost:8085/swagger-ui.html) | Histórico por pedido | DynamoDB no LocalStack, porta 4566 |

Cada aplicação possui seu próprio código, testes, contrato `/openapi.json`, Dockerfile e README. O módulo Maven [security-core](security-core/README.md) é uma biblioteca com o filtro JWT, tratamento de erros HTTP e Swagger UI. Para abrir tudo no IntelliJ IDEA, importe o `pom.xml` da raiz e selecione o JDK 21.

## Demonstração no Insomnia ou Swagger UI

Ao iniciar com a tabela de usuários vazia, o serviço cria três contas de demonstração com a senha `LogiTrack123!`.

| Perfil | E-mail | Permissões |
| --- | --- | --- |
| CLIENTE | cliente@logitrack.test | Criar, consultar, rastrear e cancelar pedidos próprios |
| ENTREGADOR | entregador@logitrack.test | Consultar atribuições, rastrear e avançar pedidos atribuídos |
| ADMIN | admin@logitrack.test | Gerenciar usuários e consultar ou operar qualquer pedido |

### 1. Obtenha os tokens

Envie `POST http://localhost:8082/auth/login` com corpo JSON.

```json
{
  "email": "cliente@logitrack.test",
  "password": "LogiTrack123!"
}
```

Repita com os e-mails do entregador e do administrador. Guarde cada `accessToken` separadamente. No Insomnia, escolha **Auth → Bearer Token** e cole o token. No Swagger UI, clique em **Authorize** na API desejada e cole apenas o valor do token. A validade é de uma hora. Uma troca de perfil vale para novos logins, e tokens já emitidos permanecem válidos até expirar.

### 2. Crie e consulte um pedido

Com o token de cliente, envie `POST http://localhost:8083/orders`.

```json
{
  "address": "Rua das Flores, 42"
}
```

A resposta HTTP 201 contém `id`, `customerId`, `address`, `status` e `version`. Substitua `{id}` nas próximas URLs pelo UUID retornado. Consulte `GET http://localhost:8083/orders/{id}` e confira o status `CRIADO`. O titular é identificado pelo JWT.

### 3. Acompanhe a atribuição e a entrega

Com o token do entregador, abra `GET http://localhost:8084/deliveries`. Quando o Kafka processar a criação, o pedido aparecerá na lista do entregador escolhido. Com mais de um entregador cadastrado, o administrador pode identificar a atribuição em `GET http://localhost:8084/deliveries/{id}`.

Envie `PATCH http://localhost:8083/orders/{id}/status` com o token do entregador atribuído e este corpo.

```json
{ "status": "COLETADO" }
```

Repita com `EM_ROTA` e depois `ENTREGUE`. Com o token do cliente, consulte `GET http://localhost:8085/tracking/{id}`. O histórico deve conter as quatro versões, de 0 a 3, com o horário de cada evento. O processamento é assíncrono. Se a última mudança ainda não aparecer, consulte novamente após alguns segundos.

### 4. Teste cancelamento e autorização

Crie outro pedido e, antes da coleta, use `DELETE http://localhost:8083/orders/{id}` como titular. O pedido permanece disponível com o status `CANCELADO`. A consulta ao histórico mostrará a criação e o cancelamento.

| Cenário | Resposta esperada |
| --- | --- |
| Consultar pedido sem JWT ou com JWT expirado | 401 |
| Listar usuários como cliente em `GET http://localhost:8081/users` | 403 |
| Cliente consultar um pedido de outro cliente | 403 |
| Consultar pedido inexistente | 404 |
| Pular a coleta, retroceder etapa ou cancelar após a coleta | 409 |
| Repetir um e-mail no cadastro de usuário | 409 |

Para cadastrar um usuário, use o token de administrador em `POST http://localhost:8081/users` com os campos `email`, `password` e `role`. Para mudar o perfil, use `PATCH http://localhost:8081/users/{id}/role` com `{"role":"ENTREGADOR"}`. Nesse endpoint, o ID é o número do usuário.

## Arquitetura e consistência

```mermaid
flowchart TD
    A[Auth] -->|Verifica credenciais| U[Users]
    O[Orders] -->|Grava pedido e evento| P[(PostgreSQL)]
    P -->|Publicador de Orders| K[Kafka]
    K -->|Grupo delivery| D[Delivery]
    K -->|Grupo tracking| T[Tracking]
    D -->|Lista entregadores| U
    O -->|Confere atribuição| D
    T -->|Confere acesso| O
    T --> H[(DynamoDB)]
```

Cada serviço relacional usa um banco próprio. O PostgreSQL permite impor unicidade de e-mail, controlar alterações concorrentes por versão e gravar o pedido junto do evento pendente na mesma transação. A consulta do histórico sempre utiliza o UUID do pedido, o que favorece uma tabela DynamoDB particionada por `orderId` e ordenada por `version`.

O publicador lê a tabela `outbox`, envia JSON com a chave Kafka igual ao UUID e remove o registro após a confirmação. Uma falha depois do envio pode causar reentrega. O serviço de entregas protege a atribuição pela chave do pedido e registra cancelamentos inclusive quando chegam antes da criação. O histórico usa a combinação de pedido e versão para evitar duplicatas.

| Tópico | Origem | Grupo delivery | Grupo tracking |
| --- | --- | --- | --- |
| `order-created` | Criação em Orders | Seleciona entregador | Grava versão 0 |
| `order-status` | Mudança de status em Orders | Desativa a atribuição em cancelamentos | Grava próximas versões |

Exemplo de evento publicado em `order-status`

```json
{
  "orderId": "963007f9-a520-48f4-b284-4c036c2940bb",
  "status": "COLETADO",
  "version": 1,
  "occurredAt": "2026-12-04T12:30:00Z"
}
```

## Testes

Com JDK 21 e Maven 3.9, execute na raiz

```sh
mvn clean verify
```

A suíte usa JUnit 5, Mockito, MockMvc e um servidor HTTP simulado para conferir as chamadas ao DynamoDB. Não exige Docker. O Maven gera um `target/app.jar` por serviço.

Para testar os contêineres reais, aguarde as cinco APIs e use as três contas iniciais com um único entregador. Em outro terminal, na raiz, execute

```sh
mvn -pl tracking-service -am test "-Dtest=LogiTrackIT" "-Dsurefire.failIfNoSpecifiedTests=false"
```

Esse teste cria dois pedidos e mantém os registros para consulta. Ele verifica login, perfis, atribuição, transições, cancelamento e histórico. Se alterar a senha de demonstração, defina também `DEMO_PASSWORD` no terminal do teste.

## Configuração e diagnóstico

Os valores padrão do Compose são exclusivos para demonstração local. Para personalizar a primeira inicialização, defina `JWT_SECRET` (mínimo de 32 bytes), `INTERNAL_KEY`, `DB_PASSWORD` e `DEMO_PASSWORD` em um arquivo `.env` na raiz. As senhas iniciais não alteram usuários de volumes existentes. Os endpoints internos do user-service usam `X-Service-Key`. O cliente do DynamoDB usa a região `us-east-1` e as credenciais fictícias `test/test`.

- Se uma API não responder, confira `docker compose ps -a` e `docker compose logs nome-do-servico`.
- Se a atribuição demorar, verifique se existe um usuário ENTREGADOR e consulte os logs de order-service e delivery-service.
- Para conferir a tabela no emulador, execute `docker compose exec localstack awslocal dynamodb describe-table --table-name tracking`.
- O LocalStack é um emulador de desenvolvimento. A tabela é inicializada pelo Compose e o estado do emulador pode ser perdido ao recriar o ambiente. Os offsets do Kafka têm volume próprio.

### Validação local em 4 de dezembro de 2026

A stack foi construída e executada no Docker Desktop com WSL2 e contêineres Linux. `mvn clean verify` passou com 23 testes, sem falhas, erros ou testes ignorados. O `LogiTrackIT` passou contra os cinco serviços reais, PostgreSQL, Kafka e DynamoDB no LocalStack, após corrigir a leitura de respostas com o tipo `application/x-amz-json-1.0`.

Foram conferidos por HTTP os três logins, JWT ausente e inválido (401), senha incorreta (401), restrições de perfil (403), criação e consulta de pedidos, atribuição automática, sequência CRIADO → COLETADO → EM_ROTA → ENTREGUE, transições inválidas (409), cancelamento e histórico. Os cinco Swagger UI, seus arquivos CSS e JavaScript e os contratos OpenAPI responderam 200. Os grupos `delivery` e `tracking` consumiram `order-created` e `order-status` com lag zero, e a outbox ficou vazia. Os pedidos e históricos criados pelos testes foram preservados.
