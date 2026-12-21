DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1
        FROM usuario
        WHERE id = 'd34c134e-5cf7-434a-9ec1-791b43bdcfcf'
    ) THEN
        RAISE EXCEPTION 'Usuário informado não encontrado.';
    END IF;
END;
$$;

INSERT INTO campanha (
    titulo,
    descricao,
    categoria,
    recorrente,
    mes_inicio,
    dia_inicio,
    mes_fim,
    dia_fim,
    cor_faixa
) VALUES
(
    'Janeiro Branco',
    'Campanha de conscientização sobre a importância da saúde mental, incentivando o cuidado emocional e a busca por apoio psicológico.',
    'SAUDE_MENTAL',
    TRUE, 1, 1, 1, 31, '#D8D8D8'
),
(
    'Abril Azul',
    'Campanha de conscientização sobre o Transtorno do Espectro Autista, promovendo informação, inclusão e respeito.',
    'CONSCIENTIZACAO',
    TRUE, 4, 1, 4, 30, '#65A9D8'
),
(
    'Junho Vermelho',
    'Campanha de incentivo à doação voluntária de sangue e conscientização sobre a importância dos estoques dos bancos de sangue.',
    'DOACAO_DE_SANGUE',
    TRUE, 6, 1, 6, 30, '#D94A4A'
),
(
    'Julho Amarelo',
    'Campanha de conscientização sobre as hepatites virais, incentivando a prevenção, a vacinação e o diagnóstico precoce.',
    'PREVENCAO',
    TRUE, 7, 1, 7, 31, '#E8C547'
),
(
    'Agosto Dourado',
    'Campanha de incentivo ao aleitamento materno e de conscientização sobre seus benefícios para a saúde da mãe e do bebê.',
    'SAUDE_MATERNO_INFANTIL',
    TRUE, 8, 1, 8, 31, '#D6A84B'
),
(
    'Setembro Amarelo',
    'Campanha de conscientização sobre saúde mental e prevenção do suicídio, incentivando o acolhimento e a busca por ajuda.',
    'SAUDE_MENTAL',
    TRUE, 9, 1, 9, 30, '#F2C94C'
),
(
    'Outubro Rosa',
    'Campanha de conscientização sobre o câncer de mama, incentivando a prevenção, o autocuidado e o diagnóstico precoce.',
    'SAUDE_DA_MULHER',
    TRUE, 10, 1, 10, 31, '#E88AA8'
),
(
    'Novembro Azul',
    'Campanha de conscientização sobre a saúde do homem, incentivando a prevenção e o diagnóstico precoce de doenças.',
    'SAUDE_DO_HOMEM',
    TRUE, 11, 1, 11, 30, '#3979B9'
),
(
    'Dezembro Vermelho',
    'Campanha de conscientização sobre HIV, AIDS e outras infecções sexualmente transmissíveis, promovendo prevenção, testagem e tratamento.',
    'PREVENCAO',
    TRUE, 12, 1, 12, 31, '#D94A4A'
);

INSERT INTO evento (
    usuario_id,
    titulo,
    descricao,
    categoria,
    data,
    horario,
    local_evento,
    visibilidade
) VALUES
(
    'd34c134e-5cf7-434a-9ec1-791b43bdcfcf',
    'Consulta médica',
    'Consulta de rotina para acompanhamento da saúde.',
    'CONSULTA_MEDICA',
    '2027-01-08',
    '09:00',
    'Clínica médica',
    'PRIVADO'
),
(
    'd34c134e-5cf7-434a-9ec1-791b43bdcfcf',
    'Exames de rotina',
    'Realização de exames laboratoriais periódicos.',
    'EXAMES',
    '2027-01-12',
    '07:30',
    'Laboratório de análises clínicas',
    'PRIVADO'
),
(
    'd34c134e-5cf7-434a-9ec1-791b43bdcfcf',
    'Vacinação',
    'Verificar a carteira de vacinação e atualizar as doses necessárias.',
    'VACINACAO',
    '2027-01-18',
    '10:00',
    'Unidade Básica de Saúde',
    'PRIVADO'
),
(
    'd34c134e-5cf7-434a-9ec1-791b43bdcfcf',
    'Caminhada ao ar livre',
    'Momento reservado para praticar atividade física e movimentar o corpo.',
    'ATIVIDADE_FISICA',
    '2027-01-23',
    '07:00',
    'Parque municipal',
    'PRIVADO'
),
(
    'd34c134e-5cf7-434a-9ec1-791b43bdcfcf',
    'Momento de autocuidado',
    'Reservar um período para relaxamento e cuidados pessoais.',
    'AUTOCUIDADO',
    '2027-02-06',
    '16:00',
    'Em casa',
    'PRIVADO'
),
(
    'd34c134e-5cf7-434a-9ec1-791b43bdcfcf',
    'Avaliação de saúde preventiva',
    'Acompanhamento preventivo para avaliar hábitos e indicadores de saúde.',
    'SAUDE_PREVENTIVA',
    '2027-02-15',
    '14:00',
    'Clínica de saúde',
    'PRIVADO'
);
