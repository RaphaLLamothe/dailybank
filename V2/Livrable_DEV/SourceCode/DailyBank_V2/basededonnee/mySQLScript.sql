-- Script MySQL converti depuis Oracle (compatible phpMyAdmin)
-- Encodage et engine
SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- Suppressions si existent
DROP TABLE IF EXISTS PrelevementAutomatique;
DROP TABLE IF EXISTS AssuranceEmprunt;
DROP TABLE IF EXISTS Emprunt;
DROP TABLE IF EXISTS Operation;
DROP TABLE IF EXISTS TypeOperation;
DROP TABLE IF EXISTS CompteCourant;
DROP TABLE IF EXISTS Client;
DROP TABLE IF EXISTS Employe;
DROP TABLE IF EXISTS AgenceBancaire;

-- ======================================================
-- CREATION DES TABLES
-- ======================================================

CREATE TABLE AgenceBancaire (
  idAg INT(3) NOT NULL,
  nomAg VARCHAR(30),
  adressePostaleAg VARCHAR(50),
  idEmployeChefAg INT(3),
  PRIMARY KEY (idAg)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE Employe (
  idEmploye INT NOT NULL,
  nom VARCHAR(25),
  prenom VARCHAR(15),
  droitsAccess VARCHAR(50),
  login VARCHAR(8),
  motPasse VARCHAR(15),
  idAg INT(3),
  PRIMARY KEY (idEmploye),
  CONSTRAINT fk_Employe_AgenceBancaire FOREIGN KEY (idAg) REFERENCES AgenceBancaire(idAg)
    ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE Client (
  idNumCli INT NOT NULL,
  nom VARCHAR(25),
  prenom VARCHAR(15),
  adressePostale VARCHAR(50),
  email VARCHAR(80),
  telephone VARCHAR(20),
  estInactif CHAR(1),
  idAg INT(3),
  PRIMARY KEY (idNumCli),
  CONSTRAINT fk_Client_AgenceBancaire FOREIGN KEY (idAg) REFERENCES AgenceBancaire(idAg)
    ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT ck_Client_estInactif CHECK (estInactif IN ('O','N')),
  CONSTRAINT nn_Client_idAg CHECK (idAg IS NOT NULL)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE CompteCourant (
  idNumCompte INT NOT NULL AUTO_INCREMENT,
  debitAutorise INT,
  solde DECIMAL(10,2),
  idNumCli INT NOT NULL,
  estCloture CHAR(1) DEFAULT 'N',
  PRIMARY KEY (idNumCompte),
  INDEX (idNumCli),
  CONSTRAINT fk_CpteCourant_Client FOREIGN KEY (idNumCli) REFERENCES Client(idNumCli)
    ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT ck_CpteCour_estCloture CHECK (estCloture IN ('O','N'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE TypeOperation (
  idTypeOp VARCHAR(25) NOT NULL,
  PRIMARY KEY (idTypeOp)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE Operation (
  idOperation BIGINT NOT NULL AUTO_INCREMENT,
  montant DECIMAL(10,2),
  dateOp DATETIME DEFAULT CURRENT_TIMESTAMP,
  dateValeur DATE,
  idNumCompte INT,
  idTypeOp VARCHAR(25),
  PRIMARY KEY (idOperation),
  INDEX (idNumCompte),
  INDEX (idTypeOp),
  CONSTRAINT fk_Operation_CompteCourant FOREIGN KEY (idNumCompte) REFERENCES CompteCourant(idNumCompte)
    ON DELETE SET NULL ON UPDATE CASCADE,
  CONSTRAINT fk_Operation_TypeOperation FOREIGN KEY (idTypeOp) REFERENCES TypeOperation(idTypeOp)
    ON DELETE SET NULL ON UPDATE CASCADE,
  CONSTRAINT nn_Operation_CpteCourant CHECK (idNumCompte IS NOT NULL),
  CONSTRAINT nn_Operation_TypeOp CHECK (idTypeOp IS NOT NULL)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE Emprunt (
  idEmprunt INT NOT NULL AUTO_INCREMENT,
  tauxEmp DECIMAL(4,2),
  capitalEmp DECIMAL(15,2),
  dureeEmp INT,
  dateDebEmp DATE,
  idNumCli INT NOT NULL,
  PRIMARY KEY (idEmprunt),
  CONSTRAINT fk_Emprunt_Client FOREIGN KEY (idNumCli) REFERENCES Client(idNumCli)
    ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT nn_Emprunt_idNumCli CHECK (idNumCli IS NOT NULL)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE AssuranceEmprunt (
  idAss INT NOT NULL AUTO_INCREMENT,
  tauxAss DECIMAL(5,2),
  tauxCouv DECIMAL(5,2),
  idEmprunt INT NOT NULL,
  PRIMARY KEY (idAss),
  CONSTRAINT fk_AssurEmp_Emprunt FOREIGN KEY (idEmprunt) REFERENCES Emprunt(idEmprunt)
    ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT nn_AssurEmp_idEmprunt CHECK (idEmprunt IS NOT NULL)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE PrelevementAutomatique (
  idPrelev INT NOT NULL AUTO_INCREMENT,
  montant DECIMAL(8,2),
  dateRecurrente INT, -- jour du mois (1..31)
  beneficiaire VARCHAR(50),
  idNumCompte INT NOT NULL,
  PRIMARY KEY (idPrelev),
  CONSTRAINT fk_PrelevAuto_CompteCourant FOREIGN KEY (idNumCompte) REFERENCES CompteCourant(idNumCompte)
    ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT nn_PrelevAuto_CpteCourant CHECK (idNumCompte IS NOT NULL)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ======================================================
-- REMPLISSAGE DES TABLES (inserts)
-- ======================================================

-- On insère les 3 agences bancaires (on fixe les ids)
INSERT INTO AgenceBancaire (idAg, nomAg, adressePostaleAg) VALUES
(1, 'Agence Blagnac Centre', '2 rue Pasteur 31700 Blagnac'),
(2, 'Agence Vieux Beauzelle', '14 rue de la république, 31700 Beauzelle'),
(3, 'Agence Blagnac Ouest', '4 place brassens, 31700 Blagnac');

-- Employés (on fixe les ids pour garder la correspondance)
INSERT INTO Employe (idEmploye, nom, prenom, droitsAccess, login, motPasse, idAg) VALUES
(1, 'Tuffery', 'Michel', 'chefAgence', 'Tuff', 'Lejeune', 1),
(2, 'Crampes', 'Jean-Bernard', 'chefAgence', 'JBC', 'Basse', 2),
(3, 'Inglebert', 'Jean-Michel', 'chefAgence', 'JMI', 'Belote', 3),
(4, 'Nonne', 'Laurent', 'guichetier', 'LN', 'Levieux', 1),
(5, 'Teste', 'Olivier', 'guichetier', 'OT', 'Lemoyen', 1),
(6, 'Peninou', 'André', 'guichetier', 'AP', 'TheVoice', 2),
(7, 'Pelleau', 'Fabrice', 'guichetier', 'FP', 'TheEnterprise', 2),
(8, 'Demichiel', 'Marianne', 'guichetier', 'MDM', 'TheGiant', 3),
(9, 'Redon', 'Laurence', 'guichetier', 'LR', 'MissCobol', 3),
(10, 'Pendaries', 'Esther', 'guichetier', 'EP', 'Paganini', 3);

-- On met à jour idEmployeChefAg dans AgenceBancaire
UPDATE AgenceBancaire SET idEmployeChefAg = 1 WHERE idAg = 1;
UPDATE AgenceBancaire SET idEmployeChefAg = 2 WHERE idAg = 2;
UPDATE AgenceBancaire SET idEmployeChefAg = 3 WHERE idAg = 3;

-- Clients (ids fixes)
INSERT INTO Client (idNumCli, nom, prenom, adressePostale, email, telephone, estInactif, idAg) VALUES
(1, 'Gabin', 'Jean', '3 rue t''as de beaux yeux tu sais, 31700 Blagnac', 'gabin@free.fr', '0512345678', 'N', 1),
(2, 'Belmondo', 'Jean-Paul', '4 rue des cascades, 31700 Blagnac', 'belmondo@gmail.com', '0598765432', 'N', 1),
(3, 'Delon', 'Alain', '34 rue du beau gosse, 31700 Blagnac', 'delon@gmail.com', '0512457896', 'N', 1),
(4, 'Ventura', 'Lino', '3 rue des baffes, 31000 Toulouse', 'ventura@free.fr', '0635785215', 'O', 2),
(5, 'Montand', 'Yves', '7 avenue de la fille du facteur, 31000 Toulouse', 'montand@free.fr', '0612395415', 'N', 2),
(6, 'De Funes', 'Louis', '3 avenue de ma biche, 31700 Beauzelle', 'funes@free.fr', '0648565415', 'N', 2),
(7, 'Bourvil', '', '4 impasse de la cuisine au beurre, 31700 Blagnac', 'bourvil@free.fr', '0914265415', 'N', 3),
(8, 'Blier', 'Bernard', '134 rue de la ventilation, 31700 Blagnac', 'blier@free.fr', '0514265415', 'N', 3),
(9, 'Dépardieu', 'Gérard', '134 rue des valseuses, 102151 Moscou', 'depardieu@kremlin.fr', '0914265415', 'N', 3),
(10, 'Réno', 'Jean', '13 rue des nettoyeurs, 31700 Beauzelle', 'reno@yahoo.fr', '0814765415', 'N', 3);

-- TypeOperation
INSERT INTO TypeOperation (idTypeOp) VALUES
('Dépôt Espèces'),
('Retrait Espèces'),
('Dépôt Chèque'),
('Paiement Chèque'),
('Retrait Carte Bleue'),
('Paiement Carte Bleue'),
('Virement Compte à Compte'),
('Prélèvement automatique'),
('Prélèvement agios');

-- Comptes courants initiaux (on fixe idNumCompte explicitement, en gardant l'ordre)
-- Pour forcer les id souhaités, on spécifie idNumCompte explicitement et ajuste AUTO_INCREMENT après.
INSERT INTO CompteCourant (idNumCompte, debitAutorise, solde, idNumCli, estCloture) VALUES
(1, -200, 200.00, 1, 'N'),
(2, 0, 200.00, 1, 'N'),
(3, -200, 100.00, 2, 'N'),
(4, -3000, 300.00, 3, 'N'),
(5, -150, 200.00, 4, 'N'),
(6, -800, 50.00, 5, 'N'),
(7, -50, 50.00, 6, 'N'),
(8, -850, 250.00, 7, 'N'),
(9, -100, 300.00, 8, 'N'),
(10, 0, 800.00, 9, 'N'),
(11, 0, 1200.00, 10, 'N');

-- Ajuster AUTO_INCREMENT pour CompteCourant
ALTER TABLE CompteCourant AUTO_INCREMENT = 12;

-- Opérations initiales : pour garder la logique "dateValeur = sysdate + 2"
INSERT INTO Operation (montant, dateValeur, idNumCompte, idTypeOp) VALUES
(200.00, DATE_ADD(CURDATE(), INTERVAL 2 DAY), 1, 'Dépôt Espèces'),
(200.00, DATE_ADD(CURDATE(), INTERVAL 2 DAY), 2, 'Dépôt Espèces'),
(100.00, DATE_ADD(CURDATE(), INTERVAL 2 DAY), 3, 'Dépôt Espèces'),
(300.00, DATE_ADD(CURDATE(), INTERVAL 2 DAY), 4, 'Dépôt Espèces'),
(200.00, DATE_ADD(CURDATE(), INTERVAL 2 DAY), 5, 'Dépôt Espèces'),
(50.00, DATE_ADD(CURDATE(), INTERVAL 2 DAY), 6, 'Dépôt Espèces'),
(250.00, DATE_ADD(CURDATE(), INTERVAL 2 DAY), 7, 'Dépôt Espèces'),
(300.00, DATE_ADD(CURDATE(), INTERVAL 2 DAY), 8, 'Dépôt Espèces'),
(800.00, DATE_ADD(CURDATE(), INTERVAL 2 DAY), 9, 'Dépôt Espèces'),
(1200.00, DATE_ADD(CURDATE(), INTERVAL 2 DAY), 10, 'Dépôt Espèces');

-- Emprunts et assurances (Emprunt.idEmprunt auto)
INSERT INTO Emprunt (tauxEmp, capitalEmp, dureeEmp, dateDebEmp, idNumCli) VALUES
(4.50, 250000.00, 240, STR_TO_DATE('01/09/2019','%d/%m/%Y'), 2),
(2.20, 50000.00, 48, STR_TO_DATE('01/06/2019','%d/%m/%Y'), 9);

-- Récupérer dernier id d'emprunt pour l'assurance (assume 2 emprunts insérés, assurance pour le premier)
INSERT INTO AssuranceEmprunt (tauxAss, tauxCouv, idEmprunt) VALUES
(0.85, 100.00, 1);

-- Prélèvements automatiques
INSERT INTO PrelevementAutomatique (montant, dateRecurrente, beneficiaire, idNumCompte) VALUES
(120.00, 5, 'EDF', 1),
(55.00, 3, 'Free Telecom', 1),
(100.00, 23, 'GDF', 1),
(50.00, 23, 'Orange', 1),
(212.00, 23, 'Véolia', 1);

COMMIT;

SET FOREIGN_KEY_CHECKS = 1;

-- ======================================================
-- PROCEDURES / FONCTIONS (MySQL)
-- ======================================================

DELIMITER $$

-- PROCEDURE Debiter(vidNumCompte, vMontantDebit, vTypeOp, OUT retour)
CREATE PROCEDURE Debiter(
  IN vidNumCompte INT,
  IN vMontantDebit DECIMAL(10,2),
  IN vTypeOp VARCHAR(50),
  OUT retour INT
)
BEGIN
  DECLARE vDebitAutorise INT;
  DECLARE vSolde DECIMAL(10,2);
  DECLARE vNouveauSolde DECIMAL(10,2);
  DECLARE EXIT HANDLER FOR SQLEXCEPTION
  BEGIN
    -- en cas d'erreur SQL, on renvoie -2
    ROLLBACK;
    SET retour = -2;
  END;

  START TRANSACTION;
  SELECT debitAutorise, solde INTO vDebitAutorise, vSolde FROM CompteCourant WHERE idNumCompte = vidNumCompte FOR UPDATE;
  SET vNouveauSolde = vSolde - vMontantDebit;
  IF vNouveauSolde >= vDebitAutorise THEN
    INSERT INTO Operation (montant, dateValeur, idNumCompte, idTypeOp)
      VALUES (-vMontantDebit, DATE_ADD(CURDATE(), INTERVAL 2 DAY), vidNumCompte, vTypeOp);
    UPDATE CompteCourant SET solde = vNouveauSolde WHERE idNumCompte = vidNumCompte;
    COMMIT;
    SET retour = 0;
  ELSE
    ROLLBACK;
    SET retour = -1;
  END IF;
END$$

-- PROCEDURE CreerOperation(vidNumCompte, vMontantOp, vTypeOp, OUT retour)
CREATE PROCEDURE CreerOperation(
  IN vidNumCompte INT,
  IN vMontantOp DECIMAL(10,2),
  IN vTypeOp VARCHAR(50),
  OUT retour INT
)
BEGIN
  DECLARE vDebitAutorise INT;
  DECLARE vSolde DECIMAL(10,2);
  DECLARE vNouveauSolde DECIMAL(10,2);
  DECLARE EXIT HANDLER FOR SQLEXCEPTION
  BEGIN
    ROLLBACK;
    SET retour = -2;
  END;

  START TRANSACTION;
  SELECT debitAutorise, solde INTO vDebitAutorise, vSolde FROM CompteCourant WHERE idNumCompte = vidNumCompte FOR UPDATE;
  SET vNouveauSolde = vSolde + vMontantOp;
  IF vNouveauSolde >= vDebitAutorise THEN
    INSERT INTO Operation (montant, dateValeur, idNumCompte, idTypeOp)
      VALUES (vMontantOp, DATE_ADD(CURDATE(), INTERVAL 2 DAY), vidNumCompte, vTypeOp);
    UPDATE CompteCourant SET solde = vNouveauSolde WHERE idNumCompte = vidNumCompte;
    COMMIT;
    SET retour = 0;
  ELSE
    ROLLBACK;
    SET retour = -1;
  END IF;
END$$

-- PROCEDURE CreerCompte(vDebitAutorise, vMontantInitial, vIdNumCli, OUT retour)
DELIMITER $$

CREATE PROCEDURE CreerCompte(
  IN vDebitAutorise INT,
  IN vMontantInitial DECIMAL(10,2),
  IN vIdNumCli INT,
  OUT retour INT
)
main_block: BEGIN
  DECLARE newId INT;

  DECLARE EXIT HANDLER FOR SQLEXCEPTION
  BEGIN
    ROLLBACK;
    SET retour = -2;
  END;

  -- Vérification du montant initial
  IF vMontantInitial < 50 THEN
    SET retour = -1;
    LEAVE main_block;
  END IF;

  START TRANSACTION;

  INSERT INTO CompteCourant (debitAutorise, solde, idNumCli, estCloture)
  VALUES (vDebitAutorise, vMontantInitial, vIdNumCli, 'N');

  SET newId = LAST_INSERT_ID();

  INSERT INTO Operation (montant, dateValeur, idNumCompte, idTypeOp)
  VALUES (vMontantInitial, DATE_ADD(CURDATE(), INTERVAL 2 DAY), newId, 'Dépôt Espèces');

  COMMIT;

  SET retour = newId;
END$$

-- PROCEDURE Virer(vIdNumCompteDeb, vIdNumCompteCred, vMontantOp, OUT retour)
CREATE PROCEDURE Virer(
  IN vIdNumCompteDeb INT,
  IN vIdNumCompteCred INT,
  IN vMontantOp DECIMAL(10,2),
  OUT retour INT
)
BEGIN
  DECLARE tmpRet INT;
  -- Débit du compte débité (on passe -vMontantOp dans CreerOperation)
  CALL CreerOperation(vIdNumCompteDeb, -vMontantOp, 'Virement Compte à Compte', tmpRet);
  IF tmpRet = 0 THEN
    CALL CreerOperation(vIdNumCompteCred, vMontantOp, 'Virement Compte à Compte', tmpRet);
    SET retour = tmpRet;
  ELSE
    SET retour = tmpRet;
  END IF;
END$$

-- PROCEDURE ExecuterPrelevAuto(OUT retourText)
-- Parcourt les prélèvements automatiques dont dateRecurrente = jour du mois courant
CREATE PROCEDURE ExecuterPrelevAuto(OUT retourText TEXT)
BEGIN
  DECLARE done INT DEFAULT 0;
  DECLARE p_idPrelev INT;
  DECLARE p_montant DECIMAL(8,2);
  DECLARE p_dateRec INT;
  DECLARE p_beneficiaire VARCHAR(50);
  DECLARE p_idNumCompte INT;
  DECLARE tmpRet INT;
  DECLARE cur1 CURSOR FOR SELECT idPrelev, montant, dateRecurrente, beneficiaire, idNumCompte FROM PrelevementAutomatique WHERE dateRecurrente = DAY(CURDATE());
  DECLARE CONTINUE HANDLER FOR NOT FOUND SET done = 1;

  SET retourText = '';

  OPEN cur1;
  read_loop: LOOP
    FETCH cur1 INTO p_idPrelev, p_montant, p_dateRec, p_beneficiaire, p_idNumCompte;
    IF done = 1 THEN
      LEAVE read_loop;
    END IF;
    CALL Debiter(p_idNumCompte, p_montant, 'Prélèvement automatique', tmpRet);
    IF tmpRet = -1 THEN
      SET retourText = CONCAT(retourText, 'Problème sur le debit du prelev auto num ', p_idPrelev, ' du montant ', p_montant, ' sur le compte ', p_idNumCompte, ' - ');
    ELSEIF tmpRet = 0 THEN
      -- Rien: operation effectuée
      SET retourText = CONCAT(retourText, 'Execution du prelev auto num ', p_idPrelev, ' du montant ', p_montant, ' sur le compte ', p_idNumCompte, ' ; ');
    ELSE
      SET retourText = CONCAT(retourText, 'Erreur interne sur prelev auto num ', p_idPrelev, ' code ', tmpRet, ' ; ');
    END IF;
  END LOOP;
  CLOSE cur1;
END$$

DELIMITER ;

-- ======================================================
-- EXEMPLES D'UTILISATION (tests)
-- ======================================================

-- Exemple : appeler Debiter (retour dans variable)
-- CALL Debiter(1, 15.20, 'Retrait Espèces', @ret);
-- SELECT @ret;

-- Exemple : créer un compte via procédure
-- CALL CreerCompte(-300, 120.00, 2, @newCpt);
-- SELECT @newCpt;

-- Exemple : exécuter prélèvements automatiques
-- CALL ExecuterPrelevAuto(@msg);
-- SELECT @msg;

-- Fin du script