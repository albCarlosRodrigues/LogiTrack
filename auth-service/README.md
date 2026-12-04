# Autenticação • auth-service

Confere o e-mail e a senha no user-service pelo canal interno. Emite JWT HS256 por uma hora com o ID do usuário em `sub` e o perfil em `role`. Copie somente `accessToken` para o botão Authorize dos outros serviços.

## API na porta 8082

[Swagger UI](http://localhost:8082/swagger-ui.html) · [Contrato OpenAPI](src/main/resources/static/openapi.json)

| Método e rota | Operação | Acesso |
| --- | --- | --- |
| `POST /auth/login` | Obter token | Público |

## Execução e testes

Na raiz do repositório, execute `docker compose up --build` para iniciar o ambiente completo. As variáveis e o fluxo de demonstração estão no [guia principal](../README.md). O Dockerfile usa a raiz como contexto para compilar também o módulo de segurança.

Para executar os testes deste serviço e das dependências locais, use `mvn -pl auth-service -am test` na raiz.
