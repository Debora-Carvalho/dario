
CREATE TABLE usuario_dia_atividade (
    id INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    usuario_id UUID NOT NULL,
    data_atividade DATE NOT NULL DEFAULT CURRENT_DATE,

    CONSTRAINT fk_usuario_dia_atividade_usuario
        FOREIGN KEY (usuario_id)
        REFERENCES usuario (id),

    CONSTRAINT uq_usuario_dia_atividade
        UNIQUE (usuario_id, data_atividade)
);

CREATE INDEX idx_usuario_dia_atividade_usuario_data
    ON usuario_dia_atividade (usuario_id, data_atividade);


CREATE TABLE atividade_fisica (
    id INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    usuario_id UUID NOT NULL,
    exercicio_id INT NOT NULL,
    duracao_minutos INT NOT NULL,
    data_registro TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_atividade_fisica_usuario
        FOREIGN KEY (usuario_id)
        REFERENCES usuario (id),

    CONSTRAINT fk_atividade_fisica_exercicio
        FOREIGN KEY (exercicio_id)
        REFERENCES exercicio (id),

    CONSTRAINT chk_atividade_fisica_duracao
        CHECK (duracao_minutos > 0)
);

CREATE INDEX idx_atividade_fisica_usuario_data
    ON atividade_fisica (usuario_id, data_registro);

CREATE INDEX idx_atividade_fisica_exercicio
    ON atividade_fisica (exercicio_id);
