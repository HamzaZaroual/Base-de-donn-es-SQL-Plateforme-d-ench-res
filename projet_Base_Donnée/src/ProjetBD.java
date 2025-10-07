import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Scanner;
import java.util.List;

public class ProjetBD {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        Connection connection = null;
        List<Timestamp> notreDernierOffre = new ArrayList<>();
        int index_valeurVente = 1;
        notreDernierOffre.add(new Timestamp(System.currentTimeMillis()));          

        try {
            // Initialisation de la connexion Oracle
            DriverManager.registerDriver(new oracle.jdbc.driver.OracleDriver());
            String url = "jdbc:oracle:thin:@oracle1.ensimag.fr:1521:oracle1";
            String user = args[0];
            String passwd = args[0];
            connection = DriverManager.getConnection(url, user, passwd);
            connection.setAutoCommit(false);
            connection.setTransactionIsolation(Connection.TRANSACTION_READ_COMMITTED);

            // Menu principal
            int choix;
            do {
                afficherMenu();
                choix = scanner.nextInt();
                scanner.nextLine(); // Consomme la ligne restante

                switch (choix) {
                    case 1:
                        ajouterUtilisateur(connection, scanner);
                        break;
                    case 2:
                        ajouterCategorie(connection, scanner);
                        break;
                    case 3:
                        ajouterProduit(connection, scanner);
                        break;
                    case 4:
                        ajouterTypeOffre(connection, scanner);
                        break;
                    case 5:
                        creerSalleDeVente(connection, scanner);
                        break;
                    case 6:
                        creerVente(connection, scanner,  index_valeurVente);
                        break;
                    case 7:
                        ajouterOffre(connection, scanner, notreDernierOffre);
                        break;
                    case 8:
                        ajouterCaracteristique(connection, scanner);
                        break;
                    case 9:
                        ajouterParticipation(connection, scanner);
                        break;
                    case 10:
                        ajouterTransaction(connection, scanner);
                        break;
                    case 11:
                        augmenterStock(connection, scanner);
                        break;  
                    case 12:
                        valideDerneirOffrePourVenteID(connection, scanner);
                        break;
                    case 13:
                        afficherToutesLesTables(connection);
                        break;

                    case 0:
                        System.out.println("Fermeture du programme.");
                        break;
                    default:
                        System.out.println("Option invalide. Veuillez réessayer.");
                }
            } while (choix != 0);

        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            try {
                if (connection != null) {
                    connection.close();
                }
                scanner.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    private static void afficherMenu() {
        System.out.println("\n=== Menu Principal ===");
        System.out.println("1. Ajouter un utilisateur");
        System.out.println("2. Ajouter une catégorie");
        System.out.println("3. Ajouter un produit");
        System.out.println("4. Ajouter un type d'offre");
        System.out.println("5. Créer une salle de vente");
        System.out.println("6. Créer une vente");
        System.out.println("7. Ajouter une offre");
        System.out.println("8. Ajouter une caractéristique");
        System.out.println("9. Ajouter une participation");
        System.out.println("10. Ajouter une transaction");
        System.out.println("11. Augmenter le stock d'un produit");
        System.out.println("12.  Valider la dernière Offre pour Une Vente");
        System.out.println("13. Afficher des tableaux");
        System.out.println("0. Quitter");
        System.out.print("Votre choix : ");
    }
    private static void valideDerneirOffrePourVenteID(Connection connection, Scanner scanner){
        try{
            System.out.println("Entrez VenteId:");
            int venteID = scanner.nextInt();
            // on valide le dernier offre pour cette vente; au cas ou on a un probléme dans le validage tu peux valide directement
            VenteOffreValidator.validateLastOffer(connection, venteID);
        }catch(SQLException e){
            System.out.println("Erreur lors du validage du dernier offre.");
        }
    }
    private static void ajouterUtilisateur(Connection connection, Scanner scanner) {
        try {
            System.out.print("Email de l'utilisateur : ");
            String email = scanner.nextLine();
            System.out.print("Nom de l'utilisateur : ");
            String nom = scanner.nextLine();
            System.out.print("Prénom de l'utilisateur : ");
            String prenom = scanner.nextLine();
            System.out.print("Adresse de l'utilisateur : ");
            String adresse = scanner.nextLine();
            String sql = "INSERT INTO Utilisateur (Email, Nom, Prenom, Adresse) VALUES (?, ?, ?, ?)";
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setString(1, email);
                statement.setString(2, nom);
                statement.setString(3, prenom);
                statement.setString(4, adresse);
                int lignesAjoutees = statement.executeUpdate();
                if (lignesAjoutees > 0) {
                    System.out.println("Utilisateur ajouté avec succès !");
                    connection.commit();
                } else {
                    System.out.println("Échec de l'ajout de l'utilisateur.");
                    connection.rollback();
                }
            }
        } catch (SQLException e) {
            System.out.println("Erreur lors de l'ajout de l'utilisateur : " + e.getMessage());
        }
    }

    private static void ajouterCategorie(Connection connection, Scanner scanner) {
        try {
            System.out.print("Nom de la catégorie : ");
            String nomCategorie = scanner.nextLine();
            System.out.print("Description de la catégorie : ");
            String descriptionCat = scanner.nextLine();
            String checkSql = "SELECT COUNT(*) FROM Categorie WHERE NomCategorie = ?";
            try (PreparedStatement checkStmt = connection.prepareStatement(checkSql)) {
                checkStmt.setString(1, nomCategorie);
                ResultSet resultSet = checkStmt.executeQuery();
                resultSet.next();
                if (resultSet.getInt(1) > 0) {
                    System.out.println("Erreur : La catégorie existe déjà !");
                    return;
                }
            }
            String sql = "INSERT INTO Categorie (NomCategorie, DescriptionCat) VALUES (?, ?)";
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setString(1, nomCategorie);
                statement.setString(2, descriptionCat);
                int lignesAjoutees = statement.executeUpdate();
                if (lignesAjoutees > 0) {
                    System.out.println("Catégorie ajoutée avec succès !");
                    connection.commit();
                } else {
                    System.out.println("Échec de l'ajout de la catégorie.");
                    connection.rollback();
                }
            }
        } catch (SQLException e) {
            System.out.println("Erreur lors de l'ajout de la catégorie : " + e.getMessage());
        }
    }

    private static void ajouterProduit(Connection connection, Scanner scanner) {
        try {
            System.out.print("Nom du produit : ");
            String nomProduit = scanner.nextLine();
            System.out.print("Prix minimum : ");
            float prixMin = scanner.nextFloat();
            if (prixMin <= 0) {
                System.out.println("Erreur : Prix minimum doit être positif.");
                return;
            }
            System.out.print("Stock initial : ");
            int stock = scanner.nextInt();
            if (stock < 0) {
                System.out.println("Erreur : Stock ne peut pas être négatif.");
                return;
            }
            scanner.nextLine();
            System.out.print("Nom de la catégorie : ");
            String nomCategorie = scanner.nextLine();
            String sql = "INSERT INTO Produit (ProduitID, NomProduit, PrixMin, Stock, NomCategorie) VALUES (seq_produit.NEXTVAL, ?, ?, ?, ?)";
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setString(1, nomProduit);
                statement.setFloat(2, prixMin);
                statement.setInt(3, stock);
                statement.setString(4, nomCategorie);
                int lignesAjoutees = statement.executeUpdate();

                if (lignesAjoutees > 0) {
                    System.out.println("Produit ajouté avec succès !");
                    connection.commit();
                } else {
                    System.out.println("Échec de l'ajout du produit.");
                    connection.rollback();
                }
            }
        } catch (SQLException e) {
            System.out.println("Erreur lors de l'ajout du produit : " + e.getMessage());
        }
    }

    private static void ajouterTypeOffre(Connection connection, Scanner scanner) {
        try {
            System.out.print("ID du type d'offre : ");
            int typeOffreID = scanner.nextInt();
            scanner.nextLine();
            System.out.print("Type montante (1 pour Oui, 0 pour Non) : ");
            String typeMontante = scanner.nextLine();
            System.out.print("Type révocable (1 pour Oui, 0 pour Non) : ");
            String typeRevocable = scanner.nextLine();
            System.out.print("Type limité (1 pour Oui, 0 pour Non) : ");
            String typeLimite = scanner.nextLine();
            System.out.print("Temps limite (en minutes, -1 pour illimité) : ");
            int tempLimite = scanner.nextInt();
            String sql = "INSERT INTO TypeOffre (TypeOffreID, TypeMontante, TypeRevocable, TypeLimite, TempLimite) VALUES (?, ?, ?, ?, ?)";
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setInt(1, typeOffreID);
                statement.setString(2, typeMontante);
                statement.setString(3, typeRevocable);
                statement.setString(4, typeLimite);
                statement.setInt(5, tempLimite);
                int lignesAjoutees = statement.executeUpdate();
                // teste si typeRevocable == 0, on doit décroit le prix de départ chaque minute jusqu' à ce que la fin
                if (lignesAjoutees > 0) {
                    System.out.println("Type d'offre ajouté avec succès !");
                    connection.commit();
                } else {
                    System.out.println("Échec de l'ajout du type d'offre.");
                    connection.rollback();
                }
            }
        } catch (SQLException e) {
            System.out.println("Erreur lors de l'ajout du type d'offre : " + e.getMessage());
        }
    }

    private static void creerSalleDeVente(Connection connection, Scanner scanner) {
        try {
            System.out.print("Nom de la catégorie : ");
            String nomCategorie = scanner.nextLine();
            System.out.print("ID du type d'offre : ");
            int typeOffreID = scanner.nextInt();
            if (!verifierExistence(connection, "TypeOffre", "TypeOffreID", typeOffreID)) {
                System.out.println("Erreur : Le type d'offre n'existe pas.");
                return;
            }
            String sql = "INSERT INTO SalleDeVente (SalleID, NomCategorie, TypeOffreID) VALUES (seq_salle.NEXTVAL, ?, ?)";
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setString(1, nomCategorie);
                statement.setInt(2, typeOffreID);
                int lignesAjoutees = statement.executeUpdate();
                if (lignesAjoutees > 0) {
                    System.out.println("Salle de vente créée avec succès !");
                    connection.commit();
                } else {
                    System.out.println("Échec de la création de la salle de vente.");
                    connection.rollback();
                }
            }
        } catch (SQLException e) {
            System.out.println("Erreur lors de la création de la salle de vente : " + e.getMessage());
        }
    }

    private static void creerVente(Connection connection, Scanner scanner, int index_valeurVente) {
        try {
            System.out.print("ID du produit : ");
            int idProduit = scanner.nextInt();
            System.out.print("ID de la salle : ");
            int idSalle = scanner.nextInt();
            System.out.print("Prix de départ : ");
            float prixDepart = scanner.nextFloat();
            // on cherche à trouver le prix de départ du produit
            String sqlPrixDepart = "SELECT PrixMin FROM Produit WHERE ProduitID=?";
            float prixMinProduit = 0;
            try (PreparedStatement stmtPrixmin = connection.prepareStatement(sqlPrixDepart)) {
                stmtPrixmin.setInt(1, idProduit);  // Correction : utiliser setInt pour l'ID
                ResultSet resultPrix = stmtPrixmin.executeQuery();
                // Vérifier si un résultat est retourné
                if (resultPrix.next()) {
                    prixMinProduit = resultPrix.getFloat("PrixMin");
                    // Utilisez prixMinProduit dans le reste du code...
                } else {
                    // Si aucun résultat n'est trouvé, retour immédiat avec un message d'erreur
                    System.out.println("Erreur : Aucune donnée trouvée pour ce produit.");
                    return;
                }
            } catch (SQLException e) {
                // En cas d'erreur de la requête, afficher l'erreur et retourner
                System.out.println("Erreur lors de la récupération du prix minimum : " + e.getMessage());
                return;
            }
            if (prixDepart <= 0) {
                System.out.println("Erreur : Le prix de départ doit être supérieur à 0.");
                return;
            }if (prixDepart < prixMinProduit){
                System.out.println("Erreur : Le prix de départ doit être supérieur au prix de Produit.");
                return;
            }
            System.out.print("Date de fin (yyyy-mm-dd hh:mm:ss, laisser vide pour durée libre) : ");
            scanner.nextLine();
            String dateFin = scanner.nextLine();
            String sqlInsert = "INSERT INTO Vente (VenteID, ProduitID, SalleID,  PrixDepart, DateHeureDebut, DateHeureFin) VALUES (seq_vente.NEXTVAL, ?, ?, ?, SYSDATE, ?)";
            try (PreparedStatement statement = connection.prepareStatement(sqlInsert)) {
                statement.setInt(1, idProduit);
                statement.setInt(2, idSalle);
                statement.setFloat(3, prixDepart);
                if (dateFin.isEmpty()) {
                    statement.setNull(4, Types.TIMESTAMP);
                } else {
                    statement.setTimestamp(4, Timestamp.valueOf(dateFin));
                }
                // Vérifier le type d'offre
                String sqlTypeMontante = "SELECT TypeMontante FROM TypeOffre WHERE TypeOffreID = (SELECT TypeOffreID FROM SalleDeVente WHERE SalleID = ?)";
                try (PreparedStatement checkType = connection.prepareStatement(sqlTypeMontante)) {
                    checkType.setInt(1, idSalle);
                    try (ResultSet rs = checkType.executeQuery()) {
                        if (rs.next()) {
                            int typeMontante = rs.getInt("TypeMontante");
                            // Insertion dans Vente
                            int lignesAjoutees = statement.executeUpdate();
                            if (lignesAjoutees > 0) {
                                System.out.println("Vente créée avec succès !");
                                // Incrémenter l'index après succès
                                connection.commit();
                                index_valeurVente = VenteGetVenteID.getVenteIDCount(connection);
                                // Si Vente est descendante, planifier le décrément
                                if (typeMontante == 0) {
                                    Decrementer.decroitValeurPrixDepart(connection, index_valeurVente);
                                }
                            } else {
                                System.out.println("Échec de la création de la vente.");
                                connection.rollback();
                            }
                        } else {
                            System.out.println("Erreur : Le type d'offre n'a pas pu être vérifié.");
                        }
                    }
                }
            }
        } catch (SQLException e) {
            try {
                connection.rollback();
            } catch (SQLException rollbackEx) {
                System.out.println("Erreur lors du rollback : " + rollbackEx.getMessage());
            }
            System.out.println("Erreur lors de la création de la vente : " + e.getMessage());
        }
    }
    
    private static void ajouterTransaction(Connection connection, Scanner scanner) {
        try {
            System.out.print("Email de l'utilisateur : ");
            String email = scanner.nextLine();
            System.out.print("ID de la vente : ");
            int idVente = scanner.nextInt();
            System.out.print("Prix final : ");
            float prixFinal = scanner.nextFloat();
            if (prixFinal < 0) {
                System.out.println("Erreur : Le prix final ne peut pas être négatif.");
                return;
            }
            System.out.print("Date de la transaction (format: yyyy-mm-dd hh:mm:ss) : ");
            scanner.nextLine();
            String dateFin = scanner.nextLine();
            String sql = "INSERT INTO Transaction (TransactionID, ID_Utilisateur, ID_Vente, PrixFinal, DateFin) " +
                         "VALUES (seq_transaction.NEXTVAL, ?, ?, ?, ?)";
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setString(1, email);
                statement.setInt(2, idVente);
                statement.setFloat(3, prixFinal);
                statement.setTimestamp(4, Timestamp.valueOf(dateFin));
                int lignesAjoutees = statement.executeUpdate();
                if (lignesAjoutees > 0) {
                    System.out.println("Transaction ajoutée avec succès !");
                    connection.commit();
                } else {
                    System.out.println("Échec de l'ajout de la transaction.");
                    connection.rollback();
                }
            }
        } catch (SQLException e) {
            System.out.println("Erreur lors de l'ajout de la transaction : " + e.getMessage());
        }
    }
    
    private static void ajouterParticipation(Connection connection, Scanner scanner) {
        try {
            System.out.print("Email de l'utilisateur : ");
            String email = scanner.nextLine();
            System.out.print("ID de la vente : ");
            int idVente = scanner.nextInt();
            System.out.print("Date de l'offre (format: yyyy-mm-dd hh:mm:ss) : ");
            scanner.nextLine();
            String dateHeure = scanner.nextLine();
            String sql = "INSERT INTO Participation (ID_Utilisateur, ID_Vente, ID_Offre) VALUES (?, ?, ?)";
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setString(1, email);
                statement.setInt(2, idVente);
                statement.setTimestamp(3, Timestamp.valueOf(dateHeure));
                int lignesAjoutees = statement.executeUpdate();
    
                if (lignesAjoutees > 0) {
                    System.out.println("Participation ajoutée avec succès !");
                    connection.commit();
                } else {
                    System.out.println("Échec de l'ajout de la participation.");
                    connection.rollback();
                }
            }
        } catch (SQLException e) {
            System.out.println("Erreur lors de l'ajout de la participation : " + e.getMessage());
        }
    }
    
    private static void ajouterCaracteristique(Connection connection, Scanner scanner) {
        try {
            System.out.print("Nom de la caractéristique : ");
            String nomCaracteristique = scanner.nextLine();
            System.out.print("ID du produit : ");
            int idProduit = scanner.nextInt();
            scanner.nextLine();
            System.out.print("Valeur de la caractéristique : ");
            String valeur = scanner.nextLine();
            String sql = "INSERT INTO Caracteristique (NomCaracteristique, ProduitID, Valeur) VALUES (?, ?, ?)";
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setString(1, nomCaracteristique);
                statement.setInt(2, idProduit);
                statement.setString(3, valeur);
                int lignesAjoutees = statement.executeUpdate();
    
                if (lignesAjoutees > 0) {
                    System.out.println("Caractéristique ajoutée avec succès !");
                    connection.commit();
                } else {
                    System.out.println("Échec de l'ajout de la caractéristique.");
                    connection.rollback();
                }
            }
        } catch (SQLException e) {
            System.out.println("Erreur lors de l'ajout de la caractéristique : " + e.getMessage());
        }
    }

    private static void ajouterOffre(Connection connection, Scanner scanner, List<Timestamp> dateDernierOffre) {
        try {
            LocalDateTime currentDateTime = LocalDateTime.now();
            // Convertir la LocalDateTime en Timestamp
            Timestamp dateHeurOffre = Timestamp.valueOf(currentDateTime);
            // Entrées de l'utilisateur
            System.out.print("Email de l'utilisateur : ");
            String emailUtilisateur = scanner.nextLine();
            System.out.print("ID de la vente : ");
            int idVente = scanner.nextInt();
            System.out.print("Prix de l'offre : ");
            float prixOffre = scanner.nextFloat();
            System.out.print("Quantité : ");
            int quantite = scanner.nextInt();
            // Consommer le saut de ligne après les entiers
            scanner.nextLine(); 

            // Vérification du prix de départ 
            int typeMontante = VenteGetTypeMontante.getTypeMontante(connection, idVente);
            VerificationPrixDepart.verifiePrix(connection, idVente, prixOffre, typeMontante);
            // Vérification de TempsLimite
            int typeLimite = VenteGetTypeLimite.getTypeLimite(connection, idVente);
            VerificationTypeLimite.verifieTypeLimite(idVente, emailUtilisateur, typeLimite, connection);
            // Vérification du stock
            VerificationStock.verifieStock(idVente, emailUtilisateur, connection, quantite);
            // Vérification du temps limite
            VerificationTempsLimite.verifieTempsLimite(idVente, dateHeurOffre, connection, dateDernierOffre);
            // Ajout de l'offre dans la base de données
            AjouteOffre.ajouterUnOffre(idVente, dateHeurOffre, emailUtilisateur, prixOffre, quantite, connection, dateDernierOffre, typeLimite);
        
        } catch (SQLException e) {
            System.out.println("Erreur lors de l'ajout de l'offre : " + e.getMessage());
            // Affiche la stack trace pour plus d'informations en cas d'erreur
            e.printStackTrace(); 
        } catch (Exception e) {
            System.out.println("Erreur générale : " + e.getMessage());
            e.printStackTrace();
        }
    }

    public static void augmenterStock(Connection connection, Scanner scanner) {
        try {
            // Demander l'identifiant du produit
            System.out.print("Entrez l'ID du produit : ");
            int produitId = scanner.nextInt();

            // Demander la quantité à ajouter
            System.out.print("Entrez la quantité à ajouter au stock : ");
            int quantiteAjoutee = scanner.nextInt();

            if (quantiteAjoutee <= 0) {
                System.out.println("La quantité à ajouter doit être supérieure à zéro.");
                return;
            }

            // Requête SQL pour mettre à jour le stock
            String sql = "UPDATE Produit SET Stock = Stock + ? WHERE ProduitID = ?";
            try (PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
                preparedStatement.setInt(1, quantiteAjoutee);
                preparedStatement.setInt(2, produitId);

                int rowsUpdated = preparedStatement.executeUpdate();
                if (rowsUpdated > 0) {
                    System.out.println("Le stock a été mis à jour avec succès !");
                } else {
                    System.out.println("Produit non trouvé. Veuillez vérifier l'ID du produit.");
                }
            }

        } catch (SQLException e) {
            System.err.println("Erreur lors de la mise à jour du stock : " + e.getMessage());
        } catch (Exception e) {
            System.err.println("Erreur : " + e.getMessage());
        }
    }
    

    private static boolean verifierExistence(Connection connection, String table, String colonne, int valeur) throws SQLException {
        String sql = "SELECT COUNT(*) FROM " + table + " WHERE " + colonne + " = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, valeur);
            ResultSet rs = statement.executeQuery();
            rs.next();
            return rs.getInt(1) > 0;
        }
    }

    private static void afficherToutesLesTables(Connection connection) {
        String[] tables = {"Categorie", "Produit", "TypeOffre", "SalleDeVente", "Vente", "Offre", "Utilisateur", "Caracteristique", "Transaction", "Participation"};
        for (String table : tables) {
            afficherTable(connection, table);
        }
    }

    private static void afficherTable(Connection connection, String tableName) {
        String sql = "SELECT * FROM " + tableName;
        try (Statement statement = connection.createStatement();
            ResultSet resultSet = statement.executeQuery(sql)) {
            System.out.println("\n=== Contenu de la table " + tableName + " ===");
            ResultSetMetaData metaData = resultSet.getMetaData();
            int columnCount = metaData.getColumnCount();
            for (int i = 1; i <= columnCount; i++) {
                System.out.print(metaData.getColumnName(i) + "\t");
            }
            System.out.println();
            while (resultSet.next()) {
                for (int i = 1; i <= columnCount; i++) {
                    System.out.print(resultSet.getString(i) + "\t");
                }
                System.out.println();
            }
        } catch (SQLException e) {
            System.out.println("Erreur lors de l'affichage de la table " + tableName + " : " + e.getMessage());
        }
    }
}
