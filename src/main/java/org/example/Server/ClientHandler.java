package org.example;
import java.io.*;
import java.net.*;

public class ClientHandler implements Runnable {
    private Socket socket;
    private String user = "inconnu";

    public ClientHandler(Socket socket) { this.socket = socket; }

    public void run() {
        try (ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream());
             ObjectInputStream in = new ObjectInputStream(socket.getInputStream())) {
            while (true) {
                Request req = (Request) in.readObject();
                Response res = traiter(req);
                FileUtil.log(user, req.action, res.ok ? "SUCCES" : "ECHEC: " + res.message);
                out.writeObject(res);
                out.flush();
                out.reset();
            }
        } catch (EOFException e) {
            System.out.println("Client deconnecte");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private Response traiter(Request req) {
        try {
            switch (req.action) {
                case "LOGIN":
                    String[] d = (String[]) req.data;
                    Utilisateur u = DatabaseConnection.login(d[0], d[1]);
                    if (u == null) return new Response(false, "Email ou mot de passe incorrect", null);
                    user = u.email;
                    return new Response(true, "OK", u);
                case "SALLES":
                    return new Response(true, "OK", DatabaseConnection.getSalles());
                case "LIST":
                    return new Response(true, "OK", DatabaseConnection.getReservations());
                case "ADD": {
                    String m = DatabaseConnection.ajouterReservation((Reservation) req.data);
                    return new Response(m.equals("OK"), m, null);
                }
                case "UPDATE": {
                    String m = DatabaseConnection.modifierReservation((Reservation) req.data);
                    return new Response(m.equals("OK"), m, null);
                }
                case "CANCEL":
                    DatabaseConnection.annulerReservation((Integer) req.data);
                    return new Response(true, "OK", null);
                case "ADD_SALLE":
                    DatabaseConnection.ajouterSalle((Salle) req.data);
                    return new Response(true, "OK", null);
                case "UPDATE_SALLE":
                    DatabaseConnection.modifierSalle((Salle) req.data);
                    return new Response(true, "OK", null);
                case "DELETE_SALLE":
                    DatabaseConnection.supprimerSalle((Integer) req.data);
                    return new Response(true, "OK", null);
                default:
                    return new Response(false, "Action inconnue", null);
            }
        } catch (Exception e) {
            return new Response(false, "Erreur: " + e.getMessage(), null);
        }
    }
}