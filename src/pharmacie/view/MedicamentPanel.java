package pharmacie.view;

import pharmacie.dao.MedicamentDAO;
import pharmacie.model.Medicament;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class MedicamentPanel extends JPanel {

    private JTextField txtRecherche;
    private JLabel lblNombre;
    private JTable table;
    private DefaultTableModel modele;

    private JTextField txtNom;
    private JTextField txtPrix;
    private JTextField txtQuantite;
    private JTextField txtSeuil;

    private MedicamentDAO medicamentDAO = new MedicamentDAO();

    public MedicamentPanel() {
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
        String[] colonnes = {"ID", "Nom", "Prix (DH)", "Quantité", "Seuil min."};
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
        table.getColumnModel().getColumn(1).setPreferredWidth(300);
        add(new JScrollPane(table), BorderLayout.CENTER);

        // ----- Bas : le formulaire et les boutons -----
        txtNom = new JTextField();
        txtPrix = new JTextField();
        txtQuantite = new JTextField();
        txtSeuil = new JTextField();

        JPanel formulaire = new JPanel(new GridLayout(2, 4, 10, 5));
        formulaire.setBorder(BorderFactory.createTitledBorder("Informations du médicament"));
        formulaire.add(new JLabel("Nom"));
        formulaire.add(new JLabel("Prix (DH)"));
        formulaire.add(new JLabel("Quantité en stock"));
        formulaire.add(new JLabel("Seuil minimal"));
        formulaire.add(txtNom);
        formulaire.add(txtPrix);
        formulaire.add(txtQuantite);
        formulaire.add(txtSeuil);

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
        private void remplirTableau(List<Medicament> liste) {
        modele.setRowCount(0);

        for (Medicament m : liste) {
            modele.addRow(new Object[] {
                m.getIdMedicament(),
                m.getNom(),
                m.getPrixUnitaire(),
                m.getQuantiteStock(),
                m.getSeuilMinimal()
            });
        }

        lblNombre.setText(liste.size() + " médicament(s) affiché(s)");
    }

    private void chargerTout() {
        try {
            remplirTableau(medicamentDAO.listerTous());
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
            remplirTableau(medicamentDAO.rechercher(texte));
        } catch (SQLException ex) {
            afficherErreur(ex);
        }
    }

    private void remplirFormulaire() {
        int ligne = table.getSelectedRow();
        if (ligne == -1) {
            return;
        }
        txtNom.setText(modele.getValueAt(ligne, 1).toString());
        txtPrix.setText(modele.getValueAt(ligne, 2).toString());
        txtQuantite.setText(modele.getValueAt(ligne, 3).toString());
        txtSeuil.setText(modele.getValueAt(ligne, 4).toString());
    }

    private void viderFormulaire() {
        txtNom.setText("");
        txtPrix.setText("");
        txtQuantite.setText("");
        txtSeuil.setText("");
        table.clearSelection();
        txtNom.requestFocus();
    }
        // Lit le formulaire. Renvoie null (après avoir prévenu l'utilisateur) si une valeur est invalide.
    private Medicament lireFormulaire() {
        String nom = txtNom.getText().trim();
        if (nom.isEmpty()) {
            afficherAvertissement("Le nom est obligatoire.");
            txtNom.requestFocus();
            return null;
        }

        double prix;
        int quantite;
        int seuil;
        try {
            prix = Double.parseDouble(txtPrix.getText().trim().replace(',', '.'));
            quantite = Integer.parseInt(txtQuantite.getText().trim());
            seuil = Integer.parseInt(txtSeuil.getText().trim());
        } catch (NumberFormatException ex) {
            afficherAvertissement("Le prix doit être un nombre (ex : 12.5).\n"
                    + "La quantité et le seuil doivent être des nombres entiers (ex : 40).");
            return null;
        }

        if (prix < 0 || quantite < 0 || seuil < 0) {
            afficherAvertissement("Le prix, la quantité et le seuil ne peuvent pas être négatifs.");
            return null;
        }

        return new Medicament(nom, prix, quantite, seuil);
    }

    private void ajouter() {
        Medicament m = lireFormulaire();
        if (m == null) {
            return;
        }

        try {
            medicamentDAO.ajouter(m);
            viderFormulaire();
            afficherTout();
        } catch (SQLException ex) {
            afficherErreur(ex);
        }
    }

    private void modifier() {
        int ligne = table.getSelectedRow();
        if (ligne == -1) {
            afficherAvertissement("Sélectionnez d'abord un médicament dans le tableau.");
            return;
        }

        Medicament m = lireFormulaire();
        if (m == null) {
            return;
        }
        m.setIdMedicament((Integer) modele.getValueAt(ligne, 0));

        try {
            medicamentDAO.modifier(m);
            viderFormulaire();
            afficherTout();
        } catch (SQLException ex) {
            afficherErreur(ex);
        }
    }

    private void supprimer() {
        int ligne = table.getSelectedRow();
        if (ligne == -1) {
            afficherAvertissement("Sélectionnez d'abord un médicament dans le tableau.");
            return;
        }

        int id = (Integer) modele.getValueAt(ligne, 0);
        String nom = (String) modele.getValueAt(ligne, 1);

        int choix = JOptionPane.showConfirmDialog(this,
            "Supprimer le médicament « " + nom + " » ?",
            "Confirmation", JOptionPane.YES_NO_OPTION);

        if (choix != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            medicamentDAO.supprimer(id);
            viderFormulaire();
            afficherTout();
        } catch (SQLException ex) {
            if (ex.getErrorCode() == 1451) {
                afficherAvertissement("Impossible de supprimer « " + nom + " » :\n"
                        + "il apparaît déjà dans une vente ou un approvisionnement.");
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