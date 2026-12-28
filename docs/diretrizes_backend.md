# DARIO — Backend implementado

Este documento descreve a estrutura e as integrações presentes no backend atual.

## Tecnologias

- Java 25 e Spring Boot 4.2.0.
- Spring Web MVC, Spring Data JPA, Hibernate e Spring Security.
- PostgreSQL hospedado no Neon e migrations Flyway.
- Jakarta Bean Validation.
- Springdoc OpenAPI / Swagger UI.
- BCrypt para senhas.
- Maven e Google Java Format via Spotless.
- JUnit e Mockito nos testes.

## Organização do código

O backend está em `backend/src/main/java/br/com/dario/`:

| Pacote | Responsabilidade |
|---|---|
| `controller/` | Endpoints REST e respostas HTTP |
| `service/` | Regras de negócio e coordenação das operações |
| `repository/` | Consultas e persistência via Spring Data JPA |
| `model/` | Entidades persistidas |
| `dto/` | Contratos de requisição e resposta |
| `enums/` | Categorias, estados e origens de domínio |
| `config/` | Configuração de segurança, CORS, JWT e OpenAPI |
| `exception/` | Exceções e tratamento global |

As migrations SQL ficam em `backend/src/main/resources/db/migration/`. O Flyway as executa na inicialização e o Hibernate está configurado para validar o schema (`ddl-auto: validate`).

## Módulos expostos pela API

| Módulo | Base das rotas | Comportamentos implementados |
|---|---|---|
| Autenticação, usuários e resumo da Home | `/api/auth`, `/api/usuarios` | Login, cadastro, operações de perfil e resumo de progresso |
| Painel de resultados | `/api/usuarios/{usuarioId}/painel` | Indicadores pessoais, evolução mensal e distribuição por categoria |
| Sentimentos | `/api/usuarios/{usuarioId}/sentimentos` | Registro diário, consulta do sentimento atual e resumo mensal |
| Missões | `/api/missoes`, `/api/usuarios/{usuarioId}/missoes` | Catálogo, atribuições diárias e atualização de status |
| Exercícios e atividade física | `/api/usuarios/{usuarioId}/exercicios`, `/api/usuarios/{usuarioId}/atividades-fisicas` | Gerenciamento de exercícios e registros de atividades |
| Meditação | `/api/meditacoes`, `/api/usuarios/{usuarioId}/meditacoes` | Catálogo e histórico de realizações |
| Eventos e campanhas | `/api/usuarios/{usuarioId}/eventos`, `/api/campanhas` | Gerenciamento e consulta de eventos e campanhas |
| Mapa | `/api/usuarios/{usuarioId}/mapa/locais` | Consulta de locais próximos |
| Educação | `/api/educacao/conteudos`, `/api/educacao/sessoes` | Conteúdos e sessões educativas |

Os endpoints usam DTOs e validação de entrada. Operações autenticadas restringem o acesso conforme o proprietário do recurso ou o papel administrativo definido para a operação.

## Autenticação e configuração

O login emite token JWT, utilizado pelo frontend nas requisições autenticadas. O backend lê a conexão do banco e o segredo JWT destas variáveis:

```text
DB_URL
DB_USERNAME
DB_PASSWORD
JWT_SECRET
```

O CORS aceita a origem definida em `CORS_ALLOWED_ORIGINS`; a porta é configurável por `PORT` e, por padrão, é `8080`. Não versione credenciais.

## Testes e execução

Os testes ficam em `backend/src/test/java/` e incluem testes de controllers e services com JUnit/Mockito. Com as variáveis de ambiente e banco de desenvolvimento configurados:

```powershell
.\mvnw.cmd test
.\mvnw.cmd spring-boot:run
```

A documentação OpenAPI local fica em `http://localhost:8080/swagger-ui/index.html`.

O resumo exibido na Home é retornado por `GET /api/usuarios/{usuarioId}/resumo`, protegido para o proprietário do perfil ou um administrador. O painel usa `GET /api/usuarios/{usuarioId}/painel`, também restrito ao proprietário ou a um administrador; o endpoint agrega missões concluídas, atividades físicas e meditações.
