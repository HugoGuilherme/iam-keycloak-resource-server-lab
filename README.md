# IAM Lab API

Projeto 2 do laboratório de segurança. Esta API é um Resource Server Spring Boot protegido por JWT emitido pelo Keycloak.

Ela não faz login local, não armazena usuário, não valida senha e não gera token próprio. O Keycloak cuida de usuários, senhas, roles, grupos, MFA, login, SSO e emissão de JWT.

## Arquitetura

Fluxo principal:

1. O usuário autentica no Keycloak.
2. O Keycloak emite um Access Token JWT.
3. O cliente envia o token para a API no header `Authorization`.
4. A API valida o token usando `issuer-uri`.
5. A API extrai roles do token e aplica autorização por endpoint.

Configuração principal:

```yaml
spring:
  security:
    oauth2:
      resourceserver:
        jwt:
          issuer-uri: ${KEYCLOAK_ISSUER_URI:http://localhost:8081/realms/iam-lab}

keycloak:
  client-id: ${KEYCLOAK_CLIENT_ID:spring-api}
```

## Endpoints

| Método | Rota | Acesso | Descrição |
| --- | --- | --- | --- |
| `GET` | `/api/public` | Público | Endpoint aberto |
| `GET` | `/api/user/profile` | `USER` ou `ADMIN` | Retorna claims úteis do usuário autenticado |
| `GET` | `/api/admin/dashboard` | `ADMIN` | Retorna claims úteis do administrador autenticado |

## Resposta Protegida

Os endpoints protegidos retornam um resumo seguro do token:

```json
{
  "message": "User endpoint - requires USER or ADMIN role",
  "subject": "user-id",
  "username": "hugo",
  "email": "hugo@example.com",
  "name": "Hugo",
  "issuer": "http://localhost:8081/realms/iam-lab",
  "audience": ["spring-api"],
  "roles": ["ROLE_USER"],
  "issuedAt": "2026-05-02T01:00:00Z",
  "expiresAt": "2026-05-02T01:05:00Z",
  "timestamp": "2026-05-02T01:00:10Z"
}
```

## Roles

A API converte roles do Keycloak para authorities do Spring Security:

- `realm_access.roles`
- `resource_access.<client-id>.roles`

Exemplos:

- `USER` vira `ROLE_USER`
- `ADMIN` vira `ROLE_ADMIN`

Regras aplicadas:

- `/api/user/**`: `ROLE_USER` ou `ROLE_ADMIN`
- `/api/admin/**`: `ROLE_ADMIN`

## Erros 401 e 403

As respostas de segurança usam `application/problem+json`.

Sem token ou com token inválido:

```json
{
  "title": "Não autenticado",
  "detail": "Envie um token Bearer JWT válido emitido pelo Keycloak",
  "status": 401,
  "instance": "/api/user/profile",
  "timestamp": "2026-05-02T01:00:00Z"
}
```

Token válido sem role suficiente:

```json
{
  "title": "Acesso negado",
  "detail": "O token é válido, mas não possui a role necessária para acessar este recurso",
  "status": 403,
  "instance": "/api/admin/dashboard",
  "timestamp": "2026-05-02T01:00:00Z"
}
```

## Swagger

Swagger UI:

```text
http://localhost:8080/swagger-ui.html
```

O OpenAPI está configurado com Bearer JWT. Para testar endpoints protegidos:

1. Acesse o Swagger.
2. Clique em `Authorize`.
3. Informe apenas o token JWT, sem prefixo `Bearer`.
4. Execute `/api/user/profile` ou `/api/admin/dashboard`.

## Execução

Subir o Keycloak local:

```bash
docker compose up -d
```

Rodar a API:

```bash
./mvnw spring-boot:run
```

Variáveis opcionais:

```bash
export KEYCLOAK_ISSUER_URI=http://localhost:8081/realms/iam-lab
export KEYCLOAK_CLIENT_ID=spring-api
```

## Testes Rápidos

Endpoint público:

```bash
curl -i http://localhost:8080/api/public
```

Endpoint protegido sem token:

```bash
curl -i http://localhost:8080/api/user/profile
```

Resultado esperado: `401 Unauthorized`.

Endpoint protegido com token:

```bash
curl -i http://localhost:8080/api/user/profile \
  -H "Authorization: Bearer $TOKEN"
```

Endpoint admin:

```bash
curl -i http://localhost:8080/api/admin/dashboard \
  -H "Authorization: Bearer $TOKEN"
```

Se o token for válido, mas não tiver role `ADMIN`, o resultado esperado é `403 Forbidden`.

## Logs De Auditoria

Eventos registrados:

- `AUDIT public_access`
- `AUDIT protected_access`
- `AUDIT authentication_required`
- `AUDIT access_denied`

Os logs registram usuário, rota e método. Tokens e senhas não são registrados.

## Riscos Mitigados

| Risco | Mitigação |
| --- | --- |
| API duplicando autenticação | Login, senha, MFA e SSO ficam no Keycloak |
| Token inválido acessando recurso protegido | Spring Security valida assinatura, emissor e expiração |
| Usuário autenticado acessando área indevida | Autorização por roles em cada grupo de endpoint |
| Erros de segurança inconsistentes | Handlers dedicados para `401` e `403` |
| Vazamento de token em logs | Auditoria não registra token |
| Swagger sem instrução de autenticação | OpenAPI declara Bearer JWT |

## Testes Automatizados

```bash
./mvnw test
```

Os testes cobrem:

- endpoint público aberto
- `401` em endpoints protegidos sem token
- `403` com token válido sem role suficiente
- retorno de claims úteis em endpoint protegido
