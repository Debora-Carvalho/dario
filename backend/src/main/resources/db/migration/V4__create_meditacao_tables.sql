-- Tabela de catálogo de meditações
CREATE TABLE meditacao (
    id INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    titulo VARCHAR(120) NOT NULL,
    descricao TEXT NOT NULL,
    duracao_minutos INT NOT NULL,
    instrucao TEXT NOT NULL,
    ativa BOOLEAN NOT NULL DEFAULT TRUE,

    CONSTRAINT chk_meditacao_duracao
        CHECK (duracao_minutos > 0)
);

-- Histórico de meditações realizadas pelos usuários
CREATE TABLE usuario_meditacao (
    id INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    usuario_id UUID NOT NULL,
    meditacao_id INT NOT NULL,
    data_realizacao DATE NOT NULL DEFAULT CURRENT_DATE,

    CONSTRAINT fk_usuario_meditacao_usuario
        FOREIGN KEY (usuario_id)
        REFERENCES usuario (id),

    CONSTRAINT fk_usuario_meditacao_meditacao
        FOREIGN KEY (meditacao_id)
        REFERENCES meditacao (id)
);

-- Índices para consultas do histórico
CREATE INDEX idx_usuario_meditacao_usuario_data
    ON usuario_meditacao (usuario_id, data_realizacao);

CREATE INDEX idx_usuario_meditacao_meditacao
    ON usuario_meditacao (meditacao_id);

-- Catálogo inicial de meditações
INSERT INTO meditacao (
    titulo,
    descricao,
    duracao_minutos,
    instrucao
) VALUES
(
    'Respire e relaxe',
    'Desacelere, alivie a tensão e encontre um momento de tranquilidade.',
    3,
    'Uma pausa rápida para respirar e relaxar.'
),
(
    'Comece bem o dia',
    'Desperte sua atenção e prepare-se para um dia mais leve.',
    5,
    'Comece o dia com calma e presença.'
),
(
    'Pausa consciente',
    'Afaste-se da correria e dedique alguns minutos ao momento presente.',
    5,
    'Permita-se fazer uma pausa.'
),
(
    'Momento de tranquilidade',
    'Reserve um tempo maior para relaxar e cuidar de si.',
    10,
    'Um momento especial para desacelerar.'
);
