import java.sql.*;

public class VenteGetDateHeureDebut {
    // Méthode statique pour obtenir le DateDebute de la vente
    public static Timestamp getDateDebute(Connection conn, int idVente) {
        Timestamp dateDebut = null;
        String sql = "SELECT DateHeureDebut FROM Vente WHERE VenteID = ?";
        try (PreparedStatement checkDateDebute = conn.prepareStatement(sql)) {
            // Set the VenteID parameter
            checkDateDebute.setInt(1, idVente);
            // Exécution de la requête
            try (ResultSet resultatDateDebute = checkDateDebute.executeQuery()) {
                if (resultatDateDebute.next()) {
                    dateDebut = resultatDateDebute.getTimestamp("DateHeureDebut");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return dateDebut;
    }
}
