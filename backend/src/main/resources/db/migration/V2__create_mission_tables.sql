-- Tabela de missões
CREATE TABLE missao (
    id INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,

    titulo VARCHAR(120) NOT NULL,
    descricao TEXT NOT NULL,

    categoria VARCHAR(20) NOT NULL,

    xp INT NOT NULL,

    disponivel BOOLEAN NOT NULL DEFAULT TRUE,

    CONSTRAINT chk_missao_categoria
        CHECK (
            categoria IN (
                'EXERCICIO',
                'AUTOCUIDADO',
                'ALIMENTACAO',
                'HIDRATACAO'
            )
        ),

    CONSTRAINT chk_missao_xp
        CHECK (xp > 0)
);

-- Tabela de missões atribuídas aos usuários
CREATE TABLE usuario_missao (
    id INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,

    usuario_id UUID NOT NULL,
    missao_id INT NOT NULL,

    data_atribuicao DATE NOT NULL DEFAULT CURRENT_DATE,

    status VARCHAR(30) NOT NULL DEFAULT 'PENDENTE',

    CONSTRAINT fk_usuario_missao_usuario
        FOREIGN KEY (usuario_id)
        REFERENCES usuario (id),

    CONSTRAINT fk_usuario_missao_missao
        FOREIGN KEY (missao_id)
        REFERENCES missao (id),

    CONSTRAINT uq_usuario_missao_dia
        UNIQUE (usuario_id, data_atribuicao, missao_id),

    CONSTRAINT chk_usuario_missao_status
        CHECK (
            status IN (
                'PENDENTE',
                'IGNORADA',
                'PARCIALMENTE_REALIZADA',
                'CONCLUIDA'
            )
        )
);

CREATE INDEX idx_usuario_missao_usuario_data
    ON usuario_missao (usuario_id, data_atribuicao);

CREATE INDEX idx_missao_categoria
    ON missao (categoria);
