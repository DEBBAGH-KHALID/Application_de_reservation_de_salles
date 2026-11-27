package org.example;
import java.io.InputStream;
import java.sql.*;
import java.util.*;

public class DatabaseConnection {
    private static final Properties props = new Properties();

    static {
        try (InputStream in = DatabaseConnection.class.getResourceAsStream("/db.properties")) {
            props.load(in);
        } catch (Exception e) {
            throw new RuntimeException("Impossible de lire db.properties", e);
        }
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(
                props.getProperty("db.url"),
                props.getProperty("db.user"),
                props.getProperty("db.password"));
    }

    public static org.example.Utilisateur login(String email, String mdp) throws SQLException {
        String sql = "SELECT * FROM Utilisateur WHERE email=? AND motDePasse=?";
        try (Connection c = getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, email); ps.setString(2, mdp);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return new org.example.Utilisateur(rs.getInt("id"), rs.getString("nom"), rs.getString("email"), rs.getString("role"));
        }
        return null;
    }

    // ---------- SALLES ----------
    public static ArrayList<org.example.Salle> getSalles() throws SQLException {
        ArrayList<org.example.Salle> l = new ArrayList<>();
        try (Connection c = getConnection(); Statement st = c.createStatement()) {
            ResultSet rs = st.executeQuery("SELECT * FROM Salle");
            while (rs.next()) l.add(new org.example.Salle(rs.getInt("id"), rs.getString("nom"), rs.getString("type"), rs.getInt("capacite"), rs.getBoolean("disponible")));
        }
        return l;
    }
    public static void ajouterSalle(org.example.Salle s) throws SQLException {
        try (Connection c = getConnection(); PreparedStatement ps = c.prepareStatement("INSERT INTO Salle(nom,type,capacite,disponible) VALUES(?,?,?,?)")) {
            ps.setString(1, s.nom); ps.setString(2, s.type); ps.setInt(3, s.capacite); ps.setBoolean(4, s.disponible);
            ps.executeUpdate();
        }
    }
    public static void modifierSalle(org.example.Salle s) throws SQLException {
        try (Connection c = getConnection(); PreparedStatement ps = c.prepareStatement("UPDATE Salle SET nom=?,type=?,capacite=?,disponible=? WHERE id=?")) {
            ps.setString(1, s.nom); ps.setString(2, s.type); ps.setInt(3, s.capacite); ps.setBoolean(4, s.disponible); ps.setInt(5, s.id);
            ps.executeUpdate();
        }
    }
    public static void supprimerSalle(int id) throws SQLException {
        try (Connection c = getConnection(); PreparedStatement ps = c.prepareStatement("DELETE FROM Salle WHERE id=?")) {
            ps.setInt(1, id); ps.executeUpdate();
        }
    }

    // ---------- RESERVATIONS (CRUD) ----------
    public static ArrayList<org.example.Reservation> getReservations() throws SQLException {
        ArrayList<org.example.Reservation> l = new ArrayList<>();
        try (Connection c = getConnection(); Statement st = c.createStatement()) {
            ResultSet rs = st.executeQuery("SELECT * FROM Reservation ORDER BY date, heureDebut");
            while (rs.next()) {
                org.example.Reservation r = new org.example.Reservation();
                r.id = rs.getInt("id"); r.idUtilisateur = rs.getInt("idUtilisateur"); r.idSalle = rs.getInt("idSalle");
                r.date = rs.getString("date");
                r.heureDebut = rs.getString("heureDebut").substring(0, 5);
                r.heureFin = rs.getString("heureFin").substring(0, 5);
                r.motif = rs.getString("motif"); r.statut = rs.getString("statut");
                l.add(r);
            }
        }
        return l;
    }

    // verification des conflits directement dans la base
    private static boolean conflit(Connection c, org.example.Reservation r, int excludeId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM Reservation WHERE idSalle=? AND date=? AND statut='CONFIRMEE' "
                + "AND heureDebut < ? AND heureFin > ? AND id <> ?";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, r.idSalle); ps.setString(2, r.date);
            ps.setString(3, r.heureFin); ps.setString(4, r.heureDebut); ps.setInt(5, excludeId);
            ResultSet rs = ps.executeQuery(); rs.next();
            return rs.getInt(1) > 0;
        }
    }

    // synchronized : un seul thread a la fois fait "verifier + inserer"
    public static synchronized String ajouterReservation(org.example.Reservation r) throws SQLException {
        try (Connection c = getConnection()) {
            if (conflit(c, r, 0)) return "Salle indisponible sur ce creneau";
            String sql = "INSERT INTO Reservation(idUtilisateur,idSalle,date,heureDebut,heureFin,motif,statut) VALUES(?,?,?,?,?,?,'CONFIRMEE')";
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                ps.setInt(1, r.idUtilisateur); ps.setInt(2, r.idSalle); ps.setString(3, r.date);
                ps.setString(4, r.heureDebut); ps.setString(5, r.heureFin); ps.setString(6, r.motif);
                ps.executeUpdate();
            }
        }
        return "OK";
    }

    public static synchronized String modifierReservation(org.example.Reservation r) throws SQLException {
        try (Connection c = getConnection()) {
            if (conflit(c, r, r.id)) return "Salle indisponible sur ce creneau";
            String sql = "UPDATE Reservation SET idSalle=?,date=?,heureDebut=?,heureFin=?,motif=? WHERE id=?";
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                ps.setInt(1, r.idSalle); ps.setString(2, r.date); ps.setString(3, r.heureDebut);
                ps.setString(4, r.heureFin); ps.setString(5, r.motif); ps.setInt(6, r.id);
                ps.executeUpdate();
            }
        }
        return "OK";
    }

    public static synchronized void annulerReservation(int id) throws SQLException {
        try (Connection c = getConnection(); PreparedStatement ps = c.prepareStatement("UPDATE Reservation SET statut='ANNULEE' WHERE id=?")) {
            ps.setInt(1, id); ps.executeUpdate();
        }
    }
}