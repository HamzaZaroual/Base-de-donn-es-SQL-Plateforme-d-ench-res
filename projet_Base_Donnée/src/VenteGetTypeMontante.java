import java.sql.*;

public class VenteGetTypeMontante {
    // Méthode statique pour obtenir le TypeMontante de la vente
    public static int getTypeMontante(Connection conn, int idVente) {
        int typeMontante = 0;
        String sql = "SELECT TypeMontante FROM TypeOffre WHERE TypeOffreID = (SELECT TypeOffreID FROM SalleDeVente WHERE SalleID = (SELECT SalleID FROM Vente WHERE VenteID = ?))";
        try (PreparedStatement checkTypeMontante = conn.prepareStatement(sql)) {
            // Set the VenteID parameter
            checkTypeMontante.setInt(1, idVente);
            // Exécution de la requête
            try (ResultSet resultatTypeMontante = checkTypeMontante.executeQuery()) {
                if (resultatTypeMontante.next()) {
                    typeMontante = resultatTypeMontante.getString("TypeMontante").equals("1") ? 1 : 0;;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return typeMontante;
    }
}
