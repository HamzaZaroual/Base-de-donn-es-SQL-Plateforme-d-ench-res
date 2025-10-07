import java.sql.*;

public class VerificationStock {
    public static void verifieStock(int idVente, String emailUtilisateur, Connection connection, int quantite) throws SQLException {
        // Requête pour récupérer le stock disponible du produit pour la vente
        String checkStockSql = "SELECT P.Stock FROM Produit P JOIN Vente V ON P.ProduitID = V.ProduitID WHERE V.VenteID = ?";
        try (PreparedStatement checkStockStmt = connection.prepareStatement(checkStockSql)) {
            checkStockStmt.setInt(1, idVente);
            ResultSet resultSet1 = checkStockStmt.executeQuery();
            if (resultSet1.next()) {
                int stockDisponible = resultSet1.getInt("Stock");
                // Vérifier si la dernière quantité dépasse le stock disponible
                if (quantite > stockDisponible) {
                    throw new SQLException("Erreur : La dernière quantité entrée dépasse le stock disponible.");
                }
        }
        }
    }
}
