import java.sql.*;

public class VenteGetVenteID {
    // Méthode statique pour obtenir le nombre de VenteID distincts
    public static int getVenteIDCount(Connection conn) {
        int venteIDCount = 0;
        String sql = "SELECT COUNT(DISTINCT VenteID) AS IdCount FROM Vente";
        try (PreparedStatement checkVenteID = conn.prepareStatement(sql)) {
            // Exécution de la requête
            try (ResultSet resultat = checkVenteID.executeQuery()) {
                if (resultat.next()) {
                    venteIDCount = resultat.getInt("IdCount");  // Récupère le nombre de VenteID distincts
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return venteIDCount;
    }
}
