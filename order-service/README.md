# Pedidos • order-service

O cliente cria pedidos em seu próprio nome. O administrador também pode criar e consultar. Apenas o entregador atribuído ou um administrador avança o pedido. O cancelamento só é aceito em CRIADO. A versão evita gravações concorrentes. O publicador lê a tabela outbox a cada 500 ms e remove os eventos após confirmação do Kafka.

## API na porta 8083

[Swagger UI](http://localhost:8083/swagger-ui.html) · [Contrato OpenAPI](src/main/resources/static/openapi.json)

| Método e rota | Operação | Acesso |
| --- | --- | --- |
| `POST /orders` | Criar pedido | CLIENTE ou ADMIN |
| `GET /orders/{id}` | Consultar pedido | Titular, entregador atribuído ou ADMIN |
| `PATCH /orders/{id}/status` | Avançar uma etapa | Entregador atribuído ou ADMIN |
| `DELETE /orders/{id}` | Cancelar antes da coleta | Titular ou ADMIN |

## Execução e testes

Na raiz do repositório, execute `docker compose up --build` para iniciar o ambiente completo. As variáveis e o fluxo de demonstração estão no [guia principal](../README.md). O Dockerfile usa a raiz como contexto para compilar também o módulo de segurança.

Para executar os testes deste serviço e das dependências locais, use `mvn -pl order-service -am test` na raiz.
