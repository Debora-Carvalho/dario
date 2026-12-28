# DARIO — Regras de negócio implementadas

Este documento descreve regras que estão aplicadas nos serviços, controllers ou persistência atuais.

## Usuários e acesso

- Usuários são identificados por UUID e e-mail único.
- A senha é armazenada com BCrypt e não é incluída nas respostas de perfil.
- O cadastro público cria usuários sem privilégios administrativos.
- As operações de perfil autenticado utilizam a identidade do token; operações por identificador verificam propriedade ou privilégio administrativo conforme o endpoint.
- O tema claro/escuro é mantido no `localStorage` do navegador.

## Missões e XP

- A primeira consulta diária atribui missões disponíveis ao usuário, mantendo as atribuições daquele dia.
- A conclusão de uma missão cria uma movimentação de XP e registra o dia ativo.
- Cada missão concede entre 5 e 20 XP, conforme a pontuação definida para ela.
- A atualização das pontuações não altera movimentações de XP já registradas.
- Uma missão concluída pode ser desfeita para o estado pendente; nessa operação, a movimentação de XP correspondente é desativada.
- Atribuições de missões são associadas ao usuário proprietário.
- O resumo de XP é calculado a partir das movimentações registradas; o backend também permite consultar o histórico.
- O total de missões concluídas no resumo corresponde às atribuições que permanecem com status concluído.

## Resumo da Home

- O endpoint de resumo retorna o total de XP ativo, a quantidade de atribuições de missão concluídas, o total de dias ativos registrados e a sequência atual de dias ativos do usuário.
- A sequência só permanece ativa se o dia mais recente com atividade for hoje ou ontem.
- A contagem retrocede pelas datas consecutivas; ao encontrar uma lacuna, a sequência é interrompida.
- O cálculo usa o fuso `America/Sao_Paulo`.
- O painel apresenta a contagem total de dias ativos, a evolução mensal dos últimos seis meses e a distribuição histórica por categoria.
- A evolução mensal considera missões concluídas pela data de atribuição, atividades físicas pela data de registro e meditações pela data de realização; datas futuras não entram na série.
- A distribuição considera missões concluídas (incluindo categorias de autocuidado, exercícios, hidratação e alimentação), atividades físicas e meditações registradas.

## Exercícios e atividades físicas

- Exercícios podem ser públicos ou privados. Usuários consultam exercícios públicos e os próprios; somente o proprietário pode atualizar ou desativar seu exercício.
- A atividade física é registrada a partir de um exercício ativo que seja público ou pertença ao usuário.
- Cada atividade física registrada concede 15 XP e registra um dia ativo.

## Meditação

- Somente meditações ativas podem ser registradas como realizadas.
- Cada registro de meditação concede 10 XP e registra um dia ativo.
- O histórico pode ser consultado por usuário, data ou período.

## Dias ativos

- Um dia ativo é registrado quando o usuário conclui uma missão, registra atividade física ou registra uma meditação realizada.
- A data é obtida no fuso `America/Sao_Paulo`.
- A persistência evita duplicar o registro de um mesmo usuário na mesma data.

## Sentimentos

- A seleção do sentimento na Home é registrada uma vez por usuário e por dia no fuso `America/Sao_Paulo`.
- Confirmar outro sentimento no mesmo dia atualiza o registro existente; não cria um novo registro.
- Sentimentos podem ser positivos, negativos ou neutros e são apresentados nessa classificação no painel.
- O painel mensal considera apenas os registros do mês atual e identifica o sentimento mais e o menos registrados.

## Eventos e campanhas

- O usuário pode alterar ou desativar os próprios eventos.
- Eventos privados são retornados ao proprietário; eventos públicos podem ser consultados por outros usuários.
- A exclusão de um evento é lógica: o registro é marcado como inativo.
- Campanhas ativas podem ser consultadas publicamente; criação, atualização e desativação exigem perfil administrador.
- Campanhas podem ser cadastradas para um período específico ou como recorrentes, com validação das datas.

## Mapa

- A busca utiliza as coordenadas registradas no perfil do usuário.
- O raio permitido pela API é de 1 a 20 km.
- Os resultados incluem locais de saúde e espaços de lazer/bem-estar publicados no OpenStreetMap via Overpass. A API faz cache das consultas.

## Sessões educativas

- Uma sessão pertence ao usuário autenticado e a um conteúdo educativo disponível.
- A sessão percorre as etapas cadastradas. Mensagens são avançadas pelo endpoint próprio; respostas são aceitas somente para a pergunta atual e para uma opção daquela etapa.
- Uma pergunta só pode receber uma resposta por sessão.
- Ao chegar à etapa final, a sessão é concluída e gera uma movimentação de 10 XP uma única vez.
