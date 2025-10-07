--fichier permettant de peupler la base de données
-- Peupler la table Categorie
INSERT INTO Categorie (NomCategorie, DescriptionCat) VALUES ('tel', 'telephone');
INSERT INTO Categorie (NomCategorie, DescriptionCat) VALUES ('pc', 'pc portable');

-- Peupler la table Produit
INSERT INTO Produit (ProduitID, NomProduit, PrixMin, Stock, NomCategorie) VALUES (5, 'hp', 1500, 250, 'pc');
INSERT INTO Produit (ProduitID, NomProduit, PrixMin, Stock, NomCategorie) VALUES (7, 'dell', 1400, 300, 'pc');
INSERT INTO Produit (ProduitID, NomProduit, PrixMin, Stock, NomCategorie) VALUES (4, 'iphone', 1000, 100, 'tel');
INSERT INTO Produit (ProduitID, NomProduit, PrixMin, Stock, NomCategorie) VALUES (6, 'samsung', 800, 300, 'tel');

-- Peupler la table TypeOffre
INSERT INTO TypeOffre (TypeOffreID, TypeMontante, TypeRevocable, TypeLimite, TempLimite) VALUES (1, '1', '1', '1', 2);
INSERT INTO TypeOffre (TypeOffreID, TypeMontante, TypeRevocable, TypeLimite, TempLimite) VALUES (2, '1', '0', '1', -1);
INSERT INTO TypeOffre (TypeOffreID, TypeMontante, TypeRevocable, TypeLimite, TempLimite) VALUES (3, '0', '0', '0', -1);
INSERT INTO TypeOffre (TypeOffreID, TypeMontante, TypeRevocable, TypeLimite, TempLimite) VALUES (4, '0', '1', '1', 10);

-- Peupler la table SalleDeVente
INSERT INTO SalleDeVente (SalleID, NomCategorie, TypeOffreID) VALUES (1, 'tel', 1);
INSERT INTO SalleDeVente (SalleID, NomCategorie, TypeOffreID) VALUES (3, 'pc', 3);
INSERT INTO SalleDeVente (SalleID, NomCategorie, TypeOffreID) VALUES (2, 'tel', 2);
INSERT INTO SalleDeVente (SalleID, NomCategorie, TypeOffreID) VALUES (4, 'pc', 4);

-- Peupler la table Utilisateur
INSERT INTO Utilisateur (Email, Nom, Prenom, Adresse) VALUES ('abdeljalil@gmail.com', 'abdeljalil', 'anajjar', 'Grenoble');
INSERT INTO Utilisateur (Email, Nom, Prenom, Adresse) VALUES ('ilyas@gmail.com', 'ilyas', 'midou', 'Grenoble');

-- Peupler la table Caracteristique
INSERT INTO Caracteristique (NomCaracteristique, ProduitID, Valeur) VALUES ('RAM', 5, '16GB');
INSERT INTO Caracteristique (NomCaracteristique, ProduitID, Valeur) VALUES ('SSD', 5, '512GB');
INSERT INTO Caracteristique (NomCaracteristique, ProduitID, Valeur) VALUES ('Ecran', 7, '15.6 inch');
INSERT INTO Caracteristique (NomCaracteristique, ProduitID, Valeur) VALUES ('RAM', 7, '8GB');
INSERT INTO Caracteristique (NomCaracteristique, ProduitID, Valeur) VALUES ('Camera', 4, '12MP');
INSERT INTO Caracteristique (NomCaracteristique, ProduitID, Valeur) VALUES ('Batterie', 4, '3000mAh');
INSERT INTO Caracteristique (NomCaracteristique, ProduitID, Valeur) VALUES ('RAM', 6, '4GB');
INSERT INTO Caracteristique (NomCaracteristique, ProduitID, Valeur) VALUES ('Camera', 6, '8MP');