
CREATE TABLE exercicio (
    id INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    usuario_id UUID,
    nome VARCHAR(120) NOT NULL,
    descricao TEXT NOT NULL,
    categoria VARCHAR(40) NOT NULL,
    duracao_minutos INT NOT NULL,
    dificuldade VARCHAR(20) NOT NULL,
    materiais TEXT,
    regiao_corporal VARCHAR(80) NOT NULL,
    video_url VARCHAR(500),
    visibilidade VARCHAR(10) NOT NULL DEFAULT 'PUBLICO',
    ativo BOOLEAN NOT NULL DEFAULT TRUE,

    CONSTRAINT fk_exercicio_usuario
        FOREIGN KEY (usuario_id)
        REFERENCES usuario (id),

    CONSTRAINT chk_exercicio_duracao
        CHECK (duracao_minutos > 0),

    CONSTRAINT chk_exercicio_dificuldade
        CHECK (dificuldade IN (
            'INICIANTE',
            'INTERMEDIARIO',
            'AVANCADO'
        )),

    CONSTRAINT chk_exercicio_visibilidade
        CHECK (visibilidade IN (
            'PUBLICO',
            'PRIVADO'
        )),

    CONSTRAINT chk_exercicio_oficial_publico
        CHECK (
            usuario_id IS NOT NULL
            OR visibilidade = 'PUBLICO'
        )
);

CREATE INDEX idx_exercicio_usuario
    ON exercicio (usuario_id);

CREATE INDEX idx_exercicio_categoria
    ON exercicio (categoria);

CREATE INDEX idx_exercicio_visibilidade
    ON exercicio (visibilidade);
