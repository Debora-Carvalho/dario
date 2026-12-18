# Regras de Negócio - Projeto DARIO

## Regra RN01 — Identificação dos registros

- A tabela usuario utilizará UUID como chave primária.
- Todas as demais tabelas utilizarão INT como chave primária, com geração automática.
- Chaves estrangeiras deverão utilizar o mesmo tipo da chave primária referenciada.
- Portanto, tabelas que possuírem relacionamento com usuario utilizarão UUID no campo usuario_id.
- Relacionamentos com outras entidades utilizarão INT.

## RN02 — Cadastro de usuários

Todo usuário deverá possuir um cadastro individual no sistema. A tabela `usuario` deverá possuir um campo booleano `is_admin`, responsável por diferenciar usuários comuns de administradores.

- `FALSE`: usuário comum.
- `TRUE`: administrador.

Por padrão, novos usuários serão cadastrados como usuários comuns.

## RN03 — Registro de datas

As tabelas deverão utilizar o tipo `DATE` para registrar datas de atividades e acontecimentos quando não houver necessidade de armazenar o horário exato.

O campo `created_em` deverá ser utilizado para registrar a data de criação do cadastro do usuário. Campos de data e horário deverão ser utilizados somente quando houver uma necessidade funcional específica.

## RN04 — Registro de dias ativos

Um dia será considerado ativo quando o usuário realizar pelo menos uma das seguintes ações:

- Concluir uma missão.
- Registrar uma atividade física.
- Registrar consumo de água.
- Concluir uma sessão de meditação.
- Registrar uma atividade de autocuidado.
- Registrar progresso em um desafio.

O simples acesso ao sistema, navegação entre páginas ou visualização de conteúdos não será considerado uma atividade válida.

## RN05 — Unicidade dos dias ativos

Cada usuário poderá possuir somente um registro de atividade por dia na tabela `usuario_dia_atividade`.

Caso o usuário realize várias atividades válidas na mesma data, o sistema deverá manter apenas um registro correspondente àquele dia.

A tabela deverá possuir uma restrição de unicidade composta pelos campos `usuario_id` e `data_atividade`.

## RN06 — Cálculo da sequência de dias

A sequência de dias ativos deverá ser calculada considerando as datas registradas em `usuario_dia_atividade`.

- **Sequência atual:** quantidade de dias consecutivos em que o usuário realizou pelo menos uma atividade válida, considerando o dia atual ou o dia anterior como a última atividade.
- **Maior sequência:** maior quantidade de dias consecutivos já alcançada pelo usuário.
- **Total de dias ativos:** quantidade total de datas distintas registradas para o usuário.

Caso o usuário passe um dia inteiro sem realizar nenhuma atividade válida, a sequência atual será interrompida. Uma nova sequência começará quando ele voltar a realizar uma atividade.

A sequência deverá considerar o fuso horário definido para o funcionamento do sistema, evitando divergências na identificação da data da atividade.

## RN07 — Registro automático de dias ativos

Sempre que uma das ações previstas na RN04 for concluída, o sistema deverá verificar se já existe um registro correspondente ao usuário e à data atual.

- Caso não exista, deverá criar o registro.
- Caso já exista, deverá manter o registro existente.

A operação deverá evitar registros duplicados, inclusive quando duas atividades forem registradas simultaneamente.

## RN08 — Pontuação por experiência (XP)

O sistema deverá conceder pontos de experiência conforme as regras de pontuação definidas para cada funcionalidade.

A pontuação deverá ser registrada em movimentações de XP, permitindo consultar o histórico de pontos recebidos pelo usuário.

O total de XP deverá ser calculado a partir dessas movimentações, evitando a manutenção de valores duplicados.

## RN09 — Níveis dos usuários

Os níveis deverão ser definidos de acordo com a quantidade total de XP acumulada pelo usuário.

O sistema deverá consultar os requisitos de XP cadastrados para cada nível e identificar o nível correspondente ao usuário.

O nível atual não precisará ser armazenado diretamente na tabela `usuario`, pois poderá ser calculado a partir do XP acumulado.

## RN10 — Registro de missões

As missões deverão possuir informações como título, descrição, categoria, pontuação de XP e status de disponibilidade.

O usuário poderá receber missões diárias e atualizar seu progresso conforme as opções disponibilizadas pelo sistema.

Somente missões efetivamente concluídas deverão conceder a pontuação de XP correspondente.

## RN11 — Registro de atividades físicas

O usuário poderá registrar atividades físicas realizadas, informando os dados solicitados pelo sistema, como tipo de exercício, duração e data de realização.

Esses registros poderão ser utilizados para compor o histórico individual e as estatísticas de bem-estar.

## RN12 — Registro de hidratação

O usuário poderá registrar a quantidade de água consumida.

Os registros deverão permitir a contabilização do consumo diário e a consulta ao histórico de hidratação.

O sistema não deverá impor uma meta universal de consumo de água, pois as necessidades individuais podem variar.

## RN13 — Registro de autocuidado

O usuário poderá registrar atividades de autocuidado realizadas, associando-as à respectiva data e categoria.

Esses registros poderão ser utilizados para acompanhar sua participação nas atividades de bem-estar.

## RN14 — Registro de meditação

O sistema deverá disponibilizar sessões de meditação com informações como título, descrição e duração.

Uma sessão somente deverá ser considerada concluída quando o usuário finalizar a atividade conforme as regras estabelecidas pelo sistema.

O registro de conclusão poderá ser utilizado no histórico de meditação e na contabilização dos dias ativos.

## RN15 — Cadastro de exercícios pelos usuários

O usuário poderá cadastrar exercícios no sistema, informando suas características e definindo sua visibilidade.

Os exercícios poderão ser classificados como:

- **Públicos:** disponíveis para visualização e utilização por outros usuários.
- **Privados:** disponíveis somente para o usuário responsável pelo cadastro.

O usuário poderá editar ou excluir seus próprios exercícios, respeitando as regras de utilização e integridade dos registros relacionados.

## RN16 — Cadastro de eventos

O usuário poderá cadastrar eventos no sistema, informando título, descrição, categoria, data e demais informações necessárias.

Os eventos poderão ser classificados como públicos ou privados.

- **Públicos:** poderão ser visualizados por outros usuários.
- **Privados:** poderão ser visualizados somente pelo usuário responsável pelo cadastro.

As categorias deverão ser previamente definidas pelo sistema, contemplando possibilidades como consultas médicas, exames, vacinação e outros compromissos relacionados à saúde.

## RN17 — Calendário de eventos

O sistema deverá disponibilizar uma visualização em calendário para os eventos cadastrados.

O usuário deverá conseguir consultar seus próprios eventos e os eventos públicos disponibilizados por outros usuários, respeitando as regras de visibilidade.

## RN18 — Campanhas de saúde

O sistema deverá disponibilizar informações sobre campanhas de saúde, incluindo título, descrição, período de realização e informações complementares.

As campanhas poderão ser associadas a eventos específicos e deverão ser administradas por usuários com permissão administrativa.

## RN19 — Cadastro de desafios

O usuário poderá criar desafios relacionados às funcionalidades do DARIO, definindo informações como título, descrição, período de realização e critérios de participação.

Os desafios poderão possuir visibilidade pública ou privada, respeitando as regras de acesso estabelecidas pelo sistema.

## RN20 — Participação em desafios

Os usuários poderão participar dos desafios aos quais tiverem acesso.

O progresso deverá ser registrado individualmente, permitindo acompanhar a evolução de cada participante.

Somente o registro de um progresso válido em um desafio será considerado para a contabilização de um dia ativo.

## RN21 — Quiz educativo

O sistema deverá disponibilizar perguntas educativas no formato de verdadeiro ou falso, relacionadas à saúde pública e aos hábitos saudáveis.

Cada pergunta deverá possuir uma resposta correta e uma explicação complementar.

O usuário deverá receber um retorno após responder, permitindo compreender o motivo de a afirmação estar correta ou incorreta.

## RN22 — Diretório de instituições de saúde

O sistema deverá disponibilizar um diretório com informações sobre instituições e órgãos relacionados à saúde.

Cada instituição poderá possuir nome, descrição, endereço, telefone e endereço eletrônico oficial.

As informações deverão ser cadastradas e atualizadas por usuários com permissão administrativa.

## RN23 — Mapa de locais públicos e serviços de saúde

O sistema deverá disponibilizar um mapa interativo com locais públicos e serviços de saúde.

As informações deverão contemplar, quando disponíveis, endereço, localização geográfica, categoria, serviços oferecidos e informações de contato.

## RN24 — Receitas saudáveis

O sistema poderá disponibilizar um catálogo de receitas saudáveis, contendo título, descrição, categoria, tempo de preparo, ingredientes e modo de preparo.

As receitas deverão ser organizadas por categorias para facilitar a consulta dos usuários.

## RN25 — Edição de perfil

O usuário poderá consultar e atualizar suas informações de perfil, respeitando as regras de validação estabelecidas pelo sistema.

## RN26 — Seleção de avatar

O usuário poderá selecionar uma imagem de perfil entre os avatares previamente disponibilizados pelo sistema.

A seleção deverá ser associada ao cadastro do usuário.

## RN27 — Preferência de tema

O sistema deverá permitir que o usuário selecione entre os temas claro e escuro.

A preferência deverá ser armazenada no cadastro do usuário e aplicada automaticamente nos próximos acessos.

## RN28 — Painel individual de bem-estar

O sistema deverá disponibilizar um painel com informações individuais relacionadas às atividades realizadas pelo usuário.

Poderão ser apresentados indicadores como:

- XP acumulado.
- Missões concluídas.
- Atividades físicas registradas.
- Consumo de água.
- Sessões de meditação concluídas.
- Atividades de autocuidado.
- Sequência atual de dias ativos.
- Maior sequência de dias ativos.

## RN29 — Painel comunitário

O sistema poderá disponibilizar indicadores gerais sobre a participação dos usuários no DARIO.

Os dados deverão ser apresentados de maneira agregada e anonimizada, sem expor informações individuais ou permitir a identificação dos participantes.

## RN30 — Controle de acesso administrativo

As funcionalidades administrativas deverão ser disponibilizadas somente para usuários cujo campo `is_admin` esteja definido como `TRUE`.

Usuários comuns não poderão acessar operações administrativas, mesmo que tentem realizar requisições diretamente à API.

## RN31 — Integridade dos registros

O sistema deverá preservar a integridade dos dados por meio de chaves primárias, chaves estrangeiras, restrições de unicidade e validações.

Registros relacionados a outros dados não deverão ser excluídos de maneira que comprometa o histórico ou gere inconsistências.

## RN32 — Privacidade dos usuários

Informações privadas deverão ser acessíveis somente ao usuário responsável e aos administradores autorizados, conforme as permissões estabelecidas.

Dados utilizados em estatísticas comunitárias deverão ser tratados de forma a impedir a exposição de informações pessoais.
