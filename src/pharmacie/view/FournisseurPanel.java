package pharmacie.view;

import pharmacie.dao.FournisseurDAO;
import pharmacie.model.Fournisseur;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class FournisseurPanel extends JPanel {

    private JTextField txtRecherche;
    private JLabel lblNombre;
    private JTable table;
    private DefaultTableModel modele;

    private JTextField txtNom;
    private JTextField txtTelephone;
    private JTextField txtAdresse;

    private FournisseurDAO fournisseurDAO = new FournisseurDAO();

    public FournisseurPanel() {
        initComposants();
        chargerTout();
    }

    private void initComposants() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // ----- Haut : la recherche -----
        JPanel panelRecherche = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        txtRecherche = new JTextField(20);
        JButton btnRechercher = new JButton("Rechercher");
        JButton btnAfficherTout = new JButton("Afficher tout");
        lblNombre = new JLabel();
        panelRecherche.add(new JLabel("Nom ou ID :"));
        panelRecherche.add(txtRecherche);
        panelRecherche.add(btnRechercher);
        panelRecherche.add(btnAfficherTout);
        panelRecherche.add(lblNombre);
        add(panelRecherche, BorderLayout.NORTH);

        // ----- Centre : le tableau -----
        String[] colonnes = {"ID", "Nom", "Téléphone", "Adresse"};
        modele = new DefaultTableModel(colonnes, 0) {
            @Override
            public boolean isCellEditable(int ligne, int colonne) {
                return false;
            }
        };
        table = new JTable(modele);
        table.setRowHeight(25);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getTableHeader().setReorderingAllowed(false);
        table.getColumnModel().getColumn(0).setPreferredWidth(50);
        table.getColumnModel().getColumn(1).setPreferredWidth(250);
        table.getColumnModel().getColumn(2).setPreferredWidth(130);
        table.getColumnModel().getColumn(3).setPreferredWidth(300);
        add(new JScrollPane(table), BorderLayout.CENTER);

        // ----- Bas : le formulaire et les boutons -----
        txtNom = new JTextField();
        txtTelephone = new JTextField();
        txtAdresse = new JTextField();

        JPanel formulaire = new JPanel(new GridLayout(2, 3, 10, 5));
        formulaire.setBorder(BorderFactory.createTitledBorder("Informations du fournisseur"));
        formulaire.add(new JLabel("Nom"));
        formulaire.add(new JLabel("Téléphone (facultatif)"));
        formulaire.add(new JLabel("Adresse (facultative)"));
        formulaire.add(txtNom);
        formulaire.add(txtTelephone);
        formulaire.add(txtAdresse);

        JButton btnAjouter = new JButton("Ajouter");
        JButton btnModifier = new JButton("Modifier");
        JButton btnSupprimer = new JButton("Supprimer");
        JButton btnVider = new JButton("Vider le formulaire");
        JPanel panelBoutons = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        panelBoutons.add(btnAjouter);
        panelBoutons.add(btnModifier);
        panelBoutons.add(btnSupprimer);
        panelBoutons.add(btnVider);

        JPanel bas = new JPanel(new BorderLayout(0, 8));
        bas.add(formulaire, BorderLayout.CENTER);
        bas.add(panelBoutons, BorderLayout.SOUTH);
        add(bas, BorderLayout.SOUTH);

        // ----- Événements -----
        btnRechercher.addActionListener(e -> rechercher());
        txtRecherche.addActionListener(e -> rechercher());
        btnAfficherTout.addActionListener(e -> afficherTout());
        btnAjouter.addActionListener(e -> ajouter());
        btnModifier.addActionListener(e -> modifier());
        btnSupprimer.addActionListener(e -> supprimer());
        btnVider.addActionListener(e -> viderFormulaire());

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                remplirFormulaire();
            }
        });
    }
        private void remplirTableau(List<Fournisseur> liste) {
        modele.setRowCount(0);

        for (Fournisseur f : liste) {
            modele.addRow(new Object[] {
                f.getIdFournisseur(),
                f.getNom(),
                f.getTelephone(),
                f.getAdresse()
            });
        }

        lblNombre.setText(liste.size() + " fournisseur(s) affiché(s)");
    }

    private void chargerTout() {
        try {
            remplirTableau(fournisseurDAO.listerTous());
        } catch (SQLException ex) {
            afficherErreur(ex);
        }
    }

    private void afficherTout() {
        txtRecherche.setText("");
        chargerTout();
    }

    private void rechercher() {
        String texte = txtRecherche.getText().trim();
        if (texte.isEmpty()) {
            chargerTout();
            return;
        }

        try {
            remplirTableau(fournisseurDAO.rechercher(texte));
        } catch (SQLException ex) {
            afficherErreur(ex);
        }
    }

    // Lit une cellule du tableau. Renvoie "" si elle est vide (null)
    private String texteDe(int ligne, int colonne) {
        Object valeur = modele.getValueAt(ligne, colonne);
        return valeur == null ? "" : valeur.toString();
    }

    private void remplirFormulaire() {
        int ligne = table.getSelectedRow();
        if (ligne == -1) {
            return;
        }
        txtNom.setText(texteDe(ligne, 1));
        txtTelephone.setText(texteDe(ligne, 2));
        txtAdresse.setText(texteDe(ligne, 3));
    }

    private void viderFormulaire() {
        txtNom.setText("");
        txtTelephone.setText("");
        txtAdresse.setText("");
        table.clearSelection();
        txtNom.requestFocus();
    }
        // Lit le formulaire. Renvoie null (après avoir prévenu l'utilisateur) si une valeur est invalide.
    private Fournisseur lireFormulaire() {
        String nom = txtNom.getText().trim();
        String telephone = txtTelephone.getText().trim();
        String adresse = txtAdresse.getText().trim();

        if (nom.isEmpty()) {
            afficherAvertissement("Le nom est obligatoire.");
            txtNom.requestFocus();
            return null;
        }
        if (nom.length() > 100) {
            afficherAvertissement("Le nom ne doit pas dépasser 100 caractères.");
            return null;
        }
        if (telephone.length() > 20) {
            afficherAvertissement("Le téléphone ne doit pas dépasser 20 caractères.");
            return null;
        }
        if (!telephone.matches("[0-9+ .()-]*")) {
            afficherAvertissement("Le téléphone ne peut contenir que des chiffres, "
                    + "des espaces et les signes + - . ( )");
            return null;
        }
        if (adresse.length() > 150) {
            afficherAvertissement("L'adresse ne doit pas dépasser 150 caractères.");
            return null;
        }

        // Champ vide = pas de valeur : on enregistrera NULL dans la base
        if (telephone.isEmpty()) {
            telephone = null;
        }
        if (adresse.isEmpty()) {
            adresse = null;
        }

        return new Fournisseur(nom, telephone, adresse);
    }

    private void ajouter() {
        Fournisseur f = lireFormulaire();
        if (f == null) {
            return;
        }

        try {
            fournisseurDAO.ajouter(f);
            viderFormulaire();
            afficherTout();
        } catch (SQLException ex) {
            afficherErreur(ex);
        }
    }

    private void modifier() {
        int ligne = table.getSelectedRow();
        if (ligne == -1) {
            afficherAvertissement("Sélectionnez d'abord un fournisseur dans le tableau.");
            return;
        }

        Fournisseur f = lireFormulaire();
        if (f == null) {
            return;
        }
        f.setIdFournisseur((Integer) modele.getValueAt(ligne, 0));

        try {
            fournisseurDAO.modifier(f);
            viderFormulaire();
            afficherTout();
        } catch (SQLException ex) {
            afficherErreur(ex);
        }
    }

    private void supprimer() {
        int ligne = table.getSelectedRow();
        if (ligne == -1) {
            afficherAvertissement("Sélectionnez d'abord un fournisseur dans le tableau.");
            return;
        }

        int id = (Integer) modele.getValueAt(ligne, 0);
        String nom = (String) modele.getValueAt(ligne, 1);

        int choix = JOptionPane.showConfirmDialog(this,
            "Supprimer le fournisseur « " + nom + " » ?",
            "Confirmation", JOptionPane.YES_NO_OPTION);

        if (choix != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            fournisseurDAO.supprimer(id);
            viderFormulaire();
            afficherTout();
        } catch (SQLException ex) {
            if (ex.getErrorCode() == 1451) {
                afficherAvertissement("Impossible de supprimer « " + nom + " » :\n"
                        + "il apparaît déjà dans un approvisionnement.");
            } else {
                afficherErreur(ex);
            }
        }
    }

    private void afficherErreur(SQLException ex) {
        JOptionPane.showMessageDialog(this,
            "Erreur de base de données :\n" + ex.getMessage(),
            "Erreur", JOptionPane.ERROR_MESSAGE);
    }

    private void afficherAvertissement(String message) {
        JOptionPane.showMessageDialog(this, message,
            "Attention", JOptionPane.WARNING_MESSAGE);
    }
}