CREATE TABLE conteudo_educativo (
    id INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    titulo VARCHAR(120) NOT NULL,
    descricao TEXT NOT NULL,
    categoria VARCHAR(40) NOT NULL,
    tipo VARCHAR(30) NOT NULL,
    fonte VARCHAR(150),
    url_fonte TEXT,
    disponivel BOOLEAN NOT NULL DEFAULT TRUE,
    criado_em TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT chk_conteudo_educativo_tipo
        CHECK (tipo IN ('MITOS_E_VERDADES', 'PREVENCAO'))
);

CREATE TABLE etapa_educativa (
    id INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    conteudo_id INT NOT NULL,
    tipo VARCHAR(20) NOT NULL,
    texto TEXT NOT NULL,
    ordem INT NOT NULL,
    proxima_etapa_id INT,

    CONSTRAINT fk_etapa_educativa_conteudo
        FOREIGN KEY (conteudo_id)
        REFERENCES conteudo_educativo(id),

    CONSTRAINT fk_etapa_educativa_proxima
        FOREIGN KEY (proxima_etapa_id, conteudo_id)
        REFERENCES etapa_educativa(id, conteudo_id),

    CONSTRAINT uq_etapa_educativa_id_conteudo
        UNIQUE (id, conteudo_id),

    CONSTRAINT uq_etapa_educativa_ordem
        UNIQUE (conteudo_id, ordem),

    CONSTRAINT chk_etapa_educativa_tipo
        CHECK (tipo IN ('MENSAGEM', 'PERGUNTA', 'FINALIZACAO')),

    CONSTRAINT chk_etapa_educativa_ordem
        CHECK (ordem > 0)
);

CREATE TABLE opcao_etapa (
    id INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    etapa_id INT NOT NULL,
    texto VARCHAR(255) NOT NULL,
    correta BOOLEAN NOT NULL DEFAULT FALSE,
    explicacao TEXT,
    proxima_etapa_id INT,

    CONSTRAINT fk_opcao_etapa_etapa
        FOREIGN KEY (etapa_id)
        REFERENCES etapa_educativa(id),

    CONSTRAINT fk_opcao_etapa_proxima
        FOREIGN KEY (proxima_etapa_id)
        REFERENCES etapa_educativa(id),

    CONSTRAINT uq_opcao_etapa_id_etapa
        UNIQUE (id, etapa_id)
);

CREATE TABLE sessao_educativa (
    id INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    usuario_id UUID NOT NULL,
    conteudo_id INT NOT NULL,
    etapa_atual_id INT,
    status VARCHAR(20) NOT NULL DEFAULT 'EM_ANDAMENTO',
    xp_concedido BOOLEAN NOT NULL DEFAULT FALSE,
    iniciada_em TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    concluida_em TIMESTAMP WITH TIME ZONE,

    CONSTRAINT fk_sessao_educativa_usuario
        FOREIGN KEY (usuario_id)
        REFERENCES usuario(id),

    CONSTRAINT fk_sessao_educativa_conteudo
        FOREIGN KEY (conteudo_id)
        REFERENCES conteudo_educativo(id),

    CONSTRAINT fk_sessao_educativa_etapa
        FOREIGN KEY (etapa_atual_id, conteudo_id)
        REFERENCES etapa_educativa(id, conteudo_id),

    CONSTRAINT chk_sessao_educativa_status
        CHECK (status IN ('EM_ANDAMENTO', 'CONCLUIDA')),

    CONSTRAINT chk_sessao_educativa_conclusao
        CHECK (
            (status = 'EM_ANDAMENTO' AND concluida_em IS NULL)
            OR
            (status = 'CONCLUIDA' AND concluida_em IS NOT NULL)
        ),

    CONSTRAINT chk_sessao_educativa_xp
        CHECK (xp_concedido = FALSE OR status = 'CONCLUIDA')
);

CREATE UNIQUE INDEX uq_sessao_educativa_xp
    ON sessao_educativa(usuario_id, conteudo_id)
    WHERE xp_concedido = TRUE;

CREATE TABLE resposta_educativa (
    id INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    sessao_id INT NOT NULL,
    etapa_id INT NOT NULL,
    opcao_id INT NOT NULL,
    respondida_em TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_resposta_educativa_sessao
        FOREIGN KEY (sessao_id)
        REFERENCES sessao_educativa(id),

    CONSTRAINT fk_resposta_educativa_etapa
        FOREIGN KEY (etapa_id)
        REFERENCES etapa_educativa(id),

    CONSTRAINT fk_resposta_educativa_opcao
        FOREIGN KEY (opcao_id, etapa_id)
        REFERENCES opcao_etapa(id, etapa_id),

    CONSTRAINT uq_resposta_educativa_sessao_etapa
        UNIQUE (sessao_id, etapa_id)
);

CREATE INDEX idx_etapa_educativa_conteudo
    ON etapa_educativa(conteudo_id);

CREATE INDEX idx_opcao_etapa_etapa
    ON opcao_etapa(etapa_id);

CREATE INDEX idx_sessao_educativa_usuario
    ON sessao_educativa(usuario_id);

CREATE INDEX idx_sessao_educativa_conteudo
    ON sessao_educativa(conteudo_id);

CREATE INDEX idx_resposta_educativa_sessao
    ON resposta_educativa(sessao_id);
