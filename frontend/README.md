# Frontend DARIO

Aplicação web do DARIO desenvolvida com React, TypeScript e Vite. As páginas implementadas incluem boas-vindas, cadastro, login, início, missões, exercícios em casa, meditação guiada, mapa, eventos e edição do perfil.

## Executar localmente

Requer Node.js e npm. Na pasta `frontend`:

```powershell
npm install
$env:VITE_API_URL = "http://localhost:8080"
npm run dev
```

O Vite inicia o servidor local e informa o endereço no terminal. `VITE_API_URL` define a URL base do backend; sem essa variável, o frontend usa `http://localhost:8080`.

## Build e lint

```powershell
npm run build
npm run lint
```

O frontend usa Axios para consumir a API e envia o token JWT nas requisições autenticadas. A Home carrega da API os indicadores de XP total, missões concluídas e sequência de dias ativos. O DARIO Responde ainda não possui uma página/fluxo de quiz no frontend.

O deploy do frontend é feito na Vercel. Consulte o [README principal](../README.md) para os links publicados e a apresentação do projeto.
