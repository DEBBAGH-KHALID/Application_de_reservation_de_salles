package org.example;
import java.io.Serializable;
public class Salle implements Serializable {
    public int id, capacite; public String nom, type; public boolean disponible;
    public Salle(int id, String nom, String type, int capacite, boolean disponible) {
        this.id = id; this.nom = nom; this.type = type; this.capacite = capacite; this.disponible = disponible;
    }
}
