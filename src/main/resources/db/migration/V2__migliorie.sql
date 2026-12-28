-- V2: migliorie backend (sicurezza, punti, premi, gamification).
-- Aggiunge colonne alle tabelle esistenti e crea le nuove tabelle.

ALTER TABLE [dbo].[Utente] ADD
    [ruolo] NVARCHAR(20) NOT NULL CONSTRAINT [df_utente_ruolo] DEFAULT ('USER'),
    [email_verificata] BIT NOT NULL CONSTRAINT [df_utente_email_verificata] DEFAULT (0),
    [tentativi_falliti] INT NOT NULL CONSTRAINT [df_utente_tentativi] DEFAULT (0),
    [bloccato_fino_a] DATETIME2 NULL,
    [punti_totali_guadagnati] INT NOT NULL CONSTRAINT [df_utente_punti_totali] DEFAULT (0),
    [streak_giorni] INT NOT NULL CONSTRAINT [df_utente_streak] DEFAULT (0),
    [ultimo_rilevamento] DATE NULL,
    [codice_invito] NVARCHAR(32) NULL,
    [invitato_da] NVARCHAR(100) NULL,
    [team_id] BIGINT NULL,
    [nome_team] NVARCHAR(100) NULL,
    [feed_opt_in] BIT NOT NULL CONSTRAINT [df_utente_feed_opt_in] DEFAULT (0),
    [version] BIGINT NOT NULL CONSTRAINT [df_utente_version] DEFAULT (0);
CREATE UNIQUE INDEX [uq_utente_codice_invito] ON [dbo].[Utente] ([codice_invito])
    WHERE [codice_invito] IS NOT NULL;

ALTER TABLE [dbo].[premio] ADD
    [categoria] NVARCHAR(100) NULL,
    [url_immagine] NVARCHAR(500) NULL,
    [partner] NVARCHAR(150) NULL,
    [valido_da] DATETIME2 NULL,
    [valido_a] DATETIME2 NULL,
    [version] BIGINT NOT NULL CONSTRAINT [df_premio_version] DEFAULT (0);

ALTER TABLE [dbo].[riscatto] ADD
    [codice] NVARCHAR(32) NULL,
    [scadenza_ritiro] DATETIME2 NULL;
CREATE UNIQUE INDEX [uq_riscatto_codice] ON [dbo].[riscatto] ([codice])
    WHERE [codice] IS NOT NULL;

CREATE TABLE [dbo].[refresh_token] (
    [id] BIGINT IDENTITY(1,1) NOT NULL PRIMARY KEY,
    [user_id] BIGINT NOT NULL,
    [token_hash] NVARCHAR(128) NOT NULL,
    [scadenza] DATETIME2 NOT NULL,
    [revocato] BIT NOT NULL CONSTRAINT [df_refresh_revocato] DEFAULT (0),
    [creato_il] DATETIME2 NOT NULL,
    CONSTRAINT [uq_refresh_token_hash] UNIQUE ([token_hash]),
    CONSTRAINT [fk_refresh_token_utente] FOREIGN KEY ([user_id]) REFERENCES [dbo].[Utente] ([id])
);

CREATE TABLE [dbo].[token_revocato] (
    [id] BIGINT IDENTITY(1,1) NOT NULL PRIMARY KEY,
    [jti] NVARCHAR(100) NOT NULL,
    [scadenza] DATETIME2 NOT NULL,
    CONSTRAINT [uq_token_revocato_jti] UNIQUE ([jti])
);

CREATE TABLE [dbo].[token_azione] (
    [id] BIGINT IDENTITY(1,1) NOT NULL PRIMARY KEY,
    [user_id] BIGINT NOT NULL,
    [token_hash] NVARCHAR(128) NOT NULL,
    [tipo] NVARCHAR(30) NOT NULL,
    [scadenza] DATETIME2 NOT NULL,
    [usato] BIT NOT NULL CONSTRAINT [df_token_azione_usato] DEFAULT (0),
    [creato_il] DATETIME2 NOT NULL,
    CONSTRAINT [uq_token_azione_hash] UNIQUE ([token_hash]),
    CONSTRAINT [fk_token_azione_utente] FOREIGN KEY ([user_id]) REFERENCES [dbo].[Utente] ([id])
);

CREATE TABLE [dbo].[audit_log] (
    [id] BIGINT IDENTITY(1,1) NOT NULL PRIMARY KEY,
    [username] NVARCHAR(100) NULL,
    [azione] NVARCHAR(50) NOT NULL,
    [dettaglio] NVARCHAR(1000) NULL,
    [timestamp] DATETIME2 NOT NULL
);

CREATE TABLE [dbo].[movimento_punti] (
    [id] BIGINT IDENTITY(1,1) NOT NULL PRIMARY KEY,
    [user_id] BIGINT NOT NULL,
    [tipo] NVARCHAR(30) NOT NULL,
    [punti] INT NOT NULL,
    [descrizione] NVARCHAR(500) NULL,
    [timestamp] DATETIME2 NOT NULL,
    [scadenza_punti] DATETIME2 NULL,
    [scadenza_processata] BIT NOT NULL CONSTRAINT [df_movimento_scadenza_processata] DEFAULT (0),
    [avviso_scadenza_inviato] BIT NOT NULL CONSTRAINT [df_movimento_avviso] DEFAULT (0),
    CONSTRAINT [fk_movimento_utente] FOREIGN KEY ([user_id]) REFERENCES [dbo].[Utente] ([id])
);
CREATE INDEX [ix_movimento_utente_timestamp] ON [dbo].[movimento_punti] ([user_id], [timestamp]);

CREATE TABLE [dbo].[badge] (
    [id] BIGINT IDENTITY(1,1) NOT NULL PRIMARY KEY,
    [codice] NVARCHAR(50) NOT NULL,
    [nome] NVARCHAR(150) NOT NULL,
    [descrizione] NVARCHAR(500) NULL,
    [icona] NVARCHAR(100) NULL,
    [soglia] INT NOT NULL CONSTRAINT [df_badge_soglia] DEFAULT (0),
    CONSTRAINT [uq_badge_codice] UNIQUE ([codice])
);

CREATE TABLE [dbo].[utente_badge] (
    [id] BIGINT IDENTITY(1,1) NOT NULL PRIMARY KEY,
    [user_id] BIGINT NOT NULL,
    [badge_id] BIGINT NOT NULL,
    [ottenuto_il] DATETIME2 NOT NULL,
    CONSTRAINT [uq_utente_badge] UNIQUE ([user_id], [badge_id]),
    CONSTRAINT [fk_utente_badge_utente] FOREIGN KEY ([user_id]) REFERENCES [dbo].[Utente] ([id]),
    CONSTRAINT [fk_utente_badge_badge] FOREIGN KEY ([badge_id]) REFERENCES [dbo].[badge] ([id])
);

CREATE TABLE [dbo].[sfida] (
    [id] BIGINT IDENTITY(1,1) NOT NULL PRIMARY KEY,
    [nome] NVARCHAR(150) NOT NULL,
    [descrizione] NVARCHAR(500) NULL,
    [obiettivo_punti] INT NOT NULL,
    [creata_da] NVARCHAR(100) NULL,
    [scadenza] DATE NULL,
    [creata_il] DATETIME2 NOT NULL
);

CREATE TABLE [dbo].[partecipazione_sfida] (
    [id] BIGINT IDENTITY(1,1) NOT NULL PRIMARY KEY,
    [sfida_id] BIGINT NOT NULL,
    [user_id] BIGINT NOT NULL,
    [iscritto_il] DATETIME2 NOT NULL,
    CONSTRAINT [uq_partecipazione] UNIQUE ([sfida_id], [user_id]),
    CONSTRAINT [fk_partecipazione_sfida] FOREIGN KEY ([sfida_id]) REFERENCES [dbo].[sfida] ([id]),
    CONSTRAINT [fk_partecipazione_utente] FOREIGN KEY ([user_id]) REFERENCES [dbo].[Utente] ([id])
);

CREATE TABLE [dbo].[feed_evento] (
    [id] BIGINT IDENTITY(1,1) NOT NULL PRIMARY KEY,
    [user_id] BIGINT NOT NULL,
    [tipo] NVARCHAR(30) NOT NULL,
    [messaggio] NVARCHAR(500) NOT NULL,
    [timestamp] DATETIME2 NOT NULL,
    CONSTRAINT [fk_feed_utente] FOREIGN KEY ([user_id]) REFERENCES [dbo].[Utente] ([id])
);

CREATE TABLE [dbo].[quiz_risposta] (
    [id] BIGINT IDENTITY(1,1) NOT NULL PRIMARY KEY,
    [user_id] BIGINT NOT NULL,
    [domanda_id] BIGINT NOT NULL,
    [corretta] BIT NOT NULL,
    [data] DATE NOT NULL,
    [timestamp] DATETIME2 NOT NULL,
    CONSTRAINT [uq_quiz_risposta_giorno] UNIQUE ([user_id], [data]),
    CONSTRAINT [fk_quiz_utente] FOREIGN KEY ([user_id]) REFERENCES [dbo].[Utente] ([id])
);

CREATE TABLE [dbo].[evento] (
    [id] BIGINT IDENTITY(1,1) NOT NULL PRIMARY KEY,
    [nome] NVARCHAR(150) NOT NULL,
    [descrizione] NVARCHAR(500) NULL,
    [inizio] DATETIME2 NOT NULL,
    [fine] DATETIME2 NOT NULL,
    [moltiplicatore] FLOAT NOT NULL CONSTRAINT [df_evento_moltiplicatore] DEFAULT (1.0),
    [attivo] BIT NOT NULL CONSTRAINT [df_evento_attivo] DEFAULT (1)
);

CREATE TABLE [dbo].[causa_donazione] (
    [id] BIGINT IDENTITY(1,1) NOT NULL PRIMARY KEY,
    [nome] NVARCHAR(150) NOT NULL,
    [descrizione] NVARCHAR(500) NULL,
    [attiva] BIT NOT NULL CONSTRAINT [df_causa_attiva] DEFAULT (1),
    [punti_donati_totali] BIGINT NOT NULL CONSTRAINT [df_causa_punti] DEFAULT (0)
);
