# DARIO — Funcionalidades implementadas

Este documento registra os fluxos disponíveis na aplicação React e na API Spring Boot. Cada item abaixo corresponde a comportamento presente no código.

## Conta e perfil

- Cadastro de usuário e autenticação por e-mail e senha.
- Sessão autenticada com token JWT; o frontend permite encerrar a sessão.
- Consulta e edição do perfil do usuário autenticado.
- Seleção de avatar na edição do perfil.
- Alternância entre tema claro e escuro, com preferência mantida no armazenamento local do navegador.

## Página inicial

- Saudação personalizada pelo horário e nome do usuário.
- Mascote com estado visual relacionado à conclusão das missões diárias.
- Seleção de sentimento na interface inicial.
- Exibição de XP total, quantidade de missões concluídas e sequência atual de dias ativos, carregados da API.
- Página autenticada `/painel` com XP acumulado, missões concluídas, dias ativos e sequência atual.
- Gráfico de evolução mensal das atividades registradas nos últimos seis meses e distribuição histórica por categorias registradas no backend.
- Registro diário do sentimento selecionado na Home, com atualização do registro do mesmo dia ao confirmar uma alternativa diferente.
- Resumo mensal no painel com sentimento mais registrado, sentimento menos registrado e calendário dos sentimentos por dia.

## Missões e gamificação

- Consulta das missões atribuídas ao usuário para o dia.
- Atualização do estado para concluída, parcial ou ignorada.
- Concessão de XP ao concluir uma missão e desativação da respectiva movimentação quando a conclusão é desfeita.
- Pontuação de missões variável entre 5 e 20 XP.
- Registro de dias ativos para missões concluídas.
- Armazenamento do histórico de movimentações e consulta do resumo de XP no backend.

## Exercícios e atividade física

- Listagem dos exercícios oficiais, públicos e próprios disponíveis ao usuário.
- Cadastro, edição, atualização parcial e desativação dos exercícios próprios.
- Configuração de visibilidade pública ou privada.
- Registro e consulta de atividades físicas realizadas a partir de exercícios disponíveis.
- Concessão de 15 XP e registro do dia ativo ao registrar atividade física.

## Meditação guiada

- Catálogo de sessões de meditação ativas.
- Sessão guiada com temporizador, orientação visual de respiração e controles para iniciar, pausar, retomar e encerrar.
- Reprodução de faixas de áudio ambiente.
- Registro e consulta do histórico de meditações; cada conclusão registrada concede 10 XP e registra um dia ativo.

## Eventos e campanhas de saúde

- Calendário mensal com navegação entre meses, seleção de data e filtros de eventos.
- Cadastro, edição e exclusão lógica de eventos próprios, com categorias e visibilidade pública ou privada.
- Consulta de eventos públicos e dos eventos do próprio usuário.
- Exibição, consulta e filtragem por período e categoria de campanhas ativas.

## Mapa

- Consulta de locais próximos às coordenadas cadastradas no perfil.
- Exibição e filtro de serviços de saúde e locais de lazer/bem-estar em mapa interativo.
- Pesquisa dos locais apresentados por nome ou endereço.
- Busca externa com OpenStreetMap Overpass, limitada a um raio configurável de 1 a 20 km.

## Conteúdos educativos — DARIO Responde

- API para consultar conteúdos educativos, iniciar uma sessão, avançar mensagens, enviar respostas e consultar sessões do usuário.
- Fluxos compostos por etapas e alternativas que podem direcionar para a próxima etapa.
- Conclusão da sessão com registro de 10 XP, uma única vez por sessão.
- A interface interativa do DARIO Responde no frontend está em desenvolvimento; não há uma rota de quiz publicada na aplicação web.

## Registros de atividade

O backend mantém registros de XP e de dias ativos associados a ações concluídas. No fluxo implementado, missões concluídas, atividades físicas registradas e meditações finalizadas geram dias ativos. O simples acesso à plataforma não gera esse registro.
