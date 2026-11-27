package org.example;
import java.io.Serializable;
public class Reservation implements Serializable {
    public int id, idUtilisateur, idSalle;
    public String date, heureDebut, heureFin, motif, statut; // date: yyyy-MM-dd, heure: HH:mm
    public Reservation() {}
}
