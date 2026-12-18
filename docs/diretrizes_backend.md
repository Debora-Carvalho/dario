# DARIO — Regras e Diretrizes do Backend

## 1. Visão geral

O backend do DARIO é responsável por disponibilizar os serviços da plataforma, gerenciar os dados dos usuários, validar as operações e garantir a integridade das informações armazenadas.

### 1.1. Tecnologias utilizadas

- **Linguagem:** Java 25.
- **Framework:** Spring Boot 4.2.0.
- **Persistência:** Spring Data JPA e Hibernate.
- **Banco de dados:** PostgreSQL 18.
- **Hospedagem do banco:** Neon.
- **Versionamento do banco:** Flyway.
- **Validação:** Jakarta Bean Validation.
- **Documentação da API:** Springdoc OpenAPI / Swagger.
- **Criptografia de senhas:** BCrypt.
- **Padronização de código:** Google Java Format com Spotless.
- **Gerenciador de dependências:** Maven.

## 2. Regras gerais do banco de dados

### RN01 — Identificação das entidades

- Todas as tabelas devem possuir uma chave primária (`PRIMARY KEY`).
- Por padrão, as chaves primárias devem utilizar identificadores numéricos do tipo `INT`, gerados automaticamente.
- A tabela `usuario` é uma exceção: sua chave primária deve utilizar `UUID`.
- As chaves estrangeiras devem utilizar o mesmo tipo de dado da chave primária referenciada.
- Portanto, relacionamentos com `usuario` devem utilizar `UUID`, enquanto relacionamentos com as demais entidades devem utilizar `INT`.

### RN02 — Integridade referencial

- Toda chave estrangeira deve referenciar uma chave primária existente.
- O banco de dados deve garantir a integridade dos relacionamentos.
- Restrições de unicidade devem ser utilizadas quando necessário para evitar registros duplicados.
- Regras de integridade devem ser aplicadas no banco de dados e, quando pertinente, também na camada de serviço.

### RN03 — Versionamento do banco

- Toda alteração estrutural no banco deve ser registrada por meio de uma migration Flyway.
- Migrations já executadas não devem ser modificadas.
- Alterações posteriores devem gerar novas migrations.
- O Hibernate deve utilizar `ddl-auto: validate`, evitando que a aplicação altere automaticamente a estrutura do banco.

## 3. Regras relacionadas aos usuários

### RN04 — Identificação dos usuários

- Cada usuário deve possuir um identificador UUID único.
- Cada usuário deve possuir um endereço de e-mail único.
- Os dados pessoais devem ser armazenados conforme os campos definidos para a entidade.

### RN05 — Classificação dos usuários

- A plataforma possui dois tipos de usuários: comuns e administradores.
- O campo `is_admin` determina o tipo de usuário.
- Quando `is_admin = FALSE`, o usuário é considerado comum.
- Quando `is_admin = TRUE`, o usuário é considerado administrador.
- Novos usuários devem ser cadastrados como usuários comuns por padrão.
- A criação de um usuário não deve permitir que ele se torne administrador simplesmente enviando `is_admin = TRUE` na requisição pública de cadastro.

### RN06 — Segurança das senhas

- As senhas nunca devem ser armazenadas em texto puro.
- Toda senha deve ser criptografada utilizando BCrypt antes de ser persistida.
- As senhas não devem ser retornadas nas respostas da API.
- A atualização dos dados cadastrais não deve alterar a senha quando ela não fizer parte da operação.

### RN07 — Dados de localização

- O cadastro do usuário deve contemplar os campos `cep`, `estado` e `cidade`.
- O preenchimento desses campos pode utilizar a integração frontend com a API ViaCEP.
- O mapeamento dos dados deve seguir:
  - `cep`: CEP retornado pela API.
  - `estado`: campo `uf` retornado pela API.
  - `cidade`: campo `localidade` retornado pela API.
- Não é necessário armazenar logradouro, bairro ou complemento, pois esses dados não fazem parte dos requisitos atuais.

## 4. Regras relacionadas às datas

### RN08 — Armazenamento de datas

- Deve ser utilizado o tipo `DATE` do PostgreSQL quando a informação representar somente uma data, sem necessidade de horário.
- O tipo de dado correspondente no Java deve ser `LocalDate`.
- Campos de data e hora somente devem ser utilizados quando houver necessidade funcional de registrar o horário exato de uma ocorrência.
- O campo de criação do usuário deve ser denominado `criado_em`, utilizando `DATE`.
- A data de criação deve ser preenchida automaticamente quando o usuário for cadastrado.

## 5. Regras de atividade e dias ativos

### RN09 — Definição de dia ativo

Um dia será considerado ativo quando o usuário realizar pelo menos uma das seguintes ações:

1. Concluir uma missão.
2. Registrar uma atividade física.
3. Registrar o consumo de água.
4. Concluir uma sessão de meditação.
5. Registrar uma atividade de autocuidado.
6. Registrar progresso em um desafio.

O simples acesso ao sistema, navegação entre páginas ou visualização de conteúdos não será considerado atividade válida.

### RN10 — Registro diário de atividade

- Cada usuário poderá possuir somente um registro de dia ativo por data.
- Os registros devem ser armazenados na tabela `usuario_dia_atividade`.
- A tabela deve possuir:
  - `id`: identificador numérico INT gerado automaticamente.
  - `usuario_id`: identificador UUID do usuário.
  - `data_atividade`: data em que ocorreu a atividade.
- Deve existir uma restrição de unicidade composta por `usuario_id` e `data_atividade`.
- A relação com a tabela `usuario` deve utilizar uma chave estrangeira UUID.

### RN11 — Registro automático de dia ativo

Quando o usuário realizar uma atividade válida:

1. O sistema deve identificar o usuário responsável pela ação.
2. Deve obter a data atual conforme o fuso horário configurado para o sistema.
3. Deve verificar se já existe um registro de atividade para aquele usuário naquela data.
4. Caso não exista, deve criar o registro.
5. Caso já exista, deve manter o registro existente, sem criar duplicidade.

A operação deve ser segura contra requisições simultâneas, utilizando a restrição de unicidade no banco de dados como proteção adicional.

### RN12 — Cálculo de sequência de dias ativos

O sistema deve considerar três indicadores:

- **Sequência atual:** quantidade de dias ativos consecutivos até a data atual ou até o dia anterior.
- **Maior sequência:** maior quantidade de dias ativos consecutivos já alcançada pelo usuário.
- **Total de dias ativos:** quantidade total de datas distintas registradas como ativas.

Regras para a sequência atual:

- A sequência permanece válida quando a última atividade ocorreu hoje.
- A sequência também permanece válida quando a última atividade ocorreu ontem.
- Caso o usuário passe um dia inteiro sem realizar uma atividade válida, a sequência atual é interrompida.
- O histórico de dias ativos deve ser preservado, mesmo quando a sequência atual for interrompida.

### RN13 — Fuso horário

- O cálculo dos dias ativos deve utilizar um fuso horário definido para a aplicação.
- A data considerada deve ser consistente entre as operações do backend.
- Não devem ser utilizadas datas obtidas diretamente de diferentes fusos horários sem padronização.
- A implementação deve evitar que diferenças de horário entre servidor, banco de dados e usuário provoquem registros no dia incorreto.

## 6. Padrão dos CRUDs

### RN14 — Operações obrigatórias

Todos os módulos que possuírem operações CRUD devem disponibilizar, conforme aplicável, os seguintes endpoints:

| Método HTTP | Operação               | Finalidade                                    |
| ----------- | ---------------------- | --------------------------------------------- |
| POST        | Criar                  | Cadastrar um novo registro.                   |
| GET         | Listar todos           | Consultar os registros existentes.            |
| GET         | Buscar por ID          | Consultar um registro específico.             |
| PUT         | Atualizar              | Substituir os dados editáveis de um registro. |
| PATCH       | Atualizar parcialmente | Modificar somente os campos enviados.         |
| DELETE      | Excluir                | Remover um registro.                          |

### RN15 — Diferença entre PUT e PATCH

- `PUT` deve representar a atualização completa dos campos editáveis do recurso.
- `PATCH` deve permitir a atualização parcial do recurso.
- No PATCH, campos omitidos devem manter seus valores atuais.
- Campos explicitamente enviados como `null` poderão ser limpos quando forem opcionais.
- Campos obrigatórios não poderão ser definidos como `null` ou valores inválidos.
- A atualização não deve modificar campos que não fazem parte da requisição.

### RN16 — Validação das requisições

- Os dados recebidos devem ser validados antes de serem persistidos.
- Devem ser utilizadas as anotações de validação do Jakarta Bean Validation quando aplicáveis.
- Campos obrigatórios não podem ser nulos ou vazios.
- Os limites de tamanho devem respeitar as definições das colunas do banco.
- E-mails devem possuir formato válido.
- Identificadores inválidos ou inexistentes devem receber tratamento adequado.

### RN17 — DTOs

- As requisições e respostas da API devem utilizar DTOs.
- As entidades JPA não devem ser expostas diretamente nos endpoints.
- DTOs de criação devem conter somente os campos necessários para cadastrar o recurso.
- DTOs de atualização devem contemplar os campos editáveis.
- DTOs de atualização parcial devem distinguir campos omitidos de campos enviados explicitamente como `null`, quando essa distinção for necessária.
- Dados sensíveis, como senhas, nunca devem aparecer nos DTOs de resposta.

### RN18 — Tratamento de exceções

A API deve possuir tratamento centralizado de exceções.

Devem ser tratados, pelo menos:

- Recurso não encontrado: HTTP 404.
- Dados inválidos: HTTP 400.
- Conflito ou duplicidade: HTTP 409.
- Criação realizada: HTTP 201.
- Consulta e atualização realizadas: HTTP 200.
- Exclusão realizada: HTTP 204.

As mensagens de erro devem ser claras e não devem expor informações internas da aplicação.

## 7. Organização da arquitetura

### RN19 — Separação de responsabilidades

O backend deve seguir a separação de responsabilidades entre as camadas:

| Camada     | Responsabilidade                                      |
| ---------- | ----------------------------------------------------- |
| Model      | Representar as entidades persistidas no banco.        |
| Repository | Realizar operações de persistência e consultas.       |
| DTO        | Definir os dados recebidos e retornados pela API.     |
| Service    | Implementar regras de negócio e coordenar operações.  |
| Controller | Receber requisições HTTP e retornar respostas.        |
| Exception  | Centralizar exceções específicas da aplicação.        |
| Config     | Centralizar configurações e componentes da aplicação. |

### RN20 — Regras de negócio na camada Service

- As regras de negócio devem ser implementadas preferencialmente na camada Service.
- Os Controllers devem se concentrar no recebimento das requisições e na devolução das respostas.
- Os Repositories devem ser responsáveis pelo acesso aos dados.
- Operações que envolvam múltiplas alterações relacionadas devem utilizar transações quando necessário.
- A validação deve ocorrer tanto na entrada dos dados quanto nas regras de negócio pertinentes.

## 8. Documentação da API

### RN21 — Swagger / OpenAPI

- Os endpoints devem ser documentados utilizando Swagger/OpenAPI.
- Cada Controller deve possuir uma identificação e descrição do módulo.
- Cada operação deve apresentar resumo e descrição.
- Os parâmetros devem ser documentados.
- As requisições devem possuir exemplos de preenchimento.
- As respostas devem apresentar os códigos HTTP possíveis.
- Os DTOs devem possuir descrições e exemplos de seus campos.
- A documentação deve refletir o comportamento real da API.

## 9. Segurança e configuração

### RN22 — Credenciais e variáveis de ambiente

- Credenciais de acesso ao banco de dados não devem ser inseridas diretamente nos arquivos versionados.
- As informações de conexão devem ser fornecidas por variáveis de ambiente:
  - `DB_URL`
  - `DB_USERNAME`
  - `DB_PASSWORD`
- Arquivos `.env` não devem ser enviados ao repositório.
- O acesso ao banco deve utilizar conexão segura.
- A implementação de autenticação e autorização com Spring Security e JWT será realizada em etapa própria.

---

## 10. Diretriz de desenvolvimento

A implementação dos módulos deve ocorrer gradualmente, seguindo o mesmo padrão arquitetural.

Cada módulo deverá passar por:

1. Criação ou atualização da migration Flyway.
2. Implementação da entidade.
3. Implementação do Repository.
4. Criação dos DTOs.
5. Implementação das regras de negócio no Service.
6. Implementação dos endpoints no Controller.
7. Documentação no Swagger.
8. Testes das operações e validações.
9. Execução do build Maven para verificar a integridade do projeto.

**Regra geral:** nenhuma funcionalidade deve comprometer a integridade dos dados, a segurança das informações ou as regras de negócio estabelecidas para a plataforma DARIO.
