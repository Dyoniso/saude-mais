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

-- Mantido por compatibilidade retroativa (nao utilizado no fluxo principal).
CREATE TABLE IF NOT EXISTS tratamento (
    id_tratamento SERIAL       PRIMARY KEY,
    tipo_doenca   VARCHAR(200) NOT NULL,
    data_inicio   DATE         NOT NULL,
    data_fim      DATE         NOT NULL,
    id_paciente   INT          NOT NULL
        REFERENCES paciente(id_paciente) ON DELETE CASCADE
);

-- Medicamento cadastrado pelo paciente.
-- frequencia_unidade: DIARIA | SEMANAL | MENSAL
-- frequencia_intervalo: a cada N unidades (ex: 2 = a cada 2 dias)
-- especialidade: indicacao medica (ex: Cardiologista, Oftalmologista)
CREATE TABLE IF NOT EXISTS medicacao (
    id_medicacao         SERIAL       PRIMARY KEY,
    nome_remedio         VARCHAR(200) NOT NULL,
    dosagem              VARCHAR(100) NOT NULL,
    especialidade        VARCHAR(200),
    frequencia_unidade   VARCHAR(10)  NOT NULL DEFAULT 'DIARIA',
    frequencia_intervalo INT          NOT NULL DEFAULT 1,
    data_inicio          DATE         NOT NULL DEFAULT CURRENT_DATE,
    id_paciente          INT REFERENCES paciente(id_paciente) ON DELETE CASCADE,
    id_tratamento        INT REFERENCES tratamento(id_tratamento) ON DELETE CASCADE
);

-- Horarios de uso de cada medicacao (relacao 1:N).
CREATE TABLE IF NOT EXISTS horario_medicacao (
    id_horario   SERIAL PRIMARY KEY,
    id_medicacao INT    NOT NULL
        REFERENCES medicacao(id_medicacao) ON DELETE CASCADE,
    horario      TIME   NOT NULL
);

-- Heranca de Lembrete mapeada com single-table inheritance.
-- tipo_lembrete discrimina: MEDICACAO | TRATAMENTO | CONSULTA
CREATE TABLE IF NOT EXISTS lembrete (
    id_lembrete   SERIAL      PRIMARY KEY,
    tipo_lembrete VARCHAR(20)  NOT NULL,
    data_hora     TIMESTAMP    NOT NULL,
    status        VARCHAR(20)  NOT NULL DEFAULT 'PENDENTE',
    -- LembreteMedicacao
    id_medicacao  INT
        REFERENCES medicacao(id_medicacao) ON DELETE CASCADE,
    -- Lembretes vinculados a um tratamento (retrocompatibilidade)
    id_tratamento INT
        REFERENCES tratamento(id_tratamento) ON DELETE CASCADE,
    -- LembreteConsulta
    especialidade VARCHAR(200),
    nome_medico   VARCHAR(200),
    -- Lembretes avulsos do paciente
    id_paciente   INT
        REFERENCES paciente(id_paciente) ON DELETE CASCADE
);
