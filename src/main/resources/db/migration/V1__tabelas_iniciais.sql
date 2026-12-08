-- Etapa 6: esquema inicial do Palavra Culpada.
-- Uma migration por mudança de esquema. Depois de aplicada, o arquivo não é editado:
-- qualquer correção vira V2, V3, ...

CREATE TABLE usuarios (
    id           BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    nome_usuario VARCHAR(20) NOT NULL,
    senha_hash   VARCHAR(72) NOT NULL,
    criado_em    TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT usuarios_nome_unico UNIQUE (nome_usuario),
    -- login sempre em minúsculas, sem espaço: 3 a 20 caracteres de a-z, 0-9 e _
    CONSTRAINT usuarios_nome_formato CHECK (nome_usuario ~ '^[a-z0-9_]{3,20}$')
);

CREATE TABLE fases (
    numero    SMALLINT PRIMARY KEY,
    ato       SMALLINT,
    titulo    VARCHAR(120) NOT NULL,
    narrativa TEXT NOT NULL,
    -- fase 0 é o tutorial; as fases 1-100 se dividem em 4 atos de 25
    CONSTRAINT fases_numero_valido CHECK (numero BETWEEN 0 AND 100),
    CONSTRAINT fases_ato_valido CHECK (ato BETWEEN 1 AND 4),
    CONSTRAINT fases_ato_coerente CHECK ((numero = 0) = (ato IS NULL))
);

CREATE TABLE pistas (
    fase_numero SMALLINT NOT NULL REFERENCES fases (numero) ON DELETE CASCADE,
    ordem       SMALLINT NOT NULL,
    texto       VARCHAR(240) NOT NULL,
    palavra     VARCHAR(5) NOT NULL,
    PRIMARY KEY (fase_numero, ordem),
    CONSTRAINT pistas_ordem_valida CHECK (ordem BETWEEN 1 AND 4),
    -- a resposta é guardada como aparece na revelação: maiúsculas, com acento
    CONSTRAINT pistas_palavra_formato CHECK (palavra ~ '^[A-ZÁÀÂÃÉÊÍÓÔÕÚÜÇ]{5}$'),
    CONSTRAINT pistas_palavra_unica_na_fase UNIQUE (fase_numero, palavra)
);

CREATE TABLE progresso (
    usuario_id        BIGINT NOT NULL REFERENCES usuarios (id) ON DELETE CASCADE,
    fase_numero       SMALLINT NOT NULL REFERENCES fases (numero) ON DELETE CASCADE,
    modo              VARCHAR(7) NOT NULL,
    tentativas_usadas SMALLINT NOT NULL,
    concluido_em      TIMESTAMPTZ NOT NULL DEFAULT now(),
    PRIMARY KEY (usuario_id, fase_numero, modo),
    CONSTRAINT progresso_modo_valido CHECK (modo IN ('FACIL', 'MEDIO', 'DIFICIL')),
    CONSTRAINT progresso_tentativas CHECK (tentativas_usadas BETWEEN 1 AND 9)
);
