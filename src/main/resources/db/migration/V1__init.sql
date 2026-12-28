-- V1: schema iniziale EcoCompanion (SQL Server).
-- Su un database gia' esistente Flyway parte da baseline (baseline-on-migrate)
-- e applica solo le migrazioni successive; su un database vuoto crea tutto qui.

CREATE TABLE [dbo].[Utente] (
    [id] BIGINT IDENTITY(1,1) NOT NULL PRIMARY KEY,
    [nome] NVARCHAR(255) NOT NULL,
    [cognome] NVARCHAR(255) NOT NULL,
    [data_nascita] DATE NOT NULL,
    [genere] NVARCHAR(255) NULL,
    [codice_fiscale] NVARCHAR(16) NOT NULL,
    [email] NVARCHAR(255) NOT NULL,
    [username] NVARCHAR(255) NOT NULL,
    [password_hash] NVARCHAR(255) NOT NULL,
    [data_registrazione] DATETIME2 NOT NULL,
    [ultimo_accesso] DATETIME2 NULL,
    [punti_ecologici] INT NOT NULL,
    [livello] INT NOT NULL,
    [url_avatar] NVARCHAR(255) NULL,
    CONSTRAINT [uq_utente_codice_fiscale] UNIQUE ([codice_fiscale]),
    CONSTRAINT [uq_utente_email] UNIQUE ([email]),
    CONSTRAINT [uq_utente_username] UNIQUE ([username])
);

CREATE TABLE [dbo].[pollution_data] (
    [id] BIGINT IDENTITY(1,1) NOT NULL PRIMARY KEY,
    [user_id] BIGINT NOT NULL,
    [timestamp] DATETIME2 NOT NULL,
    [co2_emissions] NUMERIC(38,0) NULL,
    [energy_consumption] NUMERIC(38,0) NULL,
    [waste_produced] NUMERIC(38,0) NULL,
    CONSTRAINT [fk_pollution_data_utente] FOREIGN KEY ([user_id]) REFERENCES [dbo].[Utente] ([id])
);

CREATE TABLE [dbo].[pollution_stats] (
    [id] BIGINT IDENTITY(1,1) NOT NULL PRIMARY KEY,
    [user_id] BIGINT NULL,
    [total_co2] NUMERIC(38,0) NULL,
    [total_energy] NUMERIC(38,0) NULL,
    [total_waste] NUMERIC(38,0) NULL,
    [average_co2] NUMERIC(38,0) NULL,
    [average_energy] NUMERIC(38,0) NULL,
    [average_waste] NUMERIC(38,0) NULL,
    CONSTRAINT [fk_pollution_stats_utente] FOREIGN KEY ([user_id]) REFERENCES [dbo].[Utente] ([id])
);

CREATE TABLE [dbo].[premio] (
    [id] BIGINT IDENTITY(1,1) NOT NULL PRIMARY KEY,
    [nome] NVARCHAR(255) NOT NULL,
    [descrizione] NVARCHAR(255) NULL,
    [costo_punti] INT NOT NULL,
    [disponibilita] INT NOT NULL,
    [attivo] BIT NOT NULL
);

CREATE TABLE [dbo].[riscatto] (
    [id] BIGINT IDENTITY(1,1) NOT NULL PRIMARY KEY,
    [user_id] BIGINT NOT NULL,
    [premio_id] BIGINT NOT NULL,
    [punti_spesi] INT NOT NULL,
    [timestamp] DATETIME2 NOT NULL,
    [stato] NVARCHAR(255) NOT NULL,
    CONSTRAINT [fk_riscatto_utente] FOREIGN KEY ([user_id]) REFERENCES [dbo].[Utente] ([id]),
    CONSTRAINT [fk_riscatto_premio] FOREIGN KEY ([premio_id]) REFERENCES [dbo].[premio] ([id])
);
