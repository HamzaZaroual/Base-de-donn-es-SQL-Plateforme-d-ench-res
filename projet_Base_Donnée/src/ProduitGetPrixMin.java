import java.sql.*;

public class ProduitGetPrixMin {
    // Méthode statique pour obtenir le prixMIn d'un offre
    public static float getPrixMin(Connection conn, int idVente) {
        float prixMin = 0;
        String sql = "SELECT PrixMIn FROM Produit WHERE ProduitID = (SELECT ProduitID FROM Vente WHERE VenteID = ?)";
        try (PreparedStatement checkTypeLimite = conn.prepareStatement(sql)) {
            // Set the VenteID parameter
            checkTypeLimite.setInt(1, idVente);
            // Exécution de la requête
            try (ResultSet resultatTypeLimite = checkTypeLimite.executeQuery()) {
                if (resultatTypeLimite.next()) {
                    prixMin = resultatTypeLimite.getFloat("PrixMin");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return prixMin;
    }
}
