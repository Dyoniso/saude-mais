-- =============================================================
-- SAUDE+ — Estrutura do banco de dados PostgreSQL
-- Execucao: psql -d saudeplus -f schema.sql
-- (Crie o banco antes: createdb saudeplus)
-- =============================================================

CREATE TABLE IF NOT EXISTS paciente (
    id_paciente SERIAL       PRIMARY KEY,
    nome        VARCHAR(200) NOT NULL,
    cpf         VARCHAR(14)  UNIQUE NOT NULL,
    senha       VARCHAR(255) NOT NULL
);

CREATE TABLE IF NOT EXISTS tratamento (
    id_tratamento SERIAL       PRIMARY KEY,
    tipo_doenca   VARCHAR(200) NOT NULL,
    data_inicio   DATE         NOT NULL,
    data_fim      DATE         NOT NULL,
    id_paciente   INT          NOT NULL
        REFERENCES paciente(id_paciente) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS medicacao (
    id_medicacao  SERIAL       PRIMARY KEY,
    nome_remedio  VARCHAR(200) NOT NULL,
    dosagem       VARCHAR(100) NOT NULL,
    data_hora_uso TIMESTAMP    NOT NULL,
    id_tratamento INT
        REFERENCES tratamento(id_tratamento) ON DELETE CASCADE
);

-- Herança de Lembrete mapeada com single-table inheritance.
-- tipo_lembrete discrimina: MEDICACAO | TRATAMENTO | CONSULTA
CREATE TABLE IF NOT EXISTS lembrete (
    id_lembrete   SERIAL      PRIMARY KEY,
    tipo_lembrete VARCHAR(20)  NOT NULL,
    data_hora     TIMESTAMP    NOT NULL,
    status        VARCHAR(20)  NOT NULL DEFAULT 'PENDENTE',
    -- LembreteMedicacao
    id_medicacao  INT
        REFERENCES medicacao(id_medicacao) ON DELETE CASCADE,
    -- lembretes vinculados a um tratamento
    id_tratamento INT
        REFERENCES tratamento(id_tratamento) ON DELETE CASCADE,
    -- LembreteConsulta
    especialidade VARCHAR(200),
    nome_medico   VARCHAR(200),
    -- lembretes avulsos (sem tratamento)
    id_paciente   INT
        REFERENCES paciente(id_paciente) ON DELETE CASCADE
);
