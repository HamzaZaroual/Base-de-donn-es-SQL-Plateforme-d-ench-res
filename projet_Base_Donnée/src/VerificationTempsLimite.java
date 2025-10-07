import java.sql.*;
import java.util.List;

public class VerificationTempsLimite {
    public static void verifieTempsLimite(int idVente, Timestamp dateHeurOffre, Connection connection, List<Timestamp> dateDernierOffre) throws SQLException {
        // Récupere DateHeurDebut
        Timestamp  dateHeureDebut = VenteGetDateHeureDebut.getDateDebute(connection, idVente);
        // Récupére  tempslimite
        int tempLimite = VenteGetTempsLimite.getTempsLimite(connection, idVente);
        if (tempLimite > -1) {
            // Convertir TempLimite en millisecondes
            long tempLimiteMillis = (long) tempLimite * 60*1000;
            // Calculer la différence entre dateHeurOffre et dateHeureDebut
            long differenceMillis = dateHeurOffre.getTime() - dateHeureDebut.getTime();
            if (differenceMillis > tempLimiteMillis) {
                VenteOffreValidator.validateLastOffer(connection, idVente);
                throw new SQLException("Erreur : date non compatible avec la limite de temps !");
            }
        }else {
            // Si le type de limite n'est pas 1, on vérifie que  le délai par rapport à la dernière offre ne dépasse pas 10 minute
            if (dateDernierOffre != null && !dateDernierOffre.isEmpty() && dateDernierOffre.get(0) != null) {
                long differenceMillis = dateHeurOffre.getTime() - dateDernierOffre.get(0).getTime();
                if (differenceMillis > 10 * 60 * 1000) { // 10 minutes en millisecondes
                    VenteOffreValidator.validateLastOffer(connection, idVente);
                    throw new SQLException("Erreur : date non compatible avec la dernière offre !");
                }
            }
        }
    }
}
