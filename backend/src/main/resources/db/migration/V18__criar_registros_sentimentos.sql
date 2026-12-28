CREATE TABLE usuario_sentimento (
    id INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    usuario_id UUID NOT NULL,
    sentimento VARCHAR(30) NOT NULL,
    data_registro DATE NOT NULL,
    atualizado_em TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_usuario_sentimento_usuario
        FOREIGN KEY (usuario_id)
        REFERENCES usuario (id)
        ON DELETE CASCADE,

    CONSTRAINT uq_usuario_sentimento_usuario_data
        UNIQUE (usuario_id, data_registro)
);

CREATE INDEX idx_usuario_sentimento_usuario_data
    ON usuario_sentimento (usuario_id, data_registro);
