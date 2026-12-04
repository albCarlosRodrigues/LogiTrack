# Usuários e perfis • user-service

Mantém os cadastros em PostgreSQL. O índice único de e-mail impede duplicidade. As senhas são armazenadas com BCrypt. Somente as rotas internas usam a chave de serviço. O perfil atualizado entra no próximo token.

## API na porta 8081

[Swagger UI](http://localhost:8081/swagger-ui.html) · [Contrato OpenAPI](src/main/resources/static/openapi.json)

| Método e rota | Operação | Acesso |
| --- | --- | --- |
| `POST /users` | Cadastrar usuário | ADMIN |
| `GET /users` | Listar usuários | ADMIN |
| `PATCH /users/{id}/role` | Alterar perfil | ADMIN |
| `POST /internal/verify` | Verificar credenciais | Serviço |
| `GET /internal/couriers` | Listar IDs de entregadores | Serviço |

## Execução e testes

Na raiz do repositório, execute `docker compose up --build` para iniciar o ambiente completo. As variáveis e o fluxo de demonstração estão no [guia principal](../README.md). O Dockerfile usa a raiz como contexto para compilar também o módulo de segurança.

Para executar os testes deste serviço e das dependências locais, use `mvn -pl user-service -am test` na raiz.
