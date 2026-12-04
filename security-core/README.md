# security-core

Biblioteca Maven compartilhada pelos cinco microsserviços do [LogiTrack](../README.md). Cada aplicação importa `SecurityConfig` com `@Import(SecurityConfig.class)` e inclui a biblioteca no próprio JAR. Por isso, o módulo não tem porta, contêiner ou processo próprio.

## Como uma requisição é autorizada

1. O [auth-service](../auth-service/README.md) verifica as credenciais com o [user-service](../user-service/README.md) e emite um JWT válido por uma hora.
2. O cliente envia `Authorization: Bearer <token>` nas requisições protegidas. Cada serviço valida o token localmente, sem manter sessão HTTP.
3. `Tokens` verifica a assinatura HS256, o emissor `logitrack`, a expiração e o perfil. O campo `sub` deve conter o ID numérico do usuário.
4. `SecurityConfig` registra um `Actor` com o ID e o perfil no contexto do Spring Security. Os controladores usam `@AuthenticationPrincipal` para receber essa identidade e `@PreAuthorize` para restringir operações por perfil.

Os perfis de usuário são `ADMIN`, `CLIENTE` e `ENTREGADOR`. Cada serviço aplica as regras do seu domínio. Por exemplo, o [order-service](../order-service/README.md) verifica se o cliente é titular do pedido e consulta a atribuição quando o solicitante é entregador.

## Configuração

| Variável | Onde configurar | Finalidade |
| --- | --- | --- |
| `JWT_SECRET` | Nos cinco serviços | Chave compartilhada de pelo menos 32 bytes em UTF-8 para assinatura e validação dos tokens |
| `INTERNAL_KEY` | Em user-service, auth-service e delivery-service | Chave compartilhada para chamadas internas ao user-service |

O [Docker Compose](../docker-compose.yml) fornece valores de demonstração. Para alterá-los, defina as variáveis no arquivo `.env` da raiz antes de iniciar o ambiente.

As rotas `/internal/**` exigem o perfil técnico `SERVICE`, atribuído somente quando o cabeçalho `X-Service-Key` corresponde à chave configurada. Um JWT de administrador não concede esse perfil.

## Rotas e respostas HTTP

O login em `/auth/login`, a documentação em `/swagger-ui.html` e `/openapi.json`, os recursos em `/webjars/**` e a rota `/error` permitem acesso sem autenticação. A biblioteca fornece a interface do Swagger. Cada serviço mantém seu próprio contrato OpenAPI.

| Código | Quando ocorre |
| --- | --- |
| 401 | A requisição protegida chegou sem autenticação válida ou o token enviado é inválido ou expirou. |
| 403 | A identidade foi reconhecida, mas não tem permissão para a operação. |
| 503 | Uma chamada HTTP entre serviços gerou `ResourceAccessException`, por exemplo, por falha de conexão. |

Quando um serviço chamado retorna um erro HTTP que gera `RestClientResponseException`, o componente `ApiErrors` preserva o código de resposta e descarta o corpo recebido.

## Compilação e testes

Na raiz do repositório, execute `mvn -pl security-core -am package` para gerar o JAR da biblioteca com Java 21.

Os testes de assinatura e autorização ficam nos módulos consumidores. Para executar os [testes de autenticação](../auth-service/src/test/java/br/com/logitrack/auth/service/AuthServiceTest.java) e os [testes HTTP de pedidos](../order-service/src/test/java/br/com/logitrack/order/controller/OrderApiTest.java), use `mvn -pl auth-service,order-service -am test`. Essa seleção também verifica o acesso público ao Swagger UI e ao contrato OpenAPI.
