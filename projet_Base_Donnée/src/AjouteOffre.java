import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.List;

public class AjouteOffre {
    public static void ajouterUnOffre(int idVente,Timestamp dateHeurOffre,String emailUtilisateur,float prixOffre,int quantite,Connection connection,List<Timestamp> dateDernierOffre,int typeLimite
    ) throws SQLException {
        String sqlInsertOffre = "INSERT INTO Offre (EmailUtilisateur, VenteID, PrixOffre, Quantite, DateHeure) VALUES (?, ?, ?, ?, SYSDATE)";
        String sqlCheckStock = "SELECT Stock FROM Produit WHERE ProduitID = (SELECT ProduitID FROM Vente WHERE VenteID = ?)";
        String sqlInsertTransaction = "INSERT INTO Transaction (TransactionID, ID_Utilisateur, ID_Vente, PrixFinal,QuantiteFinal, DateFin) VALUES (seq_transaction.NEXTVAL, ?, ?, ?,?, ?)";
        connection.setAutoCommit(false); // Désactiver l'auto-commit pour gérer manuellement la transaction
        try (PreparedStatement statementOffre = connection.prepareStatement(sqlInsertOffre)) {
            // Mise à jour du dernier enregistrement
            dateDernierOffre.set(0, dateHeurOffre);
            // Préparer l'insertion de l'offre
            statementOffre.setString(1, emailUtilisateur);
            statementOffre.setInt(2, idVente);
            statementOffre.setFloat(3, prixOffre);
            statementOffre.setFloat(4, quantite);
            // Exécuter l'insertion
            int lignesAjoutees = statementOffre.executeUpdate();
            if (lignesAjoutees > 0) {
                // Vérifier si l'offre est non réversible
                if (typeLimite ==0){
                    // Vérifier le stock actuel
                    try (PreparedStatement statementStock = connection.prepareStatement(sqlCheckStock)) {
                        statementStock.setInt(1, idVente);
                        try (ResultSet resultStock = statementStock.executeQuery()) {
                            if (resultStock.next()) {
                                int stockActuel = resultStock.getInt("Stock");
                                int nouveauStock = stockActuel - (int) quantite;
                                if (nouveauStock < 0) {
                                    System.out.println("Erreur : Stock insuffisant.");
                                    connection.rollback();
                                    return;
                                }
                                // Insérer la transaction
                                try (PreparedStatement statementTransaction = connection.prepareStatement(sqlInsertTransaction)) {
                                    statementTransaction.setString(1, emailUtilisateur);
                                    statementTransaction.setInt(2, idVente);
                                    statementTransaction.setFloat(3, prixOffre);
                                    statementTransaction.setInt(4, quantite);
                                    statementTransaction.setTimestamp(5, dateHeurOffre);
                                    int lignesAjouteesTransaction = statementTransaction.executeUpdate();
                                    if (lignesAjouteesTransaction > 0) {
                                        System.out.println("Transaction ajoutée avec succès !");
                                        // Mettre à jour le stock
                                        StockModifier.updateProductStock(connection, idVente, nouveauStock);
                                        connection.commit();
                                    } else {
                                        System.out.println("Échec de l'ajout de la transaction.");
                                        connection.rollback();
                                    }
                                }
                            } else {
                                System.out.println("Produit non trouvé.");
                                connection.rollback();
                            }
                        }
                    }
                } else {
                    // Si l'offre est réversible, valider uniquement l'ajout de l'offre
                    connection.commit();
                }
            } else {
                System.out.println("Échec de l'ajout de l'offre.");
                connection.rollback();
            }
        } catch (SQLException e) {
            connection.rollback(); // Annuler les modifications en cas d'erreur
            throw e; // Renvoyer l'exception pour un traitement ultérieur
        }
    }
}
