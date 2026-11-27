package org.example;
import java.io.*;
import java.net.*;

public class ReservationClient {
    private Socket socket;
    private ObjectOutputStream out;
    private ObjectInputStream in;

    public ReservationClient(String host, int port) throws IOException {
        socket = new Socket(host, port);
        out = new ObjectOutputStream(socket.getOutputStream());
        in = new ObjectInputStream(socket.getInputStream());
    }

    public synchronized Response send(Request req) {
        try {
            out.writeObject(req);
            out.flush();
            return (Response) in.readObject();
        } catch (Exception e) {   // perte de connexion
            return new Response(false, "Connexion perdue avec le serveur", null);
        }
    }
}
