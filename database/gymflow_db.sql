CREATE DATABASE IF NOT EXISTS gymflow_db
  CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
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

CREATE TABLE IF NOT EXISTS membres (
  id INT AUTO_INCREMENT PRIMARY KEY,
  nom VARCHAR(80) NOT NULL,
  prenom VARCHAR(80) NOT NULL,
  email VARCHAR(150) NOT NULL UNIQUE,
  telephone VARCHAR(25),
  sexe ENUM('Femme','Homme') NULL,
  forfait ENUM('Starter','Performance','Elite') NOT NULL DEFAULT 'Starter',
  abonnement_id INT NULL,
  date_inscription DATE NOT NULL DEFAULT (CURRENT_DATE),
  statut ENUM('Actif','Suspendu') NOT NULL DEFAULT 'Actif',
  INDEX idx_membre_nom(nom, prenom),
  CONSTRAINT fk_membre_abonnement FOREIGN KEY (abonnement_id)
    REFERENCES abonnements(id) ON DELETE SET NULL
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS users (
  id INT AUTO_INCREMENT PRIMARY KEY,
  nom VARCHAR(100) NOT NULL,
  email VARCHAR(150) NOT NULL UNIQUE,
  password_hash VARCHAR(255) NOT NULL,
  user_role ENUM('ADMIN','CLIENT') NOT NULL DEFAULT 'ADMIN',
  membre_id INT NULL UNIQUE,
  CONSTRAINT fk_users_membre FOREIGN KEY (membre_id)
    REFERENCES membres(id) ON DELETE CASCADE,
  INDEX idx_user_role(user_role)
) ENGINE=InnoDB;

INSERT IGNORE INTO users(id, nom, email, password_hash, user_role) VALUES
  (1, 'GymFlow Manager', 'admin@gymflow.ma',
   '120000:Q2FtcHVzRmxvd1NhbHQwMQ==:NqlrfD6xzwN8WGQZ5DaE9NmviVJpuXjiuTCMXbthX/g=', 'ADMIN');

INSERT IGNORE INTO membres(id, nom, prenom, email, telephone, forfait,
                           abonnement_id, date_inscription, statut) VALUES
  (1, 'El Amrani', 'Yasmine', 'yasmine.elamrani@gymflow.ma', '0612010203', 'Starter', 3, DATE_SUB(CURDATE(), INTERVAL 2 DAY), 'Actif'),
  (2, 'Bennani', 'Omar', 'omar.bennani@gymflow.ma', '0622030405', 'Starter', 2, DATE_SUB(CURDATE(), INTERVAL 8 DAY), 'Actif'),
  (3, 'Alaoui', 'Salma', 'salma.alaoui@gymflow.ma', '0633040506', 'Starter', 1, DATE_SUB(CURDATE(), INTERVAL 16 DAY), 'Actif'),
  (4, 'Fassi', 'Adam', 'adam.fassi@gymflow.ma', '0644050607', 'Starter', 3, DATE_SUB(CURDATE(), INTERVAL 25 DAY), 'Suspendu'),
  (5, 'Tazi', 'Nour', 'nour.tazi@gymflow.ma', '0655060708', 'Starter', 2, DATE_SUB(CURDATE(), INTERVAL 31 DAY), 'Actif'),
  (6, 'Chraibi', 'Mehdi', 'mehdi.chraibi@gymflow.ma', '0666070809', 'Starter', 1, DATE_SUB(CURDATE(), INTERVAL 45 DAY), 'Actif'),
  (7, 'Lahlou', 'Imane', 'imane.lahlou@gymflow.ma', '0677080910', 'Starter', 3, DATE_SUB(CURDATE(), INTERVAL 53 DAY), 'Actif'),
  (8, 'Mansouri', 'Sara', 'sara.mansouri@gymflow.ma', '0688091011', 'Starter', 2, DATE_SUB(CURDATE(), INTERVAL 70 DAY), 'Suspendu');
