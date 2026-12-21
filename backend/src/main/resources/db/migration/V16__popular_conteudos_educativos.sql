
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
    'Vacina da gripe causa gripe?',
    'Descubra o que é mito e o que é verdade sobre a vacina contra a gripe.',
    'Vacinação',
    'MITOS_E_VERDADES',
    'Biblioteca Virtual em Saúde - Ministério da Saúde',
    'https://bvsms.saude.gov.br/oito-mitos-e-verdades-sobre-a-vacinacao-e-sua-importancia-para-a-saude-de-todos/'
),
(
    'Antibióticos curam gripe e resfriado?',
    'Entenda a diferença entre infecções virais e bacterianas e descubra quando os antibióticos são indicados.',
    'Medicamentos',
    'MITOS_E_VERDADES',
    'Ministério da Saúde',
    'https://www.gov.br/saude/pt-br/assuntos/saude-de-a-a-z/r/ram/resistencia-aos-antimicrobianos'
),
(
    'As vacinas enfraquecem o sistema imunológico?',
    'Conheça como as vacinas preparam o organismo para combater doenças.',
    'Vacinação',
    'MITOS_E_VERDADES',
    'Agência Nacional de Vigilância Sanitária',
    'https://www.gov.br/anvisa/pt-br/centraisdeconteudo/publicacoes/monitoramento/farmacovigilancia/comunicados-ggmon/comunicado-ggmon-003-2023/'
),
(
    'Como manter o corpo hidratado?',
    'Aprenda sobre a importância da água e os hábitos que ajudam a manter a hidratação.',
    'Hidratação',
    'PREVENCAO',
    'Ministério da Saúde',
    'https://www.gov.br/saude/pt-br/assuntos/noticias/2022/agosto/combinacao-de-calor-com-baixa-umidade-do-ar-exige-hidratacao-e-alimentacao-saudavel/'
),
(
    'Cuidados com a higiene dos alimentos',
    'Descubra cuidados importantes para preparar e consumir alimentos com segurança.',
    'Alimentação',
    'PREVENCAO',
    'Ministério da Saúde',
    'https://www.gov.br/saude/pt-br/assuntos/saude-de-a-a-z/s/saude-da-mulher/publicacoes/caderneta-brasileira-da-gestante.pdf'
),
(
    'O que faz parte de uma alimentação saudável?',
    'Aprenda a reconhecer escolhas alimentares que contribuem para a saúde.',
    'Alimentação',
    'PREVENCAO',
    'Ministério da Saúde',
    'https://www.gov.br/saude/pt-br/assuntos/saude-de-a-a-z/s/saude-da-pessoa-idosa/alimentacao-saudavel'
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
        'Vacina da gripe causa gripe?',
        'MENSAGEM',
        'Vamos começar com uma dúvida muito comum! Algumas pessoas acreditam que tomar a vacina contra a gripe faz a pessoa desenvolver a doença. Será que isso é verdade?',
        1
    ),
    (
        'Vacina da gripe causa gripe?',
        'PERGUNTA',
        'A vacina contra a gripe pode causar a própria gripe?',
        2
    ),
    (
        'Vacina da gripe causa gripe?',
        'FINALIZACAO',
        'Muito bem! Agora você já sabe que a vacina contra a gripe não provoca a doença. Ela ajuda o organismo a se preparar para combater o vírus.',
        3
    ),
    (
        'Antibióticos curam gripe e resfriado?',
        'MENSAGEM',
        'Quando ficamos gripados ou resfriados, é comum ouvir sugestões sobre tomar antibióticos. Mas será que esses medicamentos funcionam contra qualquer tipo de infecção?',
        1
    ),
    (
        'Antibióticos curam gripe e resfriado?',
        'PERGUNTA',
        'Os antibióticos são indicados para tratar gripes e resfriados causados por vírus?',
        2
    ),
    (
        'Antibióticos curam gripe e resfriado?',
        'FINALIZACAO',
        'Aprendizado importante! Antibióticos atuam contra bactérias, não contra vírus. O uso inadequado pode contribuir para a resistência aos antimicrobianos.',
        3
    ),
    (
        'As vacinas enfraquecem o sistema imunológico?',
        'MENSAGEM',
        'As vacinas são fundamentais para a prevenção de diversas doenças. Mesmo assim, algumas informações dizem que elas enfraquecem as defesas do organismo. Vamos descobrir?',
        1
    ),
    (
        'As vacinas enfraquecem o sistema imunológico?',
        'PERGUNTA',
        'Qual é o papel das vacinas no sistema imunológico?',
        2
    ),
    (
        'As vacinas enfraquecem o sistema imunológico?',
        'FINALIZACAO',
        'Isso mesmo! As vacinas estimulam o sistema imunológico e ajudam o organismo a reconhecer e combater agentes causadores de doenças.',
        3
    ),
    (
        'Como manter o corpo hidratado?',
        'MENSAGEM',
        'A água participa de diversas funções do nosso organismo. Manter uma boa hidratação é importante para o funcionamento do corpo, especialmente em dias quentes.',
        1
    ),
    (
        'Como manter o corpo hidratado?',
        'PERGUNTA',
        'Qual hábito é uma boa maneira de manter a hidratação ao longo do dia?',
        2
    ),
    (
        'Como manter o corpo hidratado?',
        'FINALIZACAO',
        'Muito bem! Beber água regularmente ao longo do dia é um hábito importante. Também podemos obter água por meio de alimentos, como frutas e verduras.',
        3
    ),
    (
        'Cuidados com a higiene dos alimentos',
        'MENSAGEM',
        'Os cuidados com os alimentos começam antes mesmo de comer! A higiene durante o preparo ajuda a reduzir o risco de contaminações.',
        1
    ),
    (
        'Cuidados com a higiene dos alimentos',
        'PERGUNTA',
        'Qual atitude ajuda a prevenir a contaminação dos alimentos?',
        2
    ),
    (
        'Cuidados com a higiene dos alimentos',
        'FINALIZACAO',
        'Excelente! Lavar as mãos com água e sabão antes de preparar ou consumir alimentos é uma atitude simples e importante para a prevenção.',
        3
    ),
    (
        'O que faz parte de uma alimentação saudável?',
        'MENSAGEM',
        'Uma alimentação saudável não precisa ser complicada! O importante é buscar variedade, equilíbrio e dar preferência a alimentos in natura ou minimamente processados.',
        1
    ),
    (
        'O que faz parte de uma alimentação saudável?',
        'PERGUNTA',
        'Qual opção representa uma escolha mais próxima de uma alimentação saudável?',
        2
    ),
    (
        'O que faz parte de uma alimentação saudável?',
        'FINALIZACAO',
        'Parabéns! Uma alimentação variada, com frutas, verduras, legumes, feijões e outros alimentos naturais, contribui para a saúde. Pequenas escolhas também fazem diferença!',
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
      'Vacina da gripe causa gripe?',
      'Antibióticos curam gripe e resfriado?',
      'As vacinas enfraquecem o sistema imunológico?',
      'Como manter o corpo hidratado?',
      'Cuidados com a higiene dos alimentos',
      'O que faz parte de uma alimentação saudável?'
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
        'Vacina da gripe causa gripe?',
        'Verdade',
        FALSE,
        'Isso é um mito! A vacina contra a gripe não provoca a gripe. Ela prepara o sistema imunológico para reconhecer o vírus e ajudar a proteger o organismo.'
    ),
    (
        'Vacina da gripe causa gripe?',
        'Mito',
        TRUE,
        'Correto! A vacina contra a gripe não causa a doença. Ela estimula uma resposta de proteção do organismo contra o vírus influenza.'
    ),
    (
        'Antibióticos curam gripe e resfriado?',
        'Sim, porque combatem qualquer microrganismo.',
        FALSE,
        'Na verdade, antibióticos atuam contra bactérias. Eles não são eficazes contra vírus que causam gripes e resfriados.'
    ),
    (
        'Antibióticos curam gripe e resfriado?',
        'Não, pois são causados por vírus.',
        TRUE,
        'Correto! Antibióticos não tratam infecções virais. Seu uso deve ocorrer somente quando indicado por um profissional de saúde.'
    ),
    (
        'Antibióticos curam gripe e resfriado?',
        'Sim, mas somente quando há febre.',
        FALSE,
        'A presença de febre não significa que uma infecção precise de antibióticos. Esses medicamentos atuam contra bactérias, não contra vírus.'
    ),
    (
        'As vacinas enfraquecem o sistema imunológico?',
        'Sim, porque sobrecarregam as defesas.',
        FALSE,
        'Isso é um mito! As vacinas são desenvolvidas para estimular uma resposta imunológica específica e preparar o organismo para combater doenças.'
    ),
    (
        'As vacinas enfraquecem o sistema imunológico?',
        'Não, elas ajudam a preparar as defesas do organismo.',
        TRUE,
        'Muito bem! As vacinas estimulam o sistema imunológico a reconhecer determinados agentes infecciosos e responder de maneira mais eficiente.'
    ),
    (
        'As vacinas enfraquecem o sistema imunológico?',
        'Sim, porque substituem as defesas naturais.',
        FALSE,
        'As vacinas não substituem o sistema imunológico. Elas trabalham junto com ele, estimulando uma resposta de proteção.'
    ),
    (
        'Como manter o corpo hidratado?',
        'Beber água regularmente ao longo do dia.',
        TRUE,
        'Isso mesmo! Beber água ao longo do dia ajuda a manter o organismo hidratado. A necessidade individual pode variar conforme fatores como idade, atividade física e clima.'
    ),
    (
        'Como manter o corpo hidratado?',
        'Beber toda a água de uma só vez.',
        FALSE,
        'O ideal é distribuir a ingestão de líquidos ao longo do dia, em vez de tentar consumir grandes quantidades de uma só vez.'
    ),
    (
        'Como manter o corpo hidratado?',
        'Substituir a água por refrigerantes.',
        FALSE,
        'Refrigerantes e bebidas adoçadas não são as melhores opções para a hidratação. A água deve ser priorizada.'
    ),
    (
        'Cuidados com a higiene dos alimentos',
        'Lavar as mãos com água e sabão antes do preparo.',
        TRUE,
        'Correto! Lavar as mãos antes de preparar ou consumir alimentos ajuda a evitar a transmissão de microrganismos.'
    ),
    (
        'Cuidados com a higiene dos alimentos',
        'Lavar as mãos somente depois de terminar de cozinhar.',
        FALSE,
        'A higiene das mãos deve acontecer antes de preparar os alimentos e também em outros momentos importantes, como depois de usar o banheiro.'
    ),
    (
        'Cuidados com a higiene dos alimentos',
        'Utilizar os mesmos utensílios sem higienização.',
        FALSE,
        'Utensílios precisam ser higienizados adequadamente. O cuidado durante o preparo ajuda a evitar contaminações.'
    ),
    (
        'O que faz parte de uma alimentação saudável?',
        'Variar alimentos e priorizar frutas, verduras e legumes.',
        TRUE,
        'Muito bem! Uma alimentação variada, com alimentos in natura ou minimamente processados, contribui para uma rotina alimentar mais saudável.'
    ),
    (
        'O que faz parte de uma alimentação saudável?',
        'Consumir principalmente refrigerantes e produtos industrializados.',
        FALSE,
        'O consumo frequente de bebidas adoçadas e alimentos ultraprocessados deve ser evitado. Prefira alimentos frescos e variados sempre que possível.'
    ),
    (
        'O que faz parte de uma alimentação saudável?',
        'Eliminar todos os carboidratos das refeições.',
        FALSE,
        'Não é necessário eliminar todos os carboidratos. Uma alimentação equilibrada deve incluir variedade de alimentos e considerar as necessidades de cada pessoa.'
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
