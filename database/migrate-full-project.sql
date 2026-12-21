USE gymflow_db;

CREATE TABLE IF NOT EXISTS abonnements (
  id INT AUTO_INCREMENT PRIMARY KEY,
  nom VARCHAR(40) NOT NULL UNIQUE,
  duree_mois INT NOT NULL,
  prix DECIMAL(10,2) NULL,
  actif BOOLEAN NOT NULL DEFAULT TRUE
) ENGINE=InnoDB;

INSERT INTO abonnements(nom, duree_mois, prix, actif) VALUES
  ('Mensuel', 1, NULL, TRUE),
  ('Trimestriel', 3, NULL, TRUE),
  ('Annuel', 12, NULL, TRUE)
ON DUPLICATE KEY UPDATE duree_mois = VALUES(duree_mois), actif = VALUES(actif);

ALTER TABLE membres
  ADD COLUMN sexe ENUM('Femme','Homme') NULL,
  ADD COLUMN abonnement_id INT NULL;

UPDATE membres SET abonnement_id = (SELECT id FROM abonnements WHERE nom = 'Mensuel')
WHERE abonnement_id IS NULL;

ALTER TABLE membres
  ADD CONSTRAINT fk_membre_abonnement FOREIGN KEY (abonnement_id)
  REFERENCES abonnements(id) ON DELETE SET NULL;
