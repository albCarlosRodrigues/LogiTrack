# Rastreamento • tracking-service

O grupo Kafka `tracking` lê os dois tópicos. O DynamoDB no LocalStack recebe um PutItem por evento na tabela `tracking`. A chave de partição é `orderId` e a chave de ordenação numérica é `version`. A mesma versão sobrescreve a mesma entrada. Antes de executar Query, o serviço encaminha o JWT ao order-service para conferir o acesso. Durante o consumo assíncrono a resposta pode estar vazia.

## API na porta 8085

[Swagger UI](http://localhost:8085/swagger-ui.html) · [Contrato OpenAPI](src/main/resources/static/openapi.json)

| Método e rota | Operação | Acesso |
| --- | --- | --- |
| `GET /tracking/{id}` | Consultar histórico em ordem de versão | Titular, entregador atribuído ou ADMIN |

## Execução e testes

Na raiz do repositório, execute `docker compose up --build` para iniciar o ambiente completo. As variáveis e o fluxo de demonstração estão no [guia principal](../README.md). O Dockerfile usa a raiz como contexto para compilar também o módulo de segurança.

Para executar os testes deste serviço e das dependências locais, use `mvn -pl tracking-service -am test` na raiz.
