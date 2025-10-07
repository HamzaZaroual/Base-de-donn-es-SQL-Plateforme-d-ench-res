import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Scanner;
import java.util.List;

public class VerificationTypeLimite {
    public static void verifieTypeLimite(int idVente, String emailUtilisateur,int typeLimite, Connection connection)  throws SQLException, IllegalArgumentException{
        if (typeLimite == 1) {
            // on calcule le nombre de fois que l'utilisateur à proposer des offres
            String checkCountsql = "SELECT COUNT(*) AS counting FROM Offre WHERE EmailUtilisateur = ? AND VenteID = ?";
            try (PreparedStatement checkCount = connection.prepareStatement(checkCountsql)) {
                checkCount.setString(1, emailUtilisateur); // Sécuriser le paramètre
                checkCount.setInt(2, idVente);
                ResultSet resultSetCount = checkCount.executeQuery();
                if (resultSetCount.next()) {
                    int count = resultSetCount.getInt("counting");
                    if (count > 0) {
                        throw new IllegalArgumentException("Erreur : Tu n'es plus capable de proposer une offre.");
                    }
                }
            }
        }
    }
}
