package org.example;
import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) throws Exception {
        // demarre le serveur automatiquement (si le port 5000 est deja pris, on ignore)
        Thread serveur = new Thread(() -> {
            try { ReservationServer.main(null); }
            catch (Exception e) { /* serveur deja lance ailleurs */ }
        });
        serveur.setDaemon(true);
        serveur.start();
        Thread.sleep(500);   // laisse le temps au serveur de demarrer

        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}