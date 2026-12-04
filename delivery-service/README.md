# Entregas • delivery-service

O grupo Kafka `delivery` recebe `order-created` e `order-status`. O hash do UUID seleciona um índice na lista ordenada de entregadores. A chave primária impede nova atribuição em reentregas. Uma marca de cancelamento bloqueia a atribuição mesmo se o cancelamento chegar primeiro. Sem entregadores cadastrados, o consumidor tenta novamente a cada três segundos.

## API na porta 8084

[Swagger UI](http://localhost:8084/swagger-ui.html) · [Contrato OpenAPI](src/main/resources/static/openapi.json)

| Método e rota | Operação | Acesso |
| --- | --- | --- |
| `GET /deliveries` | Listar minhas atribuições não canceladas | ENTREGADOR |
| `GET /deliveries/{id}` | Consultar atribuição pelo ID do pedido | Entregador atribuído ou ADMIN |

## Execução e testes

Na raiz do repositório, execute `docker compose up --build` para iniciar o ambiente completo. As variáveis e o fluxo de demonstração estão no [guia principal](../README.md). O Dockerfile usa a raiz como contexto para compilar também o módulo de segurança.

Para executar os testes deste serviço e das dependências locais, use `mvn -pl delivery-service -am test` na raiz.
