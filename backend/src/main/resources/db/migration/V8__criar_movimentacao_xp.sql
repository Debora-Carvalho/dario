CREATE TABLE movimentacao_xp (
    id INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    usuario_id UUID NOT NULL,
    origem VARCHAR(30) NOT NULL,
    referencia_id INT NOT NULL,
    xp INT NOT NULL,
    data_registro TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_movimentacao_xp_usuario
        FOREIGN KEY (usuario_id)
        REFERENCES usuario(id),

    CONSTRAINT chk_movimentacao_xp_positivo
        CHECK (xp > 0),

    CONSTRAINT uq_movimentacao_xp_origem_referencia
        UNIQUE (origem, referencia_id)
);

CREATE INDEX idx_movimentacao_xp_usuario_data
    ON movimentacao_xp(usuario_id, data_registro);
