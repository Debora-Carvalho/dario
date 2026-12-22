# Backend DARIO

API REST da plataforma DARIO, implementada em Java 25 com Spring Boot 4.2.0. A API usa PostgreSQL, Neon, Spring Data JPA, Flyway, Spring Security, JWT e BCrypt. Os endpoints estão organizados em controllers, services, repositories, models e DTOs.

## Configuração local

Configure estas variáveis de ambiente antes de iniciar a aplicação:

```text
DB_URL=jdbc:postgresql://<host>:5432/<database>?sslmode=require
DB_USERNAME=<username>
DB_PASSWORD=<password>
JWT_SECRET=<secret>
```

Na pasta `backend`, inicie a API:

```powershell
.\mvnw.cmd spring-boot:run
```

Por padrão, a API atende em `http://localhost:8080`. O Flyway executa as migrations na inicialização e o Hibernate valida o schema. Use um banco de desenvolvimento.

## Testes

Com o banco de desenvolvimento e as variáveis configuradas:

```powershell
.\mvnw.cmd test
```

Os testes automatizados usam JUnit e Mockito.

## Documentação da API

Swagger UI local: [http://localhost:8080/swagger-ui/index.html](http://localhost:8080/swagger-ui/index.html).

O resumo da Home está disponível em `GET /api/usuarios/{usuarioId}/resumo` e retorna XP total, missões concluídas e sequência atual de dias ativos.

Consulte também a [documentação técnica do backend](../docs/diretrizes_backend.md) e o [README principal](../README.md).
