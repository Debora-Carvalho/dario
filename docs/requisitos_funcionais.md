# Requisitos Funcionais - Projeto DARIO

## 1. Cadastro, autenticação e perfil do usuário

| ID    | Requisito funcional     | Descrição                                                                                              |
| ----- | ----------------------- | ------------------------------------------------------------------------------------------------------ |
| RF001 | Cadastro de usuário     | O sistema deverá permitir que novos usuários criem uma conta informando nome, e-mail e senha.          |
| RF002 | Login                   | O sistema deverá permitir que usuários cadastrados acessem a plataforma por meio de suas credenciais.  |
| RF003 | Logout                  | O sistema deverá permitir que o usuário encerre sua sessão com segurança.                              |
| RF004 | Gerenciamento de perfil | O sistema deverá permitir que o usuário visualize e atualize suas informações pessoais e preferências. |

## 2. Página inicial e mascote DARIO

| ID    | Requisito funcional        | Descrição                                                                                                                                    |
| ----- | -------------------------- | -------------------------------------------------------------------------------------------------------------------------------------------- |
| RF005 | Exibição da página inicial | O sistema deverá apresentar uma página inicial com informações resumidas sobre atividades, missões e progresso do usuário.                   |
| RF006 | Saudação personalizada     | O sistema deverá apresentar uma saudação de acordo com o horário de acesso, como bom dia, boa tarde ou boa noite.                            |
| RF007 | Registro de sentimentos    | O sistema deverá permitir que o usuário selecione como está se sentindo por meio de uma interface com opções de sentimentos.                 |
| RF008 | Estado visual do mascote   | O sistema deverá alterar a aparência do mascote de acordo com o progresso das missões diárias do usuário.                                    |
| RF009 | Mensagens do mascote       | O sistema deverá apresentar mensagens de incentivo e orientações relacionadas ao progresso do usuário.                                       |
| RF010 | Resumo de resultados       | O sistema deverá apresentar na página inicial indicadores resumidos, como XP acumulado, missões concluídas e sequência de dias de atividade. |

## 3. Missões e gamificação

| ID    | Requisito funcional                 | Descrição                                                                                                                                       |
| ----- | ----------------------------------- | ----------------------------------------------------------------------------------------------------------------------------------------------- |
| RF011 | Exibição das categorias de missões  | O sistema deverá apresentar as categorias de missões disponíveis, incluindo missões diárias, exercícios em casa e meditação guiada.             |
| RF012 | Disponibilização de missões diárias | O sistema deverá disponibilizar atividades relacionadas a exercícios físicos, autocuidado, alimentação e hidratação.                            |
| RF013 | Seleção e renovação de missões      | O sistema deverá disponibilizar missões diárias ao usuário, mantendo as atividades selecionadas durante o dia e renovando-as no dia seguinte.   |
| RF014 | Atualização do status das missões   | O sistema deverá permitir que o usuário indique se uma missão foi concluída, realizada parcialmente ou ignorada.                                |
| RF015 | Concessão de XP                     | O sistema deverá conceder pontos de experiência ao usuário conforme a conclusão das missões.                                                    |
| RF016 | Acompanhamento do progresso         | O sistema deverá apresentar o progresso das missões e a quantidade de XP acumulada pelo usuário.                                                |
| RF017 | Níveis, medalhas e conquistas       | O sistema deverá disponibilizar um sistema de gamificação com níveis, medalhas e conquistas, conforme o desempenho e a participação do usuário. |

## 4. Meditação guiada

| ID    | Requisito funcional                      | Descrição                                                                                                                                |
| ----- | ---------------------------------------- | ---------------------------------------------------------------------------------------------------------------------------------------- |
| RF018 | Disponibilização de sessões de meditação | O sistema deverá oferecer sessões guiadas com diferentes durações e objetivos, permitindo que o usuário escolha a atividade desejada.    |
| RF019 | Orientação visual da respiração          | O sistema deverá apresentar uma animação de respiração que oriente visualmente os momentos de inspirar, segurar suavemente e expirar.    |
| RF020 | Temporizador de meditação                | O sistema deverá apresentar um temporizador que indique o tempo restante da sessão selecionada.                                          |
| RF021 | Controle da sessão                       | O sistema deverá permitir iniciar, pausar, retomar e encerrar uma sessão de meditação.                                                   |
| RF022 | Seleção de música ambiente               | O sistema deverá permitir que o usuário escolha uma faixa de áudio para acompanhar a meditação ou opte por realizar a sessão sem música. |
| RF023 | Controle de volume                       | O sistema deverá permitir que o usuário ajuste o volume da música ambiente durante a sessão.                                             |

## 5. Mapa de espaços públicos e serviços de saúde

| ID    | Requisito funcional                       | Descrição                                                                                                                                                          |
| ----- | ----------------------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------ |
| RF024 | Mapa de espaços públicos                  | O sistema deverá apresentar um mapa interativo com espaços públicos, como parques e praças, que possam ser utilizados para atividades físicas e momentos de lazer. |
| RF025 | Pesquisa no mapa                          | O sistema deverá disponibilizar uma barra de pesquisa para facilitar a localização de espaços e serviços apresentados no mapa.                                     |
| RF026 | Localização de serviços públicos de saúde | O sistema deverá apresentar unidades e serviços públicos de saúde, como UBS, UPA, CAPS e unidades de vacinação.                                                    |
| RF027 | Exibição de informações dos locais        | O sistema deverá apresentar informações dos locais disponíveis, incluindo endereço, contato e serviços oferecidos, quando essas informações estiverem disponíveis. |
| RF028 | Busca por serviços próximos               | O sistema deverá permitir que o usuário encontre espaços públicos e serviços de saúde próximos à sua localização.                                                  |

## 6. Diário de hábitos e bem-estar

| ID    | Requisito funcional                 | Descrição                                                                                                                                                                                     |
| ----- | ----------------------------------- | --------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| RF029 | Diário de hábitos                   | O sistema deverá disponibilizar um espaço para que o usuário registre e acompanhe suas atividades relacionadas ao bem-estar.                                                                  |
| RF030 | Registro de atividades físicas      | O sistema deverá permitir que o usuário registre atividades físicas realizadas, incluindo informações como tipo de atividade e duração.                                                       |
| RF031 | Registro de hidratação              | O sistema deverá permitir que o usuário registre a quantidade de água consumida ao longo do dia.                                                                                              |
| RF032 | Registro de meditação e autocuidado | O sistema deverá permitir que o usuário registre sessões de meditação e atividades de autocuidado realizadas.                                                                                 |
| RF033 | Painel individual de indicadores    | O sistema deverá apresentar gráficos e indicadores individuais sobre os hábitos e atividades registrados pelo usuário, permitindo acompanhar sua evolução ao longo do tempo.                  |
| RF034 | Painel comunitário de resultados    | O sistema deverá apresentar indicadores agregados e anonimizados sobre a participação da comunidade DARIO, como atividades registradas, missões concluídas e sessões de meditação realizadas. |

## 7. Eventos e campanhas de saúde

| ID    | Requisito funcional                 | Descrição                                                                                                                                                 |
| ----- | ----------------------------------- | --------------------------------------------------------------------------------------------------------------------------------------------------------- |
| RF035 | Calendário de campanhas e eventos   | O sistema deverá apresentar um calendário com campanhas de conscientização, prevenção e promoção da saúde realizadas ao longo do ano.                     |
| RF036 | Detalhamento de campanhas e eventos | O sistema deverá permitir que o usuário consulte informações sobre cada campanha, incluindo sua finalidade, descrição e orientações relacionadas ao tema. |
| RF037 | Filtros de campanhas e eventos      | O sistema deverá permitir a filtragem dos eventos por mês e categoria, facilitando a localização de campanhas específicas.                                |

## 8. Diretório de instituições e órgãos de saúde

| ID    | Requisito funcional                | Descrição                                                                                                                                       |
| ----- | ---------------------------------- | ----------------------------------------------------------------------------------------------------------------------------------------------- |
| RF038 | Diretório de instituições de saúde | O sistema deverá disponibilizar uma página com instituições, órgãos e entidades relacionados à saúde pública.                                   |
| RF039 | Informações institucionais         | O sistema deverá apresentar uma breve descrição das instituições, incluindo suas atribuições, objetivos e áreas de atuação.                     |
| RF040 | Informações de contato e acesso    | O sistema deverá disponibilizar informações de contato, endereço e endereço eletrônico dos sites oficiais das instituições, quando disponíveis. |

## 9. Quiz educativo com o mascote

| ID    | Requisito funcional                  | Descrição                                                                                                                                                                        |
| ----- | ------------------------------------ | -------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| RF041 | Acesso ao quiz educativo             | O sistema deverá disponibilizar na página inicial um acesso ao quiz educativo por meio do ícone do mascote DARIO.                                                                |
| RF042 | Interface interativa do quiz         | O sistema deverá apresentar o quiz em uma interface de conversa, semelhante visualmente a um aplicativo de mensagens, na qual o mascote interage com o usuário.                  |
| RF043 | Apresentação de perguntas educativas | O sistema deverá apresentar uma pergunta por vez, no formato de verdadeiro ou falso, abordando temas relacionados à saúde, prevenção e bem-estar.                                |
| RF044 | Feedback e explicações das respostas | O sistema deverá informar se a resposta selecionada está correta e apresentar uma explicação educativa sobre o assunto abordado, além de indicar o progresso do usuário no quiz. |

## 10. Sobre o projeto

| ID    | Requisito funcional        | Descrição                                                                                                                                                                     |
| ----- | -------------------------- | ----------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| RF045 | Página institucional Sobre | O sistema deverá disponibilizar uma página com informações sobre o DARIO, incluindo sua proposta, objetivos, problema de saúde pública abordado e funcionalidades oferecidas. |

## 11. Gerenciamento de perfil e personalização

| ID    | Requisito funcional         | Descrição                                                                                                                                  |
| ----- | --------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------ |
| RF046 | Edição de perfil            | O sistema deverá permitir que o usuário edite suas informações pessoais.                                                                   |
| RF047 | Seleção de avatar           | O sistema deverá disponibilizar uma galeria de avatares predefinidos para que o usuário escolha sua imagem de perfil por meio de um modal. |
| RF048 | Personalização de aparência | O sistema deverá permitir que o usuário alterne entre os modos claro e escuro da plataforma, salvando sua preferência.                     |

## 12. Cadastro e compartilhamento de exercícios

| ID    | Requisito funcional                      | Descrição                                                                                                                                |
| ----- | ---------------------------------------- | ---------------------------------------------------------------------------------------------------------------------------------------- |
| RF049 | Cadastro de exercícios personalizados    | O sistema deverá permitir que o usuário cadastre exercícios e atividades físicas, informando nome, categoria, descrição, duração e data. |
| RF050 | Definição de visibilidade dos exercícios | O sistema deverá permitir que o usuário defina se um exercício cadastrado será público ou privado.                                       |
| RF051 | Gerenciamento de exercícios              | O sistema deverá permitir que o usuário visualize, edite e exclua seus exercícios cadastrados.                                           |
| RF052 | Consulta de exercícios públicos          | O sistema deverá permitir que os usuários visualizem exercícios compartilhados publicamente pela comunidade DARIO.                       |

## 13. Calendário e gerenciamento de eventos

| ID    | Requisito funcional                    | Descrição                                                                                                                                                                            |
| ----- | -------------------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------ |
| RF053 | Calendário de compromissos             | O sistema deverá disponibilizar um calendário para organização e visualização de compromissos e eventos do usuário.                                                                  |
| RF054 | Cadastro de eventos                    | O sistema deverá permitir que o usuário cadastre eventos informando título, categoria, descrição, data, horário e local.                                                             |
| RF055 | Categorias predefinidas de eventos     | O sistema deverá disponibilizar categorias predefinidas para classificação dos eventos, como consultas médicas, exames, vacinação, saúde preventiva, atividades físicas e bem-estar. |
| RF056 | Definição de visibilidade dos eventos  | O sistema deverá permitir que o usuário defina se um evento cadastrado será público ou privado.                                                                                      |
| RF057 | Gerenciamento de eventos               | O sistema deverá permitir que o usuário visualize, edite e exclua seus eventos cadastrados.                                                                                          |
| RF058 | Consulta de eventos públicos           | O sistema deverá permitir que os usuários visualizem eventos compartilhados publicamente pela comunidade DARIO.                                                                      |
| RF059 | Visualização e filtragem do calendário | O sistema deverá permitir a visualização dos eventos por períodos diário, semanal e mensal, além de oferecer filtros por categoria.                                                  |

## 14. Desafios comunitários

| ID    | Requisito funcional                    | Descrição                                                                                                                                           |
| ----- | -------------------------------------- | --------------------------------------------------------------------------------------------------------------------------------------------------- |
| RF060 | Cadastro de desafios                   | O sistema deverá permitir que o usuário crie desafios relacionados à saúde e ao bem-estar, informando título, categoria, descrição, período e meta. |
| RF061 | Definição de visibilidade dos desafios | O sistema deverá permitir que o usuário defina se um desafio será público ou privado.                                                               |
| RF062 | Participação em desafios públicos      | O sistema deverá permitir que os usuários visualizem e participem de desafios disponibilizados publicamente pela comunidade.                        |
| RF063 | Acompanhamento de desafios             | O sistema deverá apresentar o progresso individual e coletivo dos participantes de um desafio.                                                      |
| RF064 | Gerenciamento de desafios              | O sistema deverá permitir que o criador visualize, edite e encerre seus desafios, respeitando as regras de participação.                            |

## 15. Receitas saudáveis

| ID    | Requisito funcional                  | Descrição                                                                                                                              |
| ----- | ------------------------------------ | -------------------------------------------------------------------------------------------------------------------------------------- |
| RF065 | Catálogo de receitas saudáveis       | O sistema deverá disponibilizar um catálogo de receitas relacionadas à alimentação saudável.                                           |
| RF066 | Categorias de receitas               | O sistema deverá organizar as receitas em categorias, como café da manhã, almoço, jantar, lanches, bebidas e sobremesas.               |
| RF067 | Exibição de informações das receitas | O sistema deverá apresentar o nome, ícone representativo, categoria, tempo de preparo, ingredientes e modo de preparo de cada receita. |
| RF068 | Pesquisa e filtragem de receitas     | O sistema deverá permitir que os usuários pesquisem receitas e filtrem os resultados por categoria.                                    |

---

## Resumo do escopo

- **Total de requisitos funcionais:** 68
- **Total de módulos funcionais:** 15

### Módulos contemplados

1. Cadastro, autenticação e perfil do usuário.
2. Página inicial e mascote.
3. Missões e gamificação.
4. Meditação guiada.
5. Mapa de espaços públicos e serviços de saúde.
6. Diário de hábitos e bem-estar.
7. Eventos e campanhas de saúde.
8. Diretório de instituições e órgãos de saúde.
9. Quiz educativo.
10. Sobre o projeto.
11. Gerenciamento de perfil e personalização.
12. Cadastro e compartilhamento de exercícios.
13. Calendário e gerenciamento de eventos.
14. Desafios comunitários.
15. Receitas saudáveis.

## Observações

- **Implementado no frontend:** já existem telas e componentes para a página inicial, saudação, seleção de sentimentos, mascote, resumo de resultados, missões, mapa de espaços públicos e sessões de meditação.
- **Implementação parcial:** autenticação, persistência, gamificação e recursos de áudio ainda precisam ser considerados conforme o que já funciona apenas na interface e o que depende de integração.
- **Planejado:** diário de hábitos, dashboards individuais e comunitários, serviços públicos no mapa, campanhas, diretório institucional, quiz educativo, gerenciamento de perfil, exercícios personalizados, calendário, desafios e receitas saudáveis.
- **Integração com backend:** os requisitos deverão ser conectados à API e ao banco de dados para que os registros dos usuários sejam persistidos e os indicadores sejam calculados com dados reais.

## Considerações sobre privacidade e funcionamento

- Os eventos relacionados à saúde, como consultas médicas e exames, deverão ser privados por padrão.
- O sistema deverá deixar explícita a visibilidade escolhida antes de permitir o compartilhamento de exercícios, eventos e desafios.
- Os dados apresentados no painel comunitário deverão ser agregados e anonimizados, sem exposição de informações individuais ou sensíveis dos participantes.
- O sistema deverá diferenciar exercícios cadastrados como atividades disponíveis ou planejadas daqueles efetivamente realizados e registrados no diário de hábitos.
- A participação em desafios públicos deverá respeitar as regras definidas pelo criador.
- As receitas deverão ser cadastradas inicialmente pela administração do DARIO, com possibilidade de expansão futura para contribuições da comunidade.
