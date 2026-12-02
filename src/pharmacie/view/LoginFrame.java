package pharmacie.view;

import pharmacie.dao.UtilisateurDAO;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;

public class LoginFrame extends JFrame {

    private JTextField txtLogin;
    private JPasswordField txtMotDePasse;

    private UtilisateurDAO utilisateurDAO = new UtilisateurDAO();

    public LoginFrame() {
        setTitle("Pharmacie - Connexion");
        setSize(380, 240);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        initComposants();
    }

    private void initComposants() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));

        // ----- Haut : le titre -----
        JLabel titre = new JLabel("Gestion de pharmacie", SwingConstants.CENTER);
        titre.setFont(new Font("Arial", Font.BOLD, 20));
        panel.add(titre, BorderLayout.NORTH);

        // ----- Centre : le formulaire -----
        JPanel formulaire = new JPanel(new GridLayout(2, 2, 10, 10));
        txtLogin = new JTextField();
        txtMotDePasse = new JPasswordField();
        formulaire.add(new JLabel("Login :"));
        formulaire.add(txtLogin);
        formulaire.add(new JLabel("Mot de passe :"));
        formulaire.add(txtMotDePasse);
        panel.add(formulaire, BorderLayout.CENTER);

        // ----- Bas : le bouton -----
        JButton btnConnexion = new JButton("Se connecter");
        JPanel panelBouton = new JPanel();
        panelBouton.add(btnConnexion);
        panel.add(panelBouton, BorderLayout.SOUTH);

        // ----- Événement -----
        btnConnexion.addActionListener(e -> seConnecter());
        getRootPane().setDefaultButton(btnConnexion);

        setContentPane(panel);
    }

    private void seConnecter() {
        String login = txtLogin.getText().trim();
        String motDePasse = new String(txtMotDePasse.getPassword());

        if (login.isEmpty() || motDePasse.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "Remplissez le login et le mot de passe.",
                "Attention", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            if (utilisateurDAO.authentifier(login, motDePasse)) {
                new MainFrame().setVisible(true);
                dispose();
            } else {
                JOptionPane.showMessageDialog(this,
                    "Login ou mot de passe incorrect.",
                    "Erreur", JOptionPane.ERROR_MESSAGE);
                txtMotDePasse.setText("");
                txtMotDePasse.requestFocus();
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                "Erreur de base de données :\n" + ex.getMessage(),
                "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }
}