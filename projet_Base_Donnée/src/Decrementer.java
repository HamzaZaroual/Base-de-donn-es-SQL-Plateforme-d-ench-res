import java.sql.*;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class Decrementer {
    public static void decroitValeurPrixDepart(Connection connection, int ID_Vente) {
        ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);
        String sql = "SELECT PrixDepart FROM Vente WHERE VenteID = ?";
        try (PreparedStatement check = connection.prepareStatement(sql)) {
            check.setInt(1, ID_Vente);
            ResultSet resultat = check.executeQuery();
            if (resultat.next()) {
                int[] valeurWrapper = { resultat.getInt("PrixDepart") };
                // Définir une tâche répétée
                Runnable decrementTask = () -> {
                    System.out.println("Here decremente : "+ valeurWrapper[0]);
                    if (valeurWrapper[0] >= 10) {
                        String modifieValeur = "UPDATE Vente SET PrixDepart = ? WHERE VenteID = ?";
                        valeurWrapper[0] = valeurWrapper[0] - 10;
                        try (PreparedStatement update = connection.prepareStatement(modifieValeur)) {
                            update.setInt(1, valeurWrapper[0]);
                            update.setInt(2, ID_Vente);
                            update.executeUpdate();
                        } catch (SQLException e) {
                            e.printStackTrace();
                        }
                    } else {
                        System.out.println("La valeur ne peut pas descendre plus bas.");
                        scheduler.shutdown();
                    }
                };
                // Planifier la tâche pour s'exécuter chaque minute
                scheduler.scheduleAtFixedRate(decrementTask, 0, 1, TimeUnit.MINUTES);
            } else {
                System.out.println("Aucune entrée trouvée pour VenteID : " + ID_Vente);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
