CREATE DATABASE IF NOT EXISTS ReservationDB;
USE ReservationDB;

CREATE TABLE Utilisateur (
  id INT AUTO_INCREMENT PRIMARY KEY,
  nom VARCHAR(50), email VARCHAR(80) UNIQUE,
  motDePasse VARCHAR(50), role VARCHAR(20)      -- 'ADMIN' ou 'USER'
);
CREATE TABLE Salle (
  id INT AUTO_INCREMENT PRIMARY KEY,
  nom VARCHAR(50), type VARCHAR(30),
  capacite INT, disponible BOOLEAN DEFAULT TRUE
);
CREATE TABLE Reservation (
  id INT AUTO_INCREMENT PRIMARY KEY,
  idUtilisateur INT, idSalle INT,
  date DATE, heureDebut TIME, heureFin TIME,
  motif VARCHAR(100), statut VARCHAR(20) DEFAULT 'CONFIRMEE',
  FOREIGN KEY (idUtilisateur) REFERENCES Utilisateur(id),
  FOREIGN KEY (idSalle) REFERENCES Salle(id)
);

INSERT INTO Utilisateur(nom,email,motDePasse,role) VALUES
 ('Admin','admin@ensa.ma','admin','ADMIN'),
 ('Khalid','khalid@ensa.ma','1234','USER'),
 ('Sara','sara@ensa.ma','1234','USER');
INSERT INTO Salle(nom,type,capacite,disponible) VALUES
 ('S1','Cours',40,TRUE),('S2','TP',20,TRUE),('Amphi A','Amphi',200,TRUE);
