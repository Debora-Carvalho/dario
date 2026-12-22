<p align="center">
  <img src=".github/assets/banner-projeto-dario.png" alt="DARIO - hábitos saudáveis, um dia de cada vez" width="100%" />
</p>

<h1 align="center">DARIO</h1>

<p align="center">
  Plataforma gamificada de autocuidado e incentivo a hábitos saudáveis.
</p>

<p align="center">
  <a href="https://dario-saude.vercel.app/">
    <img src="https://img.shields.io/badge/Acessar%20plataforma-Vercel-c07e14?style=for-the-badge&logo=vercel&logoColor=white" alt="Acessar plataforma na Vercel" />
  </a>
  <a href="https://dario-api-mwk6.onrender.com/swagger-ui/index.html">
    <img src="https://img.shields.io/badge/API-Swagger-c07e14?style=for-the-badge&logo=swagger&logoColor=black" alt="Documentação da API no Swagger" />
  </a>
</p>

**Repositório do GitHub:** https://github.com/Debora-Carvalho/dario

**Link de acesso à Plataforma:** https://dario-saude.vercel.app/

**Link de acesso à API (Swagger):** https://dario-api-mwk6.onrender.com/swagger-ui/index.html

<h2>
  <img src=".github/assets/icon-dario-sobre.png" width="28" alt="" />
  Sobre o projeto
</h2>

O **DARIO** é uma plataforma digital de saúde pública voltada ao autocuidado, à prevenção e à construção de hábitos saudáveis. O projeto parte de um desafio cotidiano: é difícil incorporar e manter esses hábitos sem estímulos e ferramentas acessíveis que apoiem a continuidade.

A proposta é tornar esse cuidado mais interativo por meio de missões, atividades de bem-estar, acompanhamento de progresso e conteúdos educativos. A gamificação — com pontos de experiência (XP) e registro de atividades — busca incentivar a participação sem substituir orientações ou atendimento profissional de saúde.

**Objetivo:** promover a conscientização sobre saúde preventiva e apoiar mudanças positivas na rotina, tornando o autocuidado mais acessível e contínuo.

**Autoria:** projeto desenvolvido individualmente por **Débora Carvalho**.

### Objetivos de Desenvolvimento Sustentável (ODS)

O DARIO se relaciona principalmente às seguintes ODSs da Agenda 2030:

- **ODS 3 — Saúde e Bem-Estar:** as missões, os registros de atividades físicas, as sessões de meditação e o mapa de serviços de saúde e espaços de bem-estar apoiam a promoção da saúde e hábitos saudáveis.
- **ODS 4 — Educação de Qualidade:** o DARIO Responde oferece conversas educativas guiadas sobre saúde, com conteúdos, perguntas, alternativas e explicações, apoiando o acesso à educação em saúde.
- **ODS 11 — Cidades e Comunidades Sustentáveis:** o mapa permite localizar serviços de saúde e espaços públicos de lazer próximos às coordenadas do usuário, facilitando a descoberta de recursos locais.

### Funcionalidades implementadas

- **Conta e perfil:** cadastro, autenticação com token JWT e edição de informações do usuário; seleção de avatar e alternância de tema na interface.
- **Missões diárias:** consulta das missões do dia e atualização de status (concluída, parcial ou ignorada), com XP associado à conclusão.
- **Exercícios e atividade física:** consulta e gerenciamento de exercícios, incluindo visibilidade, e registro de atividades físicas realizadas.
- **Meditação guiada:** sessões com temporizador, orientação visual de respiração, controles de início/pausa e faixas de áudio; conclusão registrada pela API.
- **Eventos e campanhas:** calendário de eventos, filtros e gerenciamento de eventos próprios; campanhas de saúde são exibidas na página.
- **Mapa:** busca e filtro de locais de saúde e bem-estar, com resultados e marcadores em mapa interativo.
- **DARIO Responde:** chat educativo guiado por conteúdos sobre mitos e verdades ou prevenção e saúde. A pessoa escolhe um conteúdo, acompanha mensagens, responde às alternativas e recebe explicações; ao concluir a sessão, ganha 25 XP.
- **Progresso e gamificação:** a Home consulta no backend o XP total, o total de missões concluídas e a sequência atual de dias ativos. O backend concede XP por missões, exercícios, meditações e sessões educativas concluídas; missões, atividades físicas e meditações também registram dias ativos.
- **Painel de resultados (`/painel`):** exibe XP acumulado, missões concluídas, dias ativos e sequência atual. Inclui um gráfico de evolução mensal dos últimos seis meses e a distribuição histórica por autocuidado, exercícios, hidratação, meditações e alimentação. A contagem de conquistas é representada pelo total de missões concluídas.

O painel carrega seus indicadores e gráficos da API autenticada `GET /api/usuarios/{usuarioId}/painel`. A Home consulta o resumo em `GET /api/usuarios/{usuarioId}/resumo`.

<h2>
  <img src=".github/assets/icon_tecnologias.png" width="25" alt="" />
  Tecnologias
</h2>

| Camada                    | Tecnologias                                                             |
| ------------------------- | ----------------------------------------------------------------------- |
| Frontend                  | React, TypeScript, Vite, React Router, Axios e Leaflet                  |
| Hospedagem do frontend    | Vercel                                                                  |
| Backend                   | Java 25, Spring Boot 4.2, Spring Web, Spring Data JPA e Spring Security |
| Persistência e migrations | PostgreSQL, Neon, Hibernate e Flyway                                    |
| API                       | REST, Springdoc OpenAPI e Swagger UI                                    |
| Testes backend            | JUnit e Mockito                                                         |
| Ferramentas backend       | Maven e Google Java Format via Spotless                                 |

<h2>
  <img src=".github/assets/icon_arquitetura.png" width="25" alt="" />
  Estrutura do repositório
</h2>

```text
dario/
├── .github/assets/       # Banner e ícones usados na documentação
├── backend/              # API Java com Spring Boot
│   └── src/
│       ├── main/java/    # Controllers, services, repositories, DTOs e models
│       ├── main/resources/db/migration/  # Migrations Flyway
│       └── test/java/    # Testes automatizados
├── docs/                 # Requisitos, regras de negócio e diretrizes
└── frontend/             # Aplicação React + TypeScript
    └── src/
        ├── features/     # Funcionalidades e páginas
        ├── components/   # Componentes reutilizáveis
        ├── contexts/     # Estado compartilhado
        └── services/     # Integração com a API
```

O backend organiza a aplicação em camadas: **controllers** recebem as requisições HTTP, **services** concentram as regras de negócio, **repositories** acessam os dados e **DTOs** definem os contratos da API. As migrations versionam o schema do banco.

<h2>
  <img src=".github/assets/icon_requisitos.png" width="25" alt="" />
  Documentação do projeto
</h2>

- [Requisitos funcionais](docs/requisitos_funcionais.md)
- [Regras de negócio](docs/regras_negocio.md)
- [Diretrizes do backend](docs/diretrizes_backend.md)
- [Módulo educativo — DARIO Responde](docs/modulo_educativo.md)

<h2>
  <img src=".github/assets/icon_instalacao.png" width="25" alt="" />
  Executar localmente
</h2>

### Pré-requisitos

- Node.js e npm.
- JDK 25.
- PostgreSQL acessível (local ou instância Neon).

### Frontend

Na pasta `frontend`, instale as dependências e inicie o servidor de desenvolvimento:

```powershell
cd frontend
npm install
$env:VITE_API_URL = "http://localhost:8080"
npm run dev
```

O Vite informa no terminal o endereço local da aplicação.

### Backend

Configure as variáveis de ambiente exigidas pela aplicação. Não coloque credenciais no README ou em arquivos versionados.

```powershell
$env:DB_URL = "jdbc:postgresql://<host>:5432/<database>?sslmode=require"
$env:DB_USERNAME = "<username>"
$env:DB_PASSWORD = "<password>"
$env:JWT_SECRET = "<secret>"
```

Na pasta `backend`, inicie a API:

```powershell
cd backend
.\mvnw.cmd spring-boot:run
```

O backend aplica as migrations Flyway na inicialização e, por padrão, atende em `http://localhost:8080`. A aplicação valida o schema existente; configure um banco de desenvolvimento, não o banco de produção.

<h2>
  <img src=".github/assets/icon_testes.png" width="25" alt="" />
  Testes e validações
</h2>

Para executar os testes do backend, com as variáveis de ambiente e o banco de desenvolvimento configurados:

```powershell
cd backend
.\mvnw.cmd test
```

Para validar a compilação do frontend:

```powershell
cd frontend
npm run build
```

<h2>
  <img src=".github/assets/icon_doc_api.png" width="25" alt="" />
  API e Swagger
</h2>

Com o backend em execução, a documentação interativa da API está disponível localmente em:

**Swagger UI:** [http://localhost:8080/swagger-ui/index.html](http://localhost:8080/swagger-ui/index.html)

**API publicada:** [https://dario-api-mwk6.onrender.com/swagger-ui/index.html](https://dario-api-mwk6.onrender.com/swagger-ui/index.html)

<h2>
  <img src=".github/assets/icon_sobre.png" width="25" alt="" />
  Contato
</h2>

Os links abaixo podem ser ajustados para os perfis e o portfólio da autora:

[![GitHub](https://img.shields.io/badge/GitHub-Debora--Carvalho-c07e14?style=for-the-badge&logo=github)](https://github.com/Debora-Carvalho)
[![LinkedIn](https://img.shields.io/badge/LinkedIn-Acessar%20perfil-c07e14?style=for-the-badge&logo=linkedin)](https://www.linkedin.com/in/debora-vieira-carvalho-45a478205/)
[![Portfólio](https://img.shields.io/badge/Portf%C3%B3lio-Acessar%20site-c07e14?style=for-the-badge)](https://portfolio-deboracarvalho-dev.vercel.app/)

<h2>
  <img src=".github/assets/icon_software_license.png" width="25" alt="" />
  Licença
</h2>

Este projeto está coberto pelo arquivo [`LICENSE`](LICENSE), que reserva os direitos autorais a Débora Carvalho e permite acesso e estudo para fins educacionais e de avaliação, sujeito às condições descritas no documento. **Não é uma licença open source**: reutilização, redistribuição ou uso comercial dependem de autorização prévia. Materiais de terceiros permanecem sujeitos às respectivas licenças.
