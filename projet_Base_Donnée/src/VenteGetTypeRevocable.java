import java.sql.*;

public class VenteGetTypeRevocable {
    // Méthode statique pour obtenir le TypeRevocable de la vente
    public static int getTypeRevocable(Connection conn, int idVente) {
        int typeRevocable = 0;
        String sql = "SELECT TypeRevocable FROM TypeOffre WHERE TypeOffreID = (SELECT TypeOffreID FROM SalleDeVente WHERE SalleID = (SELECT SalleID FROM Vente WHERE VenteID = ?))";
        try (PreparedStatement checkTypeRevocable = conn.prepareStatement(sql)) {
            // Set the VenteID parameter
            checkTypeRevocable.setInt(1, idVente);
            // Exécution de la requête
            try (ResultSet resultatTypeRevocable = checkTypeRevocable.executeQuery()) {
                if (resultatTypeRevocable.next()) {
                    typeRevocable = resultatTypeRevocable.getString("TypeRevocable").equals("1") ? 1 : 0;;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return typeRevocable;
    }
}
