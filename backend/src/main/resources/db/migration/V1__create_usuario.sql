CREATE TABLE usuario (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    nome VARCHAR(120) NOT NULL,
    email VARCHAR(180) NOT NULL UNIQUE,
    senha VARCHAR(255) NOT NULL,
    data_nascimento DATE NOT NULL,
    cep VARCHAR(9),
    estado VARCHAR(2),
    cidade VARCHAR(120),
    genero VARCHAR(30),
    avatar_id VARCHAR(50) DEFAULT NULL,
    is_admin BOOLEAN NOT NULL DEFAULT FALSE,
    criado_em DATE NOT NULL DEFAULT CURRENT_DATE
);
