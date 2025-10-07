import java.sql.*;

public class VenteGetTempsLimite {
    // Méthode statique pour obtenir le TempsLimite de la vente
    public static int getTempsLimite(Connection conn, int idVente) {
        int tempsLimite = 0;
        String sql = "SELECT TempLimite FROM TypeOffre WHERE TypeOffreID = (SELECT TypeOffreID FROM SalleDeVente WHERE SalleID = (SELECT SalleID FROM Vente WHERE VenteID = ?))";
        try (PreparedStatement checkTempsLimite = conn.prepareStatement(sql)) {
            // Set the VenteID parameter
            checkTempsLimite.setInt(1, idVente);
            // Exécution de la requête
            try (ResultSet resultatTempsLimite = checkTempsLimite.executeQuery()) {
                if (resultatTempsLimite.next()) {
                    tempsLimite = resultatTempsLimite.getInt("TempLimite");
                }
            } catch (SQLException e) {
                System.err.println("Erreur lors de l'exécution de la requête : " + e.getMessage());
            }
        } catch (SQLException e) {
            System.err.println("Erreur lors de la préparation de la requête : " + e.getMessage());
        }
        return tempsLimite;
    }
}
