import java.sql.*;

public class VenteGetTypeLimite {
    // Méthode statique pour obtenir le TypeLimite de la vente
    public static int getTypeLimite(Connection conn, int idVente) {
        int typeLimite = 0;
        String sql = "SELECT TypeLimite FROM TypeOffre WHERE TypeOffreID = (SELECT TypeOffreID FROM SalleDeVente WHERE SalleID = (SELECT SalleID FROM Vente WHERE VenteID = ?))";
        try (PreparedStatement checkTypeLimite = conn.prepareStatement(sql)) {
            // Set the VenteID parameter
            checkTypeLimite.setInt(1, idVente);
            // Exécution de la requête
            try (ResultSet resultatTypeLimite = checkTypeLimite.executeQuery()) {
                if (resultatTypeLimite.next()) {
                    typeLimite = resultatTypeLimite.getInt("TypeLimite");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return typeLimite;
    }
}
