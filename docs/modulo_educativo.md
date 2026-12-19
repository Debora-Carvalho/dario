Módulo de Educação — DARIO Responde

1. Visão geral
   O módulo Educação será responsável por oferecer conteúdos educativos sobre saúde pública e prevenção de doenças dentro da plataforma DARIO.

A funcionalidade principal será o DARIO Responde, um assistente educativo interativo que utiliza uma interface semelhante a um chatbot para apresentar perguntas, alternativas e explicações sobre temas relacionados à saúde.

O objetivo é tornar o aprendizado mais acessível, dinâmico e envolvente, incentivando os usuários a adquirir conhecimentos que contribuam para a prevenção de doenças e a adoção de hábitos saudáveis. 2. Conceito do DARIO Responde
O DARIO Responde funcionará como uma conversa guiada, na qual o usuário interage selecionando opções predefinidas.

Diferentemente de um chatbot tradicional, a primeira versão não terá um campo de texto livre para o usuário digitar perguntas. Toda a interação será conduzida por perguntas, alternativas e mensagens educativas previamente cadastradas.

A experiência será baseada em fluxos ramificados, nos quais a alternativa selecionada poderá determinar qual será a próxima mensagem ou pergunta apresentada.
Exemplo de interação
DARIO: Você sabe como ocorre a transmissão da dengue?

- Pela picada do mosquito infectado.
- Pelo contato direto com uma pessoa infectada.
  Dependendo da alternativa selecionada, o sistema apresentará uma explicação correspondente e dará continuidade à interação.

Dessa maneira, o usuário poderá aprender tanto com as respostas corretas quanto com as incorretas. 3. Modalidades educativas
Inicialmente, o módulo contará com duas modalidades principais.
3.1. Mitos e verdades
Apresentará afirmações relacionadas à saúde para que o usuário identifique se são verdadeiras ou falsas.

Após a escolha, o sistema apresentará:

- Indicação de resposta correta ou incorreta.
- Explicação educativa sobre a afirmação.
- Informações complementares para reforçar o aprendizado.
- Possibilidade de continuar para a próxima pergunta.
  Exemplo: Tomar vacina pode ajudar a prevenir determinadas doenças?

O usuário selecionará verdadeiro ou falso e receberá uma explicação sobre o assunto.
3.2. Prevenção de doenças
Permitirá que o usuário explore conteúdos sobre doenças e formas de prevenção por meio de conversas guiadas.

O usuário poderá selecionar um tema e responder perguntas relacionadas a diferentes aspectos, como:

- O que é a doença?
- Como ocorre a transmissão?
- Quais são os principais fatores de risco?
- Quais são os sintomas mais comuns?
- Como prevenir?
- Quando procurar atendimento de saúde?
  Exemplos de temas iniciais:
- Dengue.
- Diabetes.
- Hipertensão.
- Infecções sexualmente transmissíveis (ISTs).
- Saúde bucal.
- Vacinação.
  A estrutura permitirá adicionar novos temas posteriormente, sem precisar modificar o funcionamento geral da funcionalidade.

4. Funcionamento dos fluxos de interação
   As interações serão organizadas em etapas, compostas por mensagens, perguntas e alternativas.

Cada alternativa poderá direcionar o usuário para uma etapa diferente, permitindo criar caminhos personalizados dentro de um mesmo conteúdo educativo.

O fluxo deverá contemplar:

1. Apresentação inicial do tema.
2. Exibição de uma pergunta ou informação.
3. Apresentação das alternativas disponíveis.
4. Registro da opção selecionada.
5. Exibição de uma explicação correspondente.
6. Direcionamento para a próxima etapa.
7. Encerramento da atividade e apresentação do resultado.
   Os fluxos deverão permitir tanto sequências lineares quanto ramificações, conforme a necessidade de cada conteúdo.
8. Gamificação e integração com XP
   O módulo poderá utilizar o sistema centralizado de experiência (XP) já existente no DARIO.

A proposta é recompensar o usuário pela conclusão das atividades educativas, incentivando a continuidade do aprendizado.

Regras propostas:

- O XP será concedido pela conclusão de uma atividade educativa.
- Responder incorretamente não impedirá o usuário de concluir a atividade.
- Tentativas individuais não concederão XP.
- Uma mesma atividade não poderá gerar XP repetidamente para o mesmo usuário quando isso permitir acumular pontos sem realizar uma nova atividade válida.
  A integração deverá utilizar o serviço centralizado MovimentacaoXpService, mantendo o histórico de pontuação em um único lugar.

A origem de XP referente à educação deverá ser adicionada ao enum OrigemXp quando a integração for implementada. 6. Gerenciamento dos conteúdos
Os conteúdos educativos serão previamente cadastrados e poderão ser administrados por usuários com permissão administrativa.

O gerenciamento deverá contemplar:

- Cadastro e edição de temas educativos.
- Cadastro de conteúdos e explicações.
- Criação de perguntas e alternativas.
- Definição das respostas corretas.
- Configuração dos direcionamentos entre etapas.
- Disponibilização ou desativação de atividades educativas.
  Essa abordagem permitirá atualizar informações e adicionar novos conteúdos sem precisar alterar o código-fonte da aplicação a cada inclusão.

7. Confiabilidade e segurança das informações
   Como o módulo trabalhará com informações relacionadas à saúde, os conteúdos deverão ser elaborados com responsabilidade e fundamentados em fontes confiáveis.

Serão adotadas as seguintes diretrizes:

- Utilizar informações de fontes oficiais, como Ministério da Saúde e Fiocruz.
- Manter os conteúdos sujeitos à revisão e administração.
- Evitar informações sem fundamentação científica.
- Não oferecer diagnósticos médicos.
- Não recomendar tratamentos individualizados.
- Orientar o usuário a procurar atendimento profissional quando apropriado.
  Na primeira versão, não será utilizada inteligência artificial generativa para produzir respostas livremente. As mensagens e explicações serão previamente cadastradas e revisadas.

8. Proposta inicial de organização do backend
   O módulo será desenvolvido separadamente dos módulos de missões, exercícios e eventos, mantendo suas próprias responsabilidades.

A estrutura inicial poderá considerar as seguintes entidades:
Entidade Responsabilidade
ConteudoEducativo Representar os temas e conteúdos de saúde.
FluxoEducativo Representar uma atividade ou conversa educativa.
EtapaEducativa Armazenar mensagens, perguntas e explicações de cada etapa.
OpcaoEtapa Armazenar as alternativas e seus direcionamentos.
SessaoEducativa Representar a participação de um usuário em uma atividade.
RespostaEducativa Registrar as escolhas realizadas pelo usuário.
Essa é uma proposta conceitual inicial. A quantidade definitiva de tabelas deverá ser definida durante a modelagem, priorizando uma estrutura simples, sem redundâncias e capaz de representar os fluxos ramificados. 9. Escopo inicial (MVP)
A primeira versão do módulo deverá contemplar:

- [ ] Estrutura de conteúdos educativos.
- [ ] Modalidade de mitos e verdades.
- [ ] Modalidade de prevenção de doenças.
- [ ] Fluxos de interação com alternativas predefinidas.
- [ ] Suporte a caminhos ramificados.
- [ ] Exibição de explicações após as respostas.
- [ ] Registro do progresso das atividades.
- [ ] Integração com o sistema de XP.
- [ ] Gerenciamento administrativo dos conteúdos.
      Funcionalidades mais avançadas, como recomendações personalizadas, inteligência artificial e análises detalhadas de aprendizagem, poderão ser consideradas em versões futuras.

10. Diretriz arquitetural
    O DARIO Responde não será um chatbot de respostas livres, mas um sistema de educação interativa baseado em conteúdos previamente cadastrados e fluxos guiados.

A prioridade será oferecer uma experiência semelhante a uma conversa, com perguntas e respostas dinâmicas, mantendo o controle sobre a qualidade das informações e a previsibilidade do comportamento do sistema.

O módulo deverá ser extensível para receber novos temas, perguntas e modalidades educativas sem exigir mudanças estruturais significativas.
