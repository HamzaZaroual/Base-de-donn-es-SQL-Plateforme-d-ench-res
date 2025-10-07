--fichier permettant de créer le schéma relationnel
-- Table Categorie
CREATE TABLE Categorie (
    NomCategorie VARCHAR(40) PRIMARY KEY,
    DescriptionCat VARCHAR(200)
);

-- Table Produit
CREATE TABLE Produit (
    ProduitID INT PRIMARY KEY,
    NomProduit VARCHAR(40) NOT NULL,
    PrixMin FLOAT CHECK (PrixMin > 0),
    Stock INT CHECK (Stock >= 0),
    NomCategorie VARCHAR(40) NOT NULL,
    FOREIGN KEY (NomCategorie) REFERENCES Categorie(NomCategorie) ON DELETE CASCADE
);

-- Table Caracteristique
CREATE TABLE Caracteristique (
    NomCaracteristique VARCHAR(40),
    ProduitID INT NOT NULL,
    Valeur VARCHAR(40),
    PRIMARY KEY (ProduitID, NomCaracteristique),
    FOREIGN KEY (ProduitID) REFERENCES Produit(ProduitID) ON DELETE CASCADE
);

-- Table Utilisateur
CREATE TABLE Utilisateur (
    Email VARCHAR(100) PRIMARY KEY,
    Nom VARCHAR(30) NOT NULL,
    Prenom VARCHAR(40) NOT NULL,
    Adresse VARCHAR(100) NOT NULL
);

-- Table TypeOffre
CREATE TABLE TypeOffre (
    TypeOffreID INT PRIMARY KEY,
    TypeMontante CHAR(1) DEFAULT '1' CHECK (TypeMontante IN ('1', '0')),
    TypeRevocable CHAR(1) DEFAULT '0' CHECK (TypeRevocable IN ('1', '0')), -- vente à perd si 0, annule 1 sinon
    TypeLimite CHAR(1) DEFAULT '0' CHECK (TypeLimite IN ('1', '0')), -- si proposée plusieur offre
    TempLimite INT DEFAULT -1 CHECK (TempLimite >= -1) -- temp entre offre
);

-- Table SalleDeVente
CREATE TABLE SalleDeVente (
    SalleID INT PRIMARY KEY,
    NomCategorie VARCHAR(40) NOT NULL,
    TypeOffreID INT NOT NULL,
    FOREIGN KEY (NomCategorie) REFERENCES Categorie(NomCategorie) ON DELETE CASCADE,
    FOREIGN KEY (TypeOffreID) REFERENCES TypeOffre(TypeOffreID),
    CONSTRAINT UC_Salle UNIQUE (NomCategorie, TypeOffreID)
);

-- Table Vente
CREATE TABLE Vente (
    VenteID INT PRIMARY KEY,
    ProduitID INT NOT NULL,
    SalleID INT NOT NULL,
    PrixDepart FLOAT CHECK (PrixDepart > 0),
    DateHeureDebut TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    DateHeureFin TIMESTAMP,
    FOREIGN KEY (ProduitID) REFERENCES Produit(ProduitID) ON DELETE CASCADE,
    FOREIGN KEY (SalleID) REFERENCES SalleDeVente(SalleID) ON DELETE CASCADE,
    CHECK (DateHeureFin IS NULL OR DateHeureFin > DateHeureDebut)
);

-- Table Offre
CREATE TABLE Offre (
    DateHeure TIMESTAMP PRIMARY KEY,
    EmailUtilisateur VARCHAR(100) NOT NULL,
    VenteID INT NOT NULL,
    PrixOffre FLOAT CHECK (PrixOffre > 0),
    Quantite INT CHECK (Quantite > 0),
    FOREIGN KEY (EmailUtilisateur) REFERENCES Utilisateur(Email) ON DELETE CASCADE,
    FOREIGN KEY (VenteID) REFERENCES Vente(VenteID) ON DELETE CASCADE
);

-- Table Participation
CREATE TABLE Participation (
    ID_Utilisateur VARCHAR(100) NOT NULL,
    ID_Vente INT NOT NULL,
    DateHeure TIMESTAMP NOT NULL,
    FOREIGN KEY (ID_Utilisateur) REFERENCES Utilisateur(Email) ON DELETE CASCADE,
    FOREIGN KEY (ID_Vente) REFERENCES Vente(VenteID) ON DELETE CASCADE,
    FOREIGN KEY (DateHeure) REFERENCES Offre(DateHeure) ON DELETE CASCADE,
    PRIMARY KEY (ID_Utilisateur, ID_Vente, DateHeure)
);

-- Table Transaction
CREATE TABLE Transaction (
    TransactionID INT PRIMARY KEY,
    ID_Utilisateur VARCHAR(100),
    ID_Vente INT,
    PrixFinal FLOAT CHECK (PrixFinal >= 0),
    QuantiteFinal INT CHECK(QuantiteFinal > 0),
    DateFin TIMESTAMP NOT NULL,
    FOREIGN KEY (ID_Utilisateur) REFERENCES Utilisateur(Email),
    FOREIGN KEY (ID_Vente) REFERENCES Vente(VenteID)
);

-- Séquences
CREATE SEQUENCE seq_produit START WITH 1 INCREMENT BY 1 NOCACHE NOCYCLE;
CREATE SEQUENCE seq_salle START WITH 1 INCREMENT BY 1 NOCACHE NOCYCLE;
CREATE SEQUENCE seq_vente START WITH 1 INCREMENT BY 1 NOCACHE NOCYCLE;
CREATE SEQUENCE seq_transaction START WITH 1 INCREMENT BY 1 NOCACHE NOCYCLE;
CREATE SEQUENCE seq_typeoffre START WITH 1 INCREMENT BY 1 NOCACHE NOCYCLE;