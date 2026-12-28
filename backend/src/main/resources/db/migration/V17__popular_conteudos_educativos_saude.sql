
INSERT INTO conteudo_educativo (
    titulo,
    descricao,
    categoria,
    tipo,
    fonte,
    url_fonte
)
VALUES
(
    'Como prevenir a dengue e reconhecer sinais de alerta?',
    'Aprenda a eliminar criadouros do mosquito, reconhecer sintomas e identificar quando procurar atendimento.',
    'Dengue',
    'PREVENCAO',
    'Ministério da Saúde',
    'https://www.gov.br/saude/pt-br/assuntos/saude-de-a-a-z/d/dengue'
),
(
    'Como se proteger da COVID-19?',
    'Conheça as principais formas de prevenção, a importância da vacinação e os cuidados diante dos sintomas.',
    'COVID-19',
    'PREVENCAO',
    'Ministério da Saúde',
    'https://www.gov.br/saude/pt-br/assuntos/saude-de-a-a-z/c/covid-19/covid-19'
),
(
    'Como buscar apoio psicológico pelo SUS?',
    'Conheça os caminhos para buscar acolhimento em saúde mental nas Unidades Básicas de Saúde e nos CAPS.',
    'Saúde mental',
    'PREVENCAO',
    'Ministério da Saúde',
    'https://www.gov.br/saude/pt-br/assuntos/saude-de-a-a-z/s/saude-mental/saude-mental/'
);

INSERT INTO etapa_educativa (
    conteudo_id,
    tipo,
    texto,
    ordem
)
SELECT
    c.id,
    e.tipo,
    e.texto,
    e.ordem
FROM (
    VALUES
    (
        'Como prevenir a dengue e reconhecer sinais de alerta?',
        'MENSAGEM',
        'A dengue é transmitida pela picada da fêmea infectada do mosquito Aedes aegypti. Uma das principais formas de prevenção é eliminar locais com água parada, onde o mosquito pode se reproduzir. Os sintomas mais comuns incluem febre alta, dor de cabeça, dores no corpo e dor atrás dos olhos. Dor abdominal intensa, vômitos persistentes e sangramentos são sinais de alerta que exigem atendimento médico imediato.',
        1
    ),
    (
        'Como prevenir a dengue e reconhecer sinais de alerta?',
        'PERGUNTA',
        'Qual atitude ajuda a prevenir a dengue?',
        2
    ),
    (
        'Como prevenir a dengue e reconhecer sinais de alerta?',
        'FINALIZACAO',
        'Muito bem! Eliminar recipientes que acumulam água, manter caixas-d’água bem tampadas e limpar calhas são atitudes importantes para combater o mosquito. Se apresentar sintomas, procure uma unidade de saúde. Em caso de dor abdominal intensa, vômitos persistentes, sangramentos ou outros sinais de alerta, procure atendimento imediatamente. Não faça automedicação.',
        3
    ),
    (
        'Como se proteger da COVID-19?',
        'MENSAGEM',
        'A COVID-19 é uma doença infecciosa causada pelo coronavírus SARS-CoV-2. A transmissão acontece principalmente pelo contato com partículas respiratórias de pessoas infectadas. A vacinação continua sendo uma das principais formas de proteção contra casos graves. Manter os ambientes ventilados, higienizar as mãos e utilizar máscara quando apresentar sintomas respiratórios também são medidas importantes.',
        1
    ),
    (
        'Como se proteger da COVID-19?',
        'PERGUNTA',
        'Qual conjunto de atitudes contribui para reduzir o risco de transmissão da COVID-19?',
        2
    ),
    (
        'Como se proteger da COVID-19?',
        'FINALIZACAO',
        'Correto! Manter a vacinação atualizada conforme as recomendações do Ministério da Saúde, higienizar as mãos e manter os ambientes ventilados são medidas importantes. Pessoas com sintomas respiratórios devem adotar cuidados para evitar transmitir a infecção a outras pessoas. Se apresentar sintomas, procure orientação em um serviço de saúde, especialmente se fizer parte de um grupo com maior risco de complicações.',
        3
    ),
    (
        'Como buscar apoio psicológico pelo SUS?',
        'MENSAGEM',
        'Cuidar da saúde mental também faz parte do cuidado com a saúde. Situações como sofrimento emocional persistente, ansiedade, tristeza intensa e dificuldades para lidar com o cotidiano podem ser motivos para buscar acolhimento. Pelo SUS, a Unidade Básica de Saúde (UBS) é uma das portas de entrada para esse cuidado. Dependendo da necessidade, a equipe pode acompanhar a pessoa ou encaminhá-la para outros serviços da Rede de Atenção Psicossocial, como os Centros de Atenção Psicossocial (CAPS).',
        1
    ),
    (
        'Como buscar apoio psicológico pelo SUS?',
        'PERGUNTA',
        'Por onde uma pessoa pode começar a buscar acolhimento em saúde mental pelo SUS?',
        2
    ),
    (
        'Como buscar apoio psicológico pelo SUS?',
        'FINALIZACAO',
        'Isso mesmo! A UBS é uma porta de entrada para o cuidado em saúde mental. A equipe pode acolher a pessoa, avaliar suas necessidades e organizar o acompanhamento ou encaminhamento para outros serviços. Os CAPS também realizam acolhimento e atendem pessoas em intenso sofrimento psíquico, inclusive por procura direta, sem necessidade de encaminhamento para o primeiro acolhimento. A disponibilidade dos serviços pode variar conforme o município. Em situações de urgência ou risco imediato, procure uma UPA ou pronto-socorro, ou acione o SAMU pelo número 192.',
        3
    )
) AS e(titulo, tipo, texto, ordem)
INNER JOIN conteudo_educativo c
    ON c.titulo = e.titulo;

UPDATE etapa_educativa atual
SET proxima_etapa_id = proxima.id
FROM etapa_educativa proxima
INNER JOIN conteudo_educativo c
    ON c.id = proxima.conteudo_id
WHERE atual.conteudo_id = c.id
  AND atual.ordem = 1
  AND proxima.ordem = 2
  AND c.titulo IN (
      'Como prevenir a dengue e reconhecer sinais de alerta?',
      'Como se proteger da COVID-19?',
      'Como buscar apoio psicológico pelo SUS?'
  );

INSERT INTO opcao_etapa (
    etapa_id,
    texto,
    correta,
    explicacao,
    proxima_etapa_id
)
SELECT
    pergunta.id,
    opcao.texto,
    opcao.correta,
    opcao.explicacao,
    finalizacao.id
FROM (
    VALUES
    (
        'Como prevenir a dengue e reconhecer sinais de alerta?',
        'Eliminar recipientes que acumulam água parada.',
        TRUE,
        'Correto! O mosquito Aedes aegypti utiliza recipientes com água parada para se reproduzir. Eliminar esses locais ajuda a interromper seu ciclo de vida.'
    ),
    (
        'Como prevenir a dengue e reconhecer sinais de alerta?',
        'Deixar caixas-d’água abertas para facilitar a limpeza.',
        FALSE,
        'Na verdade, caixas-d’água devem permanecer bem tampadas. Recipientes descobertos podem acumular água e se tornar criadouros do mosquito.'
    ),
    (
        'Como prevenir a dengue e reconhecer sinais de alerta?',
        'Eliminar somente os focos de água dentro de casa.',
        FALSE,
        'A prevenção precisa acontecer dentro e fora de casa. Quintais, calhas, terrenos e áreas externas também podem acumular água.'
    ),
    (
        'Como se proteger da COVID-19?',
        'Manter a vacinação atualizada, higienizar as mãos e manter os ambientes ventilados.',
        TRUE,
        'Muito bem! Essas medidas ajudam a reduzir o risco de infecção e de transmissão. A vacinação é especialmente importante para prevenir casos graves.'
    ),
    (
        'Como se proteger da COVID-19?',
        'Tomar antibióticos por conta própria para evitar a doença.',
        FALSE,
        'Antibióticos não previnem nem tratam a COVID-19 causada pelo coronavírus. Seu uso deve acontecer somente quando houver indicação profissional.'
    ),
    (
        'Como se proteger da COVID-19?',
        'Evitar todas as vacinas porque a doença costuma ser leve.',
        FALSE,
        'A COVID-19 pode evoluir para quadros graves, principalmente em pessoas com maior risco. A vacinação continua sendo uma medida importante de proteção.'
    ),
    (
        'Como buscar apoio psicológico pelo SUS?',
        'Procurar uma UBS para receber acolhimento e orientação sobre o cuidado em saúde mental.',
        TRUE,
        'Correto! A UBS é uma das portas de entrada do SUS para o cuidado em saúde mental. A equipe pode acolher, acompanhar e, quando necessário, encaminhar para outros serviços.'
    ),
    (
        'Como buscar apoio psicológico pelo SUS?',
        'Procurar somente hospitais particulares.',
        FALSE,
        'O SUS oferece atendimento em saúde mental gratuitamente por meio da Rede de Atenção Psicossocial, que inclui UBS, CAPS e outros serviços.'
    ),
    (
        'Como buscar apoio psicológico pelo SUS?',
        'Não devemos procurar ajuda pelo SUS, apenas no caso de doenças físicas.',
        FALSE,
        'Buscar acolhimento é importante quando o sofrimento emocional persiste ou interfere na rotina. A UBS pode orientar sobre as possibilidades de cuidado disponíveis.'
    )
) AS opcao(titulo, texto, correta, explicacao)
INNER JOIN conteudo_educativo c
    ON c.titulo = opcao.titulo
INNER JOIN etapa_educativa pergunta
    ON pergunta.conteudo_id = c.id
   AND pergunta.ordem = 2
INNER JOIN etapa_educativa finalizacao
    ON finalizacao.conteudo_id = c.id
   AND finalizacao.ordem = 3;
