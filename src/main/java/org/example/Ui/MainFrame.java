package org.example;
import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.util.*;
import java.util.function.Consumer;

public class MainFrame extends JFrame {
    ReservationClient client;
    Utilisateur user;
    ArrayList<Reservation> reservations = new ArrayList<>();
    ArrayList<Salle> salles = new ArrayList<>();

    // Dashboard
    JLabel stats = new JLabel("...");
    // Reservations
    DefaultTableModel resModel = new DefaultTableModel(
            new String[]{"ID", "User", "Salle", "Date", "Debut", "Fin", "Motif", "Statut"}, 0);
    JTable resTable = new JTable(resModel);
    TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(resModel);
    JTextField fSalle = new JTextField(3), fDate = new JTextField(8), fDebut = new JTextField(5),
            fFin = new JTextField(5), fMotif = new JTextField(10), fSearch = new JTextField(8);
    // Salles (admin)
    DefaultTableModel salModel = new DefaultTableModel(new String[]{"ID", "Nom", "Type", "Capacite", "Dispo"}, 0);
    JTable salTable = new JTable(salModel);
    JTextField sNom = new JTextField(8), sType = new JTextField(8), sCap = new JTextField(4);

    public MainFrame(ReservationClient client, Utilisateur user) {
        this.client = client; this.user = user;
        setTitle("Reservations - " + user.nom + " (" + user.role + ")");
        setSize(800, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JTabbedPane tabs = new JTabbedPane();
        tabs.add("Tableau de bord", new JPanel(new FlowLayout()) {{ add(stats); }});
        tabs.add("Reservations", buildReservationPanel());
        if (user.role.equals("ADMIN")) tabs.add("Salles (admin)", buildSallePanel());
        add(tabs);
        rafraichir();
    }

    // ---------- appel reseau SANS bloquer l'interface ----------
    void async(Request req, Consumer<Response> callback) {
        new SwingWorker<Response, Void>() {
            protected Response doInBackground() { return client.send(req); }
            protected void done() {
                try {
                    Response r = get();
                    if (!r.ok && r.message.startsWith("Connexion perdue"))
                        JOptionPane.showMessageDialog(MainFrame.this, r.message);
                    callback.accept(r);
                } catch (Exception e) { e.printStackTrace(); }
            }
        }.execute();
    }

    @SuppressWarnings("unchecked")
    void rafraichir() {
        async(new Request("SALLES", null), r -> {
            if (!r.ok) return;
            salles = (ArrayList<Salle>) r.data;
            salModel.setRowCount(0);
            for (Salle s : salles) salModel.addRow(new Object[]{s.id, s.nom, s.type, s.capacite, s.disponible});
            async(new Request("LIST", null), r2 -> {
                if (!r2.ok) return;
                reservations = (ArrayList<Reservation>) r2.data;
                resModel.setRowCount(0);
                int conf = 0;
                for (Reservation x : reservations) {
                    resModel.addRow(new Object[]{x.id, x.idUtilisateur, x.idSalle, x.date, x.heureDebut, x.heureFin, x.motif, x.statut});
                    if (x.statut.equals("CONFIRMEE")) conf++;
                }
                stats.setText("Reservations : " + reservations.size() + "  |  Confirmees : " + conf
                        + "  |  Annulees : " + (reservations.size() - conf) + "  |  Salles : " + salles.size());
            });
        });
    }

    Reservation lireFormulaire() {
        Reservation r = new Reservation();
        r.idUtilisateur = user.id;
        r.idSalle = Integer.parseInt(fSalle.getText().trim());
        r.date = fDate.getText().trim(); r.heureDebut = fDebut.getText().trim();
        r.heureFin = fFin.getText().trim(); r.motif = fMotif.getText().trim();
        return r;
    }

    JPanel buildReservationPanel() {
        JPanel p = new JPanel(new BorderLayout());
        resTable.setRowSorter(sorter);
        resTable.getSelectionModel().addListSelectionListener(e -> {
            int i = resTable.getSelectedRow(); if (i < 0) return;
            i = resTable.convertRowIndexToModel(i);
            fSalle.setText(resModel.getValueAt(i, 2).toString()); fDate.setText(resModel.getValueAt(i, 3).toString());
            fDebut.setText(resModel.getValueAt(i, 4).toString()); fFin.setText(resModel.getValueAt(i, 5).toString());
            fMotif.setText(String.valueOf(resModel.getValueAt(i, 6)));
        });

        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT));
        form.add(new JLabel("Salle id")); form.add(fSalle);
        form.add(new JLabel("Date (yyyy-MM-dd)")); form.add(fDate);
        form.add(new JLabel("Debut")); form.add(fDebut);
        form.add(new JLabel("Fin")); form.add(fFin);
        form.add(new JLabel("Motif")); form.add(fMotif);

        JButton add = new JButton("Ajouter"), upd = new JButton("Modifier"), del = new JButton("Supprimer"),
                search = new JButton("Rechercher"), csv = new JButton("Export CSV"),
                save = new JButton("Sauver .bin"), read = new JButton("Lire .bin");

        add.addActionListener(e -> {
            try {
                async(new Request("ADD", lireFormulaire()), r -> { msg(r); rafraichir(); });
            } catch (Exception ex) { JOptionPane.showMessageDialog(this, "Champs invalides"); }
        });
        upd.addActionListener(e -> {
            int i = resTable.getSelectedRow(); if (i < 0) return;
            try {
                Reservation r = lireFormulaire();
                r.id = (int) resModel.getValueAt(resTable.convertRowIndexToModel(i), 0);
                async(new Request("UPDATE", r), x -> { msg(x); rafraichir(); });
            } catch (Exception ex) { JOptionPane.showMessageDialog(this, "Champs invalides"); }
        });
        del.addActionListener(e -> {
            int i = resTable.getSelectedRow(); if (i < 0) return;
            int id = (int) resModel.getValueAt(resTable.convertRowIndexToModel(i), 0);
            async(new Request("CANCEL", id), r -> { msg(r); rafraichir(); });
        });
        search.addActionListener(e -> sorter.setRowFilter(
                fSearch.getText().isEmpty() ? null : RowFilter.regexFilter("(?i)" + fSearch.getText())));
        csv.addActionListener(e -> {
            String path = choisir("reservations.csv", true);
            if (path != null) fichier(() -> FileUtil.exportCSV(reservations, path), "CSV exporte :\n" + path);
        });
        save.addActionListener(e -> {
            String path = choisir("reservations.bin", true);
            if (path != null) fichier(() -> FileUtil.saveBinary(reservations, path), "Fichier .bin sauvegarde :\n" + path);
        });
        read.addActionListener(e -> {
            String path = choisir("reservations.bin", false);
            if (path != null) fichier(() -> {
                ArrayList<Reservation> l = FileUtil.readBinary(path);
                resModel.setRowCount(0);
                for (Reservation x : l) resModel.addRow(new Object[]{x.id, x.idUtilisateur, x.idSalle, x.date, x.heureDebut, x.heureFin, x.motif, x.statut});
            }, "Lecture .bin OK");
        });

        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bar.add(add); bar.add(upd); bar.add(del);
        bar.add(fSearch); bar.add(search); bar.add(csv); bar.add(save); bar.add(read);

        JPanel top = new JPanel(new GridLayout(2, 1)); top.add(form); top.add(bar);
        p.add(top, BorderLayout.NORTH);
        p.add(new JScrollPane(resTable), BorderLayout.CENTER);
        return p;
    }

    JPanel buildSallePanel() {
        JPanel p = new JPanel(new BorderLayout());
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bar.add(new JLabel("Nom")); bar.add(sNom); bar.add(new JLabel("Type")); bar.add(sType);
        bar.add(new JLabel("Capacite")); bar.add(sCap);
        JButton add = new JButton("Ajouter"), upd = new JButton("Modifier"), del = new JButton("Supprimer");
        bar.add(add); bar.add(upd); bar.add(del);

        add.addActionListener(e -> {
            try {
                Salle s = new Salle(0, sNom.getText(), sType.getText(), Integer.parseInt(sCap.getText().trim()), true);
                async(new Request("ADD_SALLE", s), r -> { msg(r); rafraichir(); });
            } catch (Exception ex) { JOptionPane.showMessageDialog(this, "Champs invalides"); }
        });
        upd.addActionListener(e -> {
            int i = salTable.getSelectedRow(); if (i < 0) return;
            try {
                Salle s = new Salle((int) salModel.getValueAt(i, 0), sNom.getText(), sType.getText(), Integer.parseInt(sCap.getText().trim()), true);
                async(new Request("UPDATE_SALLE", s), r -> { msg(r); rafraichir(); });
            } catch (Exception ex) { JOptionPane.showMessageDialog(this, "Champs invalides"); }
        });
        del.addActionListener(e -> {
            int i = salTable.getSelectedRow(); if (i < 0) return;
            async(new Request("DELETE_SALLE", salModel.getValueAt(i, 0)), r -> { msg(r); rafraichir(); });
        });
        p.add(bar, BorderLayout.NORTH);
        p.add(new JScrollPane(salTable), BorderLayout.CENTER);
        return p;
    }

    // ouvre "Enregistrer sous" (save=true) ou "Ouvrir" (save=false), retourne le chemin ou null
    String choisir(String nomParDefaut, boolean save) {
        JFileChooser fc = new JFileChooser();
        fc.setSelectedFile(new java.io.File(nomParDefaut));
        int r = save ? fc.showSaveDialog(this) : fc.showOpenDialog(this);
        return r == JFileChooser.APPROVE_OPTION ? fc.getSelectedFile().getAbsolutePath() : null;
    }

    void msg(Response r) { JOptionPane.showMessageDialog(this, r.ok ? "Operation reussie" : r.message); }

    interface Action { void run() throws Exception; }
    void fichier(Action a, String okMsg) {
        try { a.run(); JOptionPane.showMessageDialog(this, okMsg); }
        catch (Exception ex) { JOptionPane.showMessageDialog(this, "Erreur : " + ex.getMessage()); }
    }
}