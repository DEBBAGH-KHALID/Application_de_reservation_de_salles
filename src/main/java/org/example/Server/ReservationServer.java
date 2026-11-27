package org.example;
import java.net.*;

public class ReservationServer {
    public static void main(String[] args) throws Exception {
        ServerSocket ss = new ServerSocket(5000);
        System.out.println("Serveur demarre sur le port 5000");
        while (true) {
            Socket s = ss.accept();                       // attend un client
            new Thread(new ClientHandler(s)).start();     // un thread par client
        }
    }
}
