import java.sql.*;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

public class VenteOffreValidator {
    // Cette classe permet de valider la dernière offre s'il n'y a pas de limite de temps
    public static void validateLastOffer(Connection connection, int venteId) throws SQLException {
        // Requête pour récupérer la dernière offre entrante
        String lastOfferQuery = "SELECT DateHeure, EmailUtilisateur, Quantite, PrixOffre FROM Offre WHERE VenteID = ? ORDER BY DateHeure DESC FETCH FIRST 1 ROWS ONLY";
        try (PreparedStatement stmt = connection.prepareStatement(lastOfferQuery)) {
            stmt.setInt(1, venteId);
            try (ResultSet rs = stmt.executeQuery()) {
                // Vérifier si cette vente a déjà reçu une offre
                if (rs.next()) {
                    String emailUtilisateur = rs.getString("EmailUtilisateur");
                    float lastOfferPrice = rs.getFloat("PrixOffre");
                    int lastQuantite = rs.getInt("Quantite");
                    LocalDateTime lastOfferTime = rs.getTimestamp("DateHeure").toLocalDateTime();
                    // Calculer le temps passé depuis la dernière offre
                    LocalDateTime now = LocalDateTime.now();
                    long minutesElapsed = ChronoUnit.MINUTES.between(lastOfferTime, now);
                    // Si 10 minutes se sont écoulées, valider la dernière offre
                    if (minutesElapsed >= 10) {
                        System.out.println("10 minutes sans nouvelle offre, validation de la dernière offre.");
                        // Ajouter cette offre à la transaction
                        String insertTransactionQuery = "INSERT INTO Transaction (TransactionID, ID_Utilisateur, ID_Vente, PrixFinal, QuantiteFinal, DateFin) VALUES (seq_transaction.NEXTVAL, ?, ?, ?, ?, ?)";
                        try (PreparedStatement insertStmt = connection.prepareStatement(insertTransactionQuery)) {
                            // ID_Utilisateur
                            insertStmt.setString(1, emailUtilisateur);
                            // ID_Vente
                            insertStmt.setInt(2, venteId);
                            // PrixFinal
                            insertStmt.setFloat(3, lastOfferPrice);
                            // Quantité finale achetée
                            insertStmt.setInt(4, lastQuantite);
                            // DateFin
                            insertStmt.setTimestamp(5, Timestamp.valueOf(now));
                            int rowsInserted = insertStmt.executeUpdate();
                            if (rowsInserted > 0) {
                                System.out.println("Dernière offre validée pour VenteID : " + venteId);
                                // Mettre à jour le stock
                                String sqlCheckStock = "SELECT Stock FROM Produit WHERE ProduitID = (SELECT ProduitID FROM Vente WHERE VenteID = ?)";
                                try (PreparedStatement checkStockStmt = connection.prepareStatement(sqlCheckStock)) {
                                    checkStockStmt.setInt(1, venteId);
                                    try (ResultSet rsStock = checkStockStmt.executeQuery()) {
                                        if (rsStock.next()) {
                                            int currentStock = rsStock.getInt("Stock");
                                            int newStock = currentStock - lastQuantite;
                                            
                                            // Mise à jour du stock
                                            StockModifier.updateProductStock(connection, venteId, newStock);
                                        } else {
                                            System.out.println("Produit introuvable pour VenteID : " + venteId);
                                        }
                                    }
                                }
                            } else {
                                System.out.println("Erreur lors de la validation de l'offre.");
                            }
                        }
                    } else {
                        System.out.println("Moins de 10 minutes écoulées depuis la dernière offre.");
                    }
                } else {
                    System.out.println("Aucune offre trouvée pour VenteID : " + venteId);
                }
            }
        }
    }
}
