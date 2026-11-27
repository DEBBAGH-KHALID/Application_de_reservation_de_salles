package org.example;
import java.io.Serializable;
public class Utilisateur implements Serializable {
    public int id; public String nom, email, role;
    public Utilisateur(int id, String nom, String email, String role) {
        this.id = id; this.nom = nom; this.email = email; this.role = role;
    }
}
