### public.atividade_fisica

| Column          | Type                     | Nullable | Key | References          |
| --------------- | ------------------------ | -------- | --- | ------------------- |
| id              | integer                  | no       | PK  |                     |
| usuario_id      | uuid                     | no       | FK  | public.usuario.id   |
| exercicio_id    | integer                  | no       | FK  | public.exercicio.id |
| duracao_minutos | integer                  | no       |     |                     |
| data_registro   | timestamp with time zone | no       |     |                     |

### public.campanha

| Column      | Type                   | Nullable | Key | References |
| ----------- | ---------------------- | -------- | --- | ---------- |
| id          | integer                | no       | PK  |            |
| titulo      | character varying(120) | no       |     |            |
| descricao   | text                   | no       |     |            |
| categoria   | character varying(60)  | no       |     |            |
| recorrente  | boolean                | no       |     |            |
| mes_inicio  | integer                | yes      |     |            |
| dia_inicio  | integer                | yes      |     |            |
| mes_fim     | integer                | yes      |     |            |
| dia_fim     | integer                | yes      |     |            |
| data_inicio | date                   | yes      |     |            |
| data_fim    | date                   | yes      |     |            |
| cor_faixa   | character varying(7)   | no       |     |            |
| ativa       | boolean                | no       |     |            |

### public.conteudo_educativo

| Column     | Type                     | Nullable | Key | References |
| ---------- | ------------------------ | -------- | --- | ---------- |
| id         | integer                  | no       | PK  |            |
| titulo     | character varying(120)   | no       |     |            |
| descricao  | text                     | no       |     |            |
| categoria  | character varying(40)    | no       |     |            |
| tipo       | character varying(30)    | no       |     |            |
| fonte      | character varying(150)   | yes      |     |            |
| url_fonte  | text                     | yes      |     |            |
| disponivel | boolean                  | no       |     |            |
| criado_em  | timestamp with time zone | no       |     |            |

### public.etapa_educativa

| Column           | Type                  | Nullable | Key | References                         |
| ---------------- | --------------------- | -------- | --- | ---------------------------------- |
| id               | integer               | no       | PK  |                                    |
| conteudo_id      | integer               | no       | FK  | public.etapa_educativa.conteudo_id |
| tipo             | character varying(20) | no       |     |                                    |
| texto            | text                  | no       |     |                                    |
| ordem            | integer               | no       |     |                                    |
| proxima_etapa_id | integer               | yes      | FK  | public.etapa_educativa.id          |

### public.evento

| Column       | Type                   | Nullable | Key | References        |
| ------------ | ---------------------- | -------- | --- | ----------------- |
| id           | integer                | no       | PK  |                   |
| usuario_id   | uuid                   | no       | FK  | public.usuario.id |
| titulo       | character varying(120) | no       |     |                   |
| descricao    | text                   | no       |     |                   |
| categoria    | character varying(30)  | no       |     |                   |
| data         | date                   | no       |     |                   |
| horario      | time without time zone | no       |     |                   |
| local_evento | character varying(200) | no       |     |                   |
| visibilidade | character varying(10)  | no       |     |                   |
| ativo        | boolean                | no       |     |                   |

### public.exercicio

| Column          | Type                   | Nullable | Key | References        |
| --------------- | ---------------------- | -------- | --- | ----------------- |
| id              | integer                | no       | PK  |                   |
| usuario_id      | uuid                   | yes      | FK  | public.usuario.id |
| nome            | character varying(120) | no       |     |                   |
| descricao       | text                   | no       |     |                   |
| categoria       | character varying(40)  | no       |     |                   |
| duracao_minutos | integer                | no       |     |                   |
| dificuldade     | character varying(20)  | no       |     |                   |
| materiais       | text                   | yes      |     |                   |
| regiao_corporal | character varying(80)  | no       |     |                   |
| video_url       | character varying(500) | yes      |     |                   |
| visibilidade    | character varying(10)  | no       |     |                   |
| ativo           | boolean                | no       |     |                   |

### public.flyway_schema_history

| Column         | Type                        | Nullable | Key | References |
| -------------- | --------------------------- | -------- | --- | ---------- |
| installed_rank | integer                     | no       | PK  |            |
| version        | character varying(50)       | yes      |     |            |
| description    | character varying(200)      | no       |     |            |
| type           | character varying(20)       | no       |     |            |
| script         | character varying(1000)     | no       |     |            |
| checksum       | integer                     | yes      |     |            |
| installed_by   | character varying(100)      | no       |     |            |
| installed_on   | timestamp without time zone | no       |     |            |
| execution_time | integer                     | no       |     |            |
| success        | boolean                     | no       |     |            |

### public.meditacao

| Column          | Type                   | Nullable | Key | References |
| --------------- | ---------------------- | -------- | --- | ---------- |
| id              | integer                | no       | PK  |            |
| titulo          | character varying(120) | no       |     |            |
| descricao       | text                   | no       |     |            |
| duracao_minutos | integer                | no       |     |            |
| instrucao       | text                   | no       |     |            |
| ativa           | boolean                | no       |     |            |

### public.missao

| Column     | Type                   | Nullable | Key | References        |
| ---------- | ---------------------- | -------- | --- | ----------------- |
| id         | integer                | no       | PK  |                   |
| titulo     | character varying(120) | no       |     |                   |
| descricao  | text                   | no       |     |                   |
| categoria  | character varying(20)  | no       |     |                   |
| xp         | integer                | no       |     |                   |
| disponivel | boolean                | no       |     |                   |
| usuario_id | uuid                   | yes      | FK  | public.usuario.id |

### public.movimentacao_xp

| Column        | Type                     | Nullable | Key | References        |
| ------------- | ------------------------ | -------- | --- | ----------------- |
| id            | integer                  | no       | PK  |                   |
| usuario_id    | uuid                     | no       | FK  | public.usuario.id |
| origem        | character varying(30)    | no       |     |                   |
| referencia_id | integer                  | no       |     |                   |
| xp            | integer                  | no       |     |                   |
| data_registro | timestamp with time zone | no       |     |                   |
| ativo         | boolean                  | no       |     |                   |

### public.opcao_etapa

| Column           | Type                   | Nullable | Key | References                |
| ---------------- | ---------------------- | -------- | --- | ------------------------- |
| id               | integer                | no       | PK  |                           |
| etapa_id         | integer                | no       | FK  | public.etapa_educativa.id |
| texto            | character varying(255) | no       |     |                           |
| correta          | boolean                | no       |     |                           |
| explicacao       | text                   | yes      |     |                           |
| proxima_etapa_id | integer                | yes      | FK  | public.etapa_educativa.id |

### public.resposta_educativa

| Column        | Type                     | Nullable | Key | References                  |
| ------------- | ------------------------ | -------- | --- | --------------------------- |
| id            | integer                  | no       | PK  |                             |
| sessao_id     | integer                  | no       | FK  | public.sessao_educativa.id  |
| etapa_id      | integer                  | no       | FK  | public.opcao_etapa.etapa_id |
| opcao_id      | integer                  | no       | FK  | public.opcao_etapa.id       |
| respondida_em | timestamp with time zone | no       |     |                             |

### public.sessao_educativa

| Column         | Type                     | Nullable | Key | References                         |
| -------------- | ------------------------ | -------- | --- | ---------------------------------- |
| id             | integer                  | no       | PK  |                                    |
| usuario_id     | uuid                     | no       | FK  | public.usuario.id                  |
| conteudo_id    | integer                  | no       | FK  | public.etapa_educativa.conteudo_id |
| etapa_atual_id | integer                  | yes      | FK  | public.etapa_educativa.id          |
| status         | character varying(20)    | no       |     |                                    |
| xp_concedido   | boolean                  | no       |     |                                    |
| iniciada_em    | timestamp with time zone | no       |     |                                    |
| concluida_em   | timestamp with time zone | yes      |     |                                    |

### public.usuario

| Column          | Type                   | Nullable | Key    | References |
| --------------- | ---------------------- | -------- | ------ | ---------- |
| id              | uuid                   | no       | PK     |            |
| nome            | character varying(120) | no       |        |            |
| email           | character varying(180) | no       | unique |            |
| senha           | character varying(255) | no       |        |            |
| data_nascimento | date                   | no       |        |            |
| cep             | character varying(9)   | yes      |        |            |
| estado          | character varying(2)   | yes      |        |            |
| cidade          | character varying(120) | yes      |        |            |
| genero          | character varying(30)  | yes      |        |            |
| avatar_id       | character varying(50)  | yes      |        |            |
| is_admin        | boolean                | no       |        |            |
| criado_em       | date                   | no       |        |            |
| latitude        | double precision       | yes      |        |            |
| longitude       | double precision       | yes      |        |            |

### public.usuario_dia_atividade

| Column         | Type    | Nullable | Key | References        |
| -------------- | ------- | -------- | --- | ----------------- |
| id             | integer | no       | PK  |                   |
| usuario_id     | uuid    | no       | FK  | public.usuario.id |
| data_atividade | date    | no       |     |                   |

### public.usuario_meditacao

| Column          | Type    | Nullable | Key | References          |
| --------------- | ------- | -------- | --- | ------------------- |
| id              | integer | no       | PK  |                     |
| usuario_id      | uuid    | no       | FK  | public.usuario.id   |
| meditacao_id    | integer | no       | FK  | public.meditacao.id |
| data_realizacao | date    | no       |     |                     |

### public.usuario_missao

| Column          | Type                  | Nullable | Key | References        |
| --------------- | --------------------- | -------- | --- | ----------------- |
| id              | integer               | no       | PK  |                   |
| usuario_id      | uuid                  | no       | FK  | public.usuario.id |
| missao_id       | integer               | no       | FK  | public.missao.id  |
| data_atribuicao | date                  | no       |     |                   |
| status          | character varying(30) | no       |     |                   |
