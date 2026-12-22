# DARIO Responde — implementação atual

O backend possui um módulo educativo que conduz sessões a partir de conteúdos e etapas previamente cadastrados. A experiência de quiz no frontend ainda está em desenvolvimento.

## Conteúdos e etapas

Cada conteúdo educativo armazena título, descrição, categoria, tipo, fonte, URL da fonte e disponibilidade. As etapas de um conteúdo são ordenadas e podem ser mensagens, perguntas ou finalizações. Perguntas oferecem alternativas e cada alternativa pode apontar para a próxima etapa.

## Fluxo de uma sessão

1. O usuário autenticado inicia uma sessão para um conteúdo disponível.
2. A API carrega a primeira etapa cadastrada.
3. Etapas do tipo mensagem avançam pelo endpoint de avanço.
4. Para uma pergunta, a API retorna as alternativas disponíveis. O usuário envia uma resposta vinculada à etapa atual.
5. A resposta é registrada e o fluxo segue para a próxima etapa configurada.
6. Ao atingir a etapa de finalização, a sessão é concluída e uma movimentação de 25 XP é registrada uma única vez.

A API valida a propriedade da sessão, impede respostas duplicadas para uma pergunta da mesma sessão e confirma que a alternativa enviada pertence à etapa atual.

## Endpoints disponíveis

- `GET /api/educacao/conteudos/ativos`: lista os conteúdos disponíveis.
- `/api/educacao/conteudos`: consulta e operações de gerenciamento de conteúdos.
- `POST /api/educacao/sessoes`: inicia uma sessão.
- `GET /api/educacao/sessoes` e `GET /api/educacao/sessoes/{sessaoId}`: consultam sessões do usuário autenticado.
- `POST /api/educacao/sessoes/{sessaoId}/respostas`: registra a resposta da pergunta atual.
- `POST /api/educacao/sessoes/{sessaoId}/avancar`: avança uma etapa de mensagem.

As operações de sessão são associadas ao usuário autenticado. O fluxo de quiz disponível ao usuário na interface web ainda não está implementado.
