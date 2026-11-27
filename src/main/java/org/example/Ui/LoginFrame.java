package org.example;
import javax.swing.*;
import java.awt.*;

public class LoginFrame extends JFrame {
    JTextField email = new JTextField(18);
    JPasswordField mdp = new JPasswordField(18);
    JButton btn = new JButton("Se connecter");

    public LoginFrame() {
        setTitle("Authentification");

        // panneau avec marges autour
        JPanel p = new JPanel(new GridBagLayout());
        p.setBorder(BorderFactory.createEmptyBorder(25, 30, 25, 30));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(8, 8, 8, 8);
        g.fill = GridBagConstraints.HORIZONTAL;

        // titre (sur 2 colonnes, centre)
        JLabel titre = new JLabel("Gestion des reservations", SwingConstants.CENTER);
        titre.setFont(new Font("SansSerif", Font.BOLD, 18));
        g.gridx = 0; g.gridy = 0; g.gridwidth = 2;
        p.add(titre, g);

        // ligne email
        g.gridwidth = 1; g.gridy = 1;
        g.gridx = 0; g.weightx = 0; p.add(new JLabel("Email :"), g);
        g.gridx = 1; g.weightx = 1; p.add(email, g);

        // ligne mot de passe
        g.gridy = 2;
        g.gridx = 0; g.weightx = 0; p.add(new JLabel("Mot de passe :"), g);
        g.gridx = 1; g.weightx = 1; p.add(mdp, g);

        // bouton (sur 2 colonnes)
        btn.setPreferredSize(new Dimension(100, 35));
        g.gridy = 3; g.gridx = 0; g.gridwidth = 2;
        p.add(btn, g);

        add(p);
        getRootPane().setDefaultButton(btn);   // touche Entree = se connecter
        pack();                                // taille automatique
        setResizable(false);
        setLocationRelativeTo(null);           // centre l'ecran
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        btn.addActionListener(e -> {
            btn.setEnabled(false);
            String[] d = { email.getText(), new String(mdp.getPassword()) };
            new SwingWorker<Object[], Void>() {
                protected Object[] doInBackground() throws Exception {
                    ReservationClient c = new ReservationClient("localhost", 5000);
                    Response r = c.send(new Request("LOGIN", d));
                    return new Object[]{ c, r };
                }
                protected void done() {
                    btn.setEnabled(true);
                    try {
                        Object[] o = get();
                        Response r = (Response) o[1];
                        if (r.ok) {
                            new MainFrame((ReservationClient) o[0], (Utilisateur) r.data).setVisible(true);
                            dispose();
                        } else JOptionPane.showMessageDialog(LoginFrame.this, r.message);
                    } catch (Exception ex) {
                        JOptionPane.showMessageDialog(LoginFrame.this, "Serveur injoignable");
                    }
                }
            }.execute();
        });
    }
}