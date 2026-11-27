package org.example;
import java.io.*;
import java.time.LocalDateTime;
import java.util.*;

public class FileUtil {
    // logs.txt : date, utilisateur, operation, resultat
    public static synchronized void log(String user, String operation, String resultat) {
        try (PrintWriter pw = new PrintWriter(new FileWriter("logs.txt", true))) {
            pw.println(LocalDateTime.now() + " | " + user + " | " + operation + " | " + resultat);
        } catch (IOException e) { e.printStackTrace(); }
    }

    public static void exportCSV(List<Reservation> l, String path) throws IOException {
        try (PrintWriter pw = new PrintWriter(new FileWriter(path))) {
            pw.println("id,idUtilisateur,idSalle,date,heureDebut,heureFin,motif,statut");
            for (Reservation r : l)
                pw.println(r.id + "," + r.idUtilisateur + "," + r.idSalle + "," + r.date + "," + r.heureDebut + "," + r.heureFin + "," + r.motif + "," + r.statut);
        }
    }

    public static void saveBinary(ArrayList<Reservation> l, String path) throws IOException {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(path))) { oos.writeObject(l); }
    }


    public static ArrayList<Reservation> readBinary(String path) throws IOException, ClassNotFoundException {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(path))) {
            return (ArrayList<Reservation>) ois.readObject();
        }
    }
}
