# DARIO Responde — implementação atual

O DARIO Responde é uma experiência de chat educativo guiado, disponível na aplicação web em `/dario-responde` e apoiada pelo módulo educativo do backend. As conversas são conduzidas por conteúdos e etapas previamente cadastrados; não são respostas livres de um chatbot generativo.

## Conteúdos e etapas

Cada conteúdo educativo armazena título, descrição, categoria, tipo, fonte, URL da fonte e disponibilidade. As etapas de um conteúdo são ordenadas e podem ser mensagens, perguntas ou finalizações. Perguntas oferecem alternativas e cada alternativa pode apontar para a próxima etapa.

## Experiência implementada

- A pessoa escolhe uma categoria — Mitos e Verdades ou Prevenção e Saúde — e um conteúdo educativo disponível.
- A conversa apresenta as mensagens do conteúdo e permite avançar pelas etapas.
- Nas perguntas, a pessoa seleciona uma alternativa e recebe feedback com a explicação cadastrada.
- A interface exibe a fonte do conteúdo quando ela está disponível.
- Ao concluir a sessão, o usuário recebe 25 XP, uma única vez.

O backend valida a propriedade da sessão, impede respostas duplicadas para uma pergunta da mesma sessão e confirma que a alternativa enviada pertence à etapa atual.

## Endpoints disponíveis

- `GET /api/educacao/conteudos/ativos`: lista os conteúdos disponíveis.
- `/api/educacao/conteudos`: consulta e operações de gerenciamento de conteúdos.
- `POST /api/educacao/sessoes`: inicia uma sessão.
- `GET /api/educacao/sessoes` e `GET /api/educacao/sessoes/{sessaoId}`: consultam sessões do usuário autenticado.
- `POST /api/educacao/sessoes/{sessaoId}/respostas`: registra a resposta da pergunta atual.
- `POST /api/educacao/sessoes/{sessaoId}/avancar`: avança uma etapa de mensagem.

As operações de sessão são associadas ao usuário autenticado. O gerenciamento de conteúdos educativos é restrito a administradores.
