-- Adiciona o proprietário da missão.
-- NULL representa uma missão oficial.
ALTER TABLE missao
ADD COLUMN usuario_id UUID;

-- Relaciona missões pessoais aos seus respectivos usuários.
ALTER TABLE missao
ADD CONSTRAINT fk_missao_usuario
FOREIGN KEY (usuario_id)
REFERENCES usuario (id);

-- Facilita a consulta das missões de cada usuário.
CREATE INDEX idx_missao_usuario
ON missao (usuario_id);