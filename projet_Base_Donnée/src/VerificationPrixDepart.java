import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class VerificationPrixDepart {
    public static void verifiePrix(Connection connection, int idVente, float prixOffre, int typeMontante) throws SQLException {
        // Obtenir le prix maximum de l'offre et le prix de départ
        String checkMaxOffreSQL = "SELECT COALESCE(MAX(PrixOffre), 0) AS PrixMax FROM Offre WHERE VenteID = ?";
        String checkPrixDepartSQL = "SELECT PrixDepart FROM Vente WHERE VenteID = ?";
        float prixProduit = ProduitGetPrixMin.getPrixMin(connection, idVente);
        try (PreparedStatement checkMax = connection.prepareStatement(checkMaxOffreSQL);PreparedStatement checkPrixDepart = connection.prepareStatement(checkPrixDepartSQL)) {
            // Préparer les requêtes
            checkMax.setInt(1, idVente);
            checkPrixDepart.setInt(1, idVente);
            // Exécuter les requêtes
            try (ResultSet resultPrixDepart = checkPrixDepart.executeQuery();ResultSet resultMaxOffre = checkMax.executeQuery()) {
                if (resultPrixDepart.next() && resultMaxOffre.next()) {// !!!!
                    float maxOffre = resultMaxOffre.getFloat("PrixMax");
                    float prixDepart = resultPrixDepart.getFloat("PrixDepart");
                    float seuil = Math.max(maxOffre, prixProduit);
                    seuil = Math.max(seuil, prixDepart);
                    int typeRevocable = VenteGetTypeRevocable.getTypeRevocable(connection, idVente);
                    prixProduit = ProduitGetPrixMin.getPrixMin(connection, idVente);
                    if ((typeMontante == 1 && prixOffre < seuil)) {
                        throw new IllegalArgumentException("Erreur : Veuillez proposer un prix supérieur à " + seuil);
                    }if ( (typeMontante==0) && ((typeRevocable == 1 && prixOffre < prixProduit))){
                        throw new IllegalArgumentException("Erreur : Veuillez proposer un prix supérieur à " + prixProduit);
                    }
                } else {
                    throw new SQLException("Erreur : Informations manquantes sur la vente ou le produit.");
                }
            }
        }
    }
}
