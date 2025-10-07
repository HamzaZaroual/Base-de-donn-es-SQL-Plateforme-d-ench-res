import java.sql.*;

public class StockModifier {
    // Méthode pour mettre à jour le stock du produit à partir du VenteID
    public static void updateProductStock(Connection connection, int venteId, int nouveauStock) throws SQLException {
        // Requête pour récupérer le ProduitID à partir de la VenteID
        String commandProduitID = "SELECT ProduitID FROM Vente WHERE VenteID = ?";
        // Utilisation du try-with-resources pour gérer les ressources
        try (PreparedStatement checkProduitID = connection.prepareStatement(commandProduitID)) {
            checkProduitID.setInt(1, venteId);
            // Exécution de la requête pour obtenir le ProduitID
            try (ResultSet rs = checkProduitID.executeQuery()) {
                if (rs.next()) {
                    int produitID = rs.getInt("ProduitID");
                    // Requête pour mettre à jour le stock du produit
                    String updateStock = "UPDATE Produit SET Stock = ? WHERE ProduitID = ?";
                    try (PreparedStatement checkUpdate = connection.prepareStatement(updateStock)) {
                        // Nouveau stock
                        checkUpdate.setInt(1, nouveauStock);  
                        // ProduitID
                        checkUpdate.setInt(2, produitID);  
                        // Exécution de la mise à jour
                        int rowsUpdated = checkUpdate.executeUpdate();
                        
                        if (rowsUpdated > 0) {
                            System.out.println("Stock mis à jour pour ProduitID : " + produitID);
                        } else {
                            throw new SQLException("Échec de la mise à jour du stock pour ProduitID : " + produitID);
                        }
                    }
                }else {
                    throw new SQLException("Aucun produit trouvé pour VenteID : " + venteId);
                }
            }
        }
    }
}
