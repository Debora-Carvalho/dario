CREATE TABLE evento (
    id INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    usuario_id UUID NOT NULL,
    titulo VARCHAR(120) NOT NULL,
    descricao TEXT NOT NULL,
    categoria VARCHAR(30) NOT NULL,
    data DATE NOT NULL,
    horario TIME NOT NULL,
    local_evento VARCHAR(200) NOT NULL,
    visibilidade VARCHAR(10) NOT NULL DEFAULT 'PRIVADO',
    ativo BOOLEAN NOT NULL DEFAULT TRUE,

    CONSTRAINT fk_evento_usuario
        FOREIGN KEY (usuario_id) REFERENCES usuario (id),

    CONSTRAINT chk_evento_categoria
        CHECK (categoria IN (
            'CONSULTA_MEDICA',
            'EXAMES',
            'VACINACAO',
            'SAUDE_PREVENTIVA',
            'ATIVIDADE_FISICA',
            'AUTOCUIDADO',
            'BEM_ESTAR',
            'OUTRO'
        )),

    CONSTRAINT chk_evento_visibilidade
        CHECK (visibilidade IN ('PUBLICO', 'PRIVADO'))
);

CREATE INDEX idx_evento_usuario_data
    ON evento (usuario_id, data);

CREATE INDEX idx_evento_visibilidade_data
    ON evento (visibilidade, data);


CREATE TABLE campanha (
    id INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    titulo VARCHAR(120) NOT NULL,
    descricao TEXT NOT NULL,
    categoria VARCHAR(60) NOT NULL,

    recorrente BOOLEAN NOT NULL DEFAULT FALSE,

    mes_inicio INT,
    dia_inicio INT,
    mes_fim INT,
    dia_fim INT,

    data_inicio DATE,
    data_fim DATE,

    cor_faixa VARCHAR(7) NOT NULL,
    ativa BOOLEAN NOT NULL DEFAULT TRUE,

    CONSTRAINT chk_campanha_cor
        CHECK (cor_faixa ~ '^#[0-9A-Fa-f]{6}$'),

    CONSTRAINT chk_campanha_periodo
        CHECK (
            (
                recorrente = TRUE
                AND mes_inicio IS NOT NULL
                AND dia_inicio IS NOT NULL
                AND mes_fim IS NOT NULL
                AND dia_fim IS NOT NULL
                AND data_inicio IS NULL
                AND data_fim IS NULL
            )
            OR
            (
                recorrente = FALSE
                AND mes_inicio IS NULL
                AND dia_inicio IS NULL
                AND mes_fim IS NULL
                AND dia_fim IS NULL
                AND data_inicio IS NOT NULL
                AND data_fim IS NOT NULL
                AND data_inicio <= data_fim
            )
        ),

    CONSTRAINT chk_campanha_mes_inicio
        CHECK (mes_inicio IS NULL OR mes_inicio BETWEEN 1 AND 12),

    CONSTRAINT chk_campanha_mes_fim
        CHECK (mes_fim IS NULL OR mes_fim BETWEEN 1 AND 12),

    CONSTRAINT chk_campanha_dia_inicio
        CHECK (
            dia_inicio IS NULL
            OR dia_inicio BETWEEN 1 AND 31
        ),

    CONSTRAINT chk_campanha_dia_fim
        CHECK (
            dia_fim IS NULL
            OR dia_fim BETWEEN 1 AND 31
        ),

    CONSTRAINT chk_campanha_data_inicio_recorrente
        CHECK (
            mes_inicio IS NULL
            OR make_date(2000, mes_inicio, dia_inicio) IS NOT NULL
        ),

    CONSTRAINT chk_campanha_data_fim_recorrente
        CHECK (
            mes_fim IS NULL
            OR make_date(2000, mes_fim, dia_fim) IS NOT NULL
        )
);

CREATE INDEX idx_campanha_ativa
    ON campanha (ativa);
