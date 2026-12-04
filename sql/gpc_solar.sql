-- =============================================================
-- GPC Solar : création de la base MySQL et jeu de données de test
-- Exécution : mysql -u root -p < sql/gpc_solar.sql
-- Données d'exemple : personnes, prix et stocks inventés.
-- =============================================================

DROP DATABASE IF EXISTS gpc_solar;
CREATE DATABASE gpc_solar CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE gpc_solar;

-- Utilisateur de l'application (droits limités à cette base)
CREATE USER IF NOT EXISTS 'gpc'@'localhost' IDENTIFIED BY 'gpc123';
GRANT SELECT, INSERT, UPDATE, DELETE ON gpc_solar.* TO 'gpc'@'localhost';
FLUSH PRIVILEGES;

CREATE TABLE client (
  id            BIGINT AUTO_INCREMENT PRIMARY KEY,
  prenom        VARCHAR(60)  NOT NULL,
  nom           VARCHAR(60)  NOT NULL,
  email         VARCHAR(120) NOT NULL UNIQUE,
  telephone     VARCHAR(20)  NOT NULL,
  ville         VARCHAR(60)  NOT NULL,
  date_creation DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

CREATE TABLE composant (
  id            BIGINT AUTO_INCREMENT PRIMARY KEY,
  sku           VARCHAR(20)   NOT NULL UNIQUE,
  designation   VARCHAR(120)  NOT NULL,
  marque        VARCHAR(80)   NOT NULL,
  categorie     VARCHAR(20)   NOT NULL,
  entrepot      VARCHAR(2)    NOT NULL,
  prix_unitaire DECIMAL(10,2) NOT NULL,
  stock         INT           NOT NULL,
  stock_minimum INT           NOT NULL,
  CONSTRAINT chk_composant_prix  CHECK (prix_unitaire > 0),
  CONSTRAINT chk_composant_stock CHECK (stock >= 0 AND stock_minimum >= 0),
  CONSTRAINT chk_composant_entrepot CHECK (entrepot IN ('W1','W2'))
) ENGINE=InnoDB;

CREATE TABLE projet (
  id                  BIGINT AUTO_INCREMENT PRIMARY KEY,
  reference           VARCHAR(20)   NOT NULL UNIQUE,
  client_id           BIGINT        NOT NULL,
  adresse             VARCHAR(160)  NOT NULL,
  consommation_kwh    DECIMAL(10,1) NOT NULL,
  surface_toit_m2     DECIMAL(8,1)  NOT NULL,
  phase               VARCHAR(4)    NOT NULL,
  financement         VARCHAR(10)   NOT NULL,
  statut              VARCHAR(15)   NOT NULL DEFAULT 'DEMANDE',
  puissance_kwc       DECIMAL(6,2)  NULL,
  montant_ttc         DECIMAL(12,2) NULL,
  net_a_payer         DECIMAL(12,2) NULL,
  retour_ans          DECIMAL(5,1)  NULL,
  date_creation       DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
  date_devis          DATETIME      NULL,
  CONSTRAINT fk_projet_client FOREIGN KEY (client_id) REFERENCES client(id) ON DELETE RESTRICT,
  CONSTRAINT chk_projet_conso   CHECK (consommation_kwh > 0),
  CONSTRAINT chk_projet_surface CHECK (surface_toit_m2 > 0),
  CONSTRAINT chk_projet_phase   CHECK (phase IN ('MONO','TRI')),
  CONSTRAINT chk_projet_fin     CHECK (financement IN ('COMPTANT','CREDIT','PROSOL')),
  CONSTRAINT chk_projet_statut  CHECK (statut IN ('DEMANDE','DEVIS','ACCEPTE','INSTALLE','ANNULE'))
) ENGINE=InnoDB;

-- ---------- Jeu de données de test ----------
INSERT INTO client (prenom, nom, email, telephone, ville) VALUES
  ('Slim', 'Mkaouar', 'slim.mkaouar@example.tn', '22 145 301', 'Skhira'),
  ('Ali', 'Zribi', 'ali.zribi@example.tn', '98 220 417', 'Jebeniana'),
  ('Emna', 'Hamdi', 'emna.hamdi@example.tn', '55 318 902', 'Sfax'),
  ('Mohamed', 'Ben Salah', 'mohamed.bensalah@example.tn', '20 664 118', 'Sakiet Ezzit'),
  ('Rania', 'Kammoun', 'rania.kammoun@example.tn', '24 901 556', 'Thyna'),
  ('Hichem', 'Turki', 'hichem.turki@example.tn', '97 402 733', 'El Ain');

INSERT INTO composant (sku, designation, marque, categorie, entrepot, prix_unitaire, stock, stock_minimum) VALUES
  ('PV-450', 'Panneau photovoltaïque 450 W', 'JinkoSolar Tiger Neo', 'panneau', 'W1', 330, 120, 40),
  ('PV-550', 'Panneau photovoltaïque 550 W', 'JA Solar', 'panneau', 'W1', 400, 46, 20),
  ('BAL-25', 'Lest en béton 25 kg', 'Local', 'structure', 'W1', 9, 300, 80),
  ('RAIL-2M', 'Rail aluminium 2 m', 'Local', 'structure', 'W1', 38, 100, 30),
  ('RAIL-1M', 'Rail aluminium 1 m', 'Local', 'structure', 'W1', 20, 300, 80),
  ('CLAMP-AL', 'Pince de fixation aluminium', 'Local', 'structure', 'W1', 3.5, 400, 100),
  ('INV-3.6', 'Onduleur monophasé 3,6 kW', 'SolaX X1-Boost 3.6K', 'onduleur', 'W2', 1900, 15, 5),
  ('INV-5.0', 'Onduleur monophasé 5 kW', 'SolaX X1-Boost 5.0K', 'onduleur', 'W2', 2500, 8, 3),
  ('INV-T6', 'Onduleur triphasé 6 kW', 'SolaX X3-Boost 6K', 'onduleur', 'W2', 3400, 6, 2),
  ('INV-T10', 'Onduleur triphasé 10 kW', 'SolaX X3-Boost 10K', 'onduleur', 'W2', 4600, 1, 2),
  ('BRK-DC-16', 'Disjoncteur DC 2P 16 A 1000 V', 'Schneider Electric', 'disjoncteur', 'W2', 85, 80, 25),
  ('BRK-AC-20', 'Disjoncteur AC 2P 20 A courbe C', 'Legrand', 'disjoncteur', 'W2', 28, 80, 25),
  ('BRK-AC-32', 'Disjoncteur AC 2P 32 A courbe C', 'Legrand', 'disjoncteur', 'W2', 35, 40, 15),
  ('BRK-AC4-16', 'Disjoncteur AC 4P 16 A courbe C', 'Legrand', 'disjoncteur', 'W2', 95, 30, 10),
  ('BRK-AC4-20', 'Disjoncteur AC 4P 20 A courbe C', 'Legrand', 'disjoncteur', 'W2', 105, 8, 10),
  ('BOX-BRK', 'Coffret disjoncteurs IP65', 'Legrand', 'coffret', 'W2', 45, 100, 30),
  ('BOX-INV', 'Coffret onduleur IP65', 'Legrand', 'coffret', 'W2', 70, 50, 15),
  ('CAB-MC4-M', 'Câble solaire 4 mm² MC4 mâle', 'Stäubli', 'cable', 'W2', 14, 200, 60),
  ('CAB-MC4-F', 'Câble solaire 4 mm² MC4 femelle', 'Stäubli', 'cable', 'W2', 14, 200, 60),
  ('CAB-EARTH-6', 'Câble de terre 6 mm² vert-jaune, 10 m', 'Local', 'cable', 'W2', 22, 60, 20),
  ('TIE-CAB', 'Colliers de serrage, paquet de 100', 'Local', 'accessoire', 'W2', 6, 150, 40);

INSERT INTO projet (reference, client_id, adresse, consommation_kwh, surface_toit_m2, phase, financement, statut) VALUES
  ('GPC-2026-001', 1, 'Route de Tunis km 6, Sfax', 4800, 60, 'MONO', 'PROSOL', 'DEMANDE'),
  ('GPC-2026-002', 2, 'Rue Habib Bourguiba, Jebeniana', 7200, 80, 'MONO', 'COMPTANT', 'DEMANDE'),
  ('GPC-2026-003', 3, 'Avenue Majida Boulila, Sfax', 14500, 120, 'TRI', 'CREDIT', 'DEMANDE'),
  ('GPC-2026-004', 4, 'Route de Gremda km 4, Sfax', 3900, 45, 'MONO', 'PROSOL', 'DEMANDE'),
  ('GPC-2026-005', 5, 'Cité El Habib, Thyna', 9800, 95, 'TRI', 'COMPTANT', 'DEMANDE');
