package ma.ac.uir.commerce.ui;

import ma.ac.uir.commerce.dao.CommerceDAO;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.LinkedList;

public class CommerceFrame extends JFrame {
    private CommerceDAO dao = new CommerceDAO();
    private JTabbedPane onglets = new JTabbedPane();
    private Font policeGras = new Font("Arial", Font.BOLD, 16);
    private Font policeNormale = new Font("Arial", Font.PLAIN, 16);
    private Color bleuFonce = new Color(15, 45, 110);
    private Color bleuCiel = new Color(135, 206, 250);
    private Color couleurFond = new Color(245, 247, 250);

    public CommerceFrame() throws Exception {
        setTitle("Gestion des ventes");
        setSize(1150, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        if (!authentifier()) {
            dispose();
            return;
        }

        onglets.setFont(policeGras);
        onglets.addTab("Catégories", creerPanelCategories());
        onglets.addTab("Produits", creerPanelProduits());
        onglets.addTab("Clients", creerPanelClients());
        onglets.addTab("Ventes", creerPanelVentes());
        onglets.addTab("Utilisateurs", creerPanelUtilisateurs());
        onglets.addTab("Bilan mensuel", creerPanelBilan());

        for (int i = 0; i < onglets.getTabCount(); i++) {
            onglets.setBackgroundAt(i, bleuFonce);
            onglets.setForegroundAt(i, Color.WHITE);
        }
        add(onglets);
    }

    private boolean authentifier() throws Exception {
        boolean premierCompte = !dao.existeUtilisateurs();
        JTextField champLogin = new JTextField("admin");
        JPasswordField champMotDePasse = new JPasswordField();
        Object[] formulaire = {"Login :", champLogin, "Mot de passe :", champMotDePasse};

        while (true) {
            int choix = JOptionPane.showConfirmDialog(null, formulaire, premierCompte ? "Créer admin" : "Connexion", JOptionPane.OK_CANCEL_OPTION);
            if (choix != JOptionPane.OK_OPTION) {
                return false;
            }
            char[] motDePasse = champMotDePasse.getPassword();
            try {
                if (premierCompte) {
                    if (champLogin.getText().trim().isEmpty() || motDePasse.length < 8) {
                        throw new Exception("Login obligatoire et 8 caractères minimum");
                    }
                    dao.creerPremierUtilisateur(champLogin.getText().trim(), motDePasse);
                    return true;
                }
                if (dao.verifierConnexion(champLogin.getText().trim(), motDePasse)) {
                    return true;
                }
                JOptionPane.showMessageDialog(null, "Erreur de connexion");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(null, ex.getMessage());
            } finally {
                Arrays.fill(motDePasse, '\0');
                champMotDePasse.setText("");
            }
        }
    }

    private JTable creerTable(DefaultTableModel modele) {
        JTable table = new JTable(modele);
        table.setFont(policeNormale);
        table.setRowHeight(32);
        table.setBackground(Color.WHITE);
        table.setForeground(Color.BLACK);
        table.setSelectionBackground(bleuCiel);
        table.setSelectionForeground(Color.BLACK);
        table.getTableHeader().setFont(policeGras);
        table.getTableHeader().setBackground(bleuFonce);
        table.getTableHeader().setForeground(Color.WHITE);
        return table;
    }

    private JButton creerBouton(String texte) {
        JButton bouton = new JButton(texte);
        bouton.setFont(policeGras);
        bouton.setBackground(bleuFonce);
        bouton.setForeground(Color.WHITE);
        return bouton;
    }

    private JPanel creerBarreOutils(JButton... boutons) {
        JPanel panelHaut = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelHaut.setBackground(couleurFond);
        for (int i = 0; i < boutons.length; i++) {
            panelHaut.add(boutons[i]);
        }
        return panelHaut;
    }

    private void chargerLignes(DefaultTableModel modele, LinkedList<Object[]> lignes) {
        modele.setRowCount(0);
        for (int i = 0; i < lignes.size(); i++) {
            modele.addRow(lignes.get(i));
        }
    }

    private JPanel creerPanelCategories() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(couleurFond);
        final DefaultTableModel modele = new DefaultTableModel(new String[]{"ID", "Désignation", "Description"}, 0);
        final JTable table = creerTable(modele);
        JButton btnActualiser = creerBouton("Actualiser");
        JButton btnAjouter = creerBouton("Ajouter");
        JButton btnModifier = creerBouton("Modifier");
        JButton btnSupprimer = creerBouton("Supprimer");

        panel.add(creerBarreOutils(btnActualiser, btnAjouter, btnModifier, btnSupprimer), BorderLayout.NORTH);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        try {
            chargerLignes(modele, dao.getCategories());
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }

        btnActualiser.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                try {
                    chargerLignes(modele, dao.getCategories());
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(null, ex.getMessage());
                }
            }
        });

        btnAjouter.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                JTextField d = new JTextField();
                JTextField desc = new JTextField();
                Object[] champs = {"Désignation :", d, "Description :", desc};
                if (JOptionPane.showConfirmDialog(null, champs, "Ajouter catégorie", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
                    try {
                        dao.ajouterCategorie(d.getText().trim(), desc.getText().trim());
                        chargerLignes(modele, dao.getCategories());
                    } catch (Exception ex) {
                        JOptionPane.showMessageDialog(null, ex.getMessage());
                    }
                }
            }
        });

        btnModifier.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                int r = table.getSelectedRow();
                if (r < 0) {
                    return;
                }
                int id = (int) modele.getValueAt(r, 0);
                JTextField d = new JTextField(String.valueOf(modele.getValueAt(r, 1)));
                JTextField desc = new JTextField(String.valueOf(modele.getValueAt(r, 2)));
                Object[] champs = {"Désignation :", d, "Description :", desc};
                if (JOptionPane.showConfirmDialog(null, champs, "Modifier catégorie", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
                    try {
                        dao.modifierCategorie(id, d.getText().trim(), desc.getText().trim());
                        chargerLignes(modele, dao.getCategories());
                    } catch (Exception ex) {
                        JOptionPane.showMessageDialog(null, ex.getMessage());
                    }
                }
            }
        });

        btnSupprimer.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                int r = table.getSelectedRow();
                if (r < 0) {
                    return;
                }
                try {
                    dao.supprimerCategorie((int) modele.getValueAt(r, 0));
                    chargerLignes(modele, dao.getCategories());
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(null, ex.getMessage());
                }
            }
        });

        return panel;
    }

    private JPanel creerPanelProduits() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(couleurFond);
        final DefaultTableModel modele = new DefaultTableModel(new String[]{"ID", "Désignation", "Prix", "Stock", "Catégorie"}, 0);
        final JTable table = creerTable(modele);
        JButton btnActualiser = creerBouton("Actualiser");
        JButton btnAjouter = creerBouton("Ajouter");
        JButton btnModifier = creerBouton("Modifier");
        JButton btnSupprimer = creerBouton("Supprimer");

        panel.add(creerBarreOutils(btnActualiser, btnAjouter, btnModifier, btnSupprimer), BorderLayout.NORTH);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        try {
            chargerLignes(modele, dao.getProduits());
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }

        btnActualiser.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                try {
                    chargerLignes(modele, dao.getProduits());
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(null, ex.getMessage());
                }
            }
        });

        btnAjouter.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                JTextField d = new JTextField();
                JTextField prx = new JTextField();
                JTextField qte = new JTextField();
                JTextField cat = new JTextField();
                Object[] champs = {"Désignation :", d, "Prix :", prx, "Stock :", qte, "ID Catégorie :", cat};
                if (JOptionPane.showConfirmDialog(null, champs, "Ajouter produit", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
                    try {
                        dao.ajouterProduit(
                            d.getText().trim(),
                            Double.parseDouble(prx.getText().trim()),
                            Integer.parseInt(qte.getText().trim()),
                            Integer.parseInt(cat.getText().trim())
                        );
                        chargerLignes(modele, dao.getProduits());
                    } catch (Exception ex) {
                        JOptionPane.showMessageDialog(null, ex.getMessage());
                    }
                }
            }
        });

        btnModifier.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                int r = table.getSelectedRow();
                if (r < 0) {
                    return;
                }
                int id = (int) modele.getValueAt(r, 0);
                JTextField d = new JTextField(String.valueOf(modele.getValueAt(r, 1)));
                JTextField prx = new JTextField(String.valueOf(modele.getValueAt(r, 2)));
                JTextField qte = new JTextField(String.valueOf(modele.getValueAt(r, 3)));
                JTextField cat = new JTextField(String.valueOf(modele.getValueAt(r, 4)));
                Object[] champs = {"Désignation :", d, "Prix :", prx, "Stock :", qte, "ID Catégorie :", cat};
                if (JOptionPane.showConfirmDialog(null, champs, "Modifier produit", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
                    try {
                        dao.modifierProduit(
                            id,
                            d.getText().trim(),
                            Double.parseDouble(prx.getText().trim()),
                            Integer.parseInt(qte.getText().trim()),
                            Integer.parseInt(cat.getText().trim())
                        );
                        chargerLignes(modele, dao.getProduits());
                    } catch (Exception ex) {
                        JOptionPane.showMessageDialog(null, ex.getMessage());
                    }
                }
            }
        });

        btnSupprimer.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                int r = table.getSelectedRow();
                if (r < 0) {
                    return;
                }
                try {
                    dao.supprimerProduit((int) modele.getValueAt(r, 0));
                    chargerLignes(modele, dao.getProduits());
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(null, ex.getMessage());
                }
            }
        });

        return panel;
    }

    private JPanel creerPanelClients() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(couleurFond);
        final DefaultTableModel modele = new DefaultTableModel(new String[]{"ID", "Nom", "Téléphone", "Email"}, 0);
        final JTable table = creerTable(modele);
        JButton btnActualiser = creerBouton("Actualiser");
        JButton btnAjouter = creerBouton("Ajouter");
        JButton btnModifier = creerBouton("Modifier");
        JButton btnSupprimer = creerBouton("Supprimer");

        panel.add(creerBarreOutils(btnActualiser, btnAjouter, btnModifier, btnSupprimer), BorderLayout.NORTH);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        try {
            chargerLignes(modele, dao.getClients());
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }

        btnActualiser.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                try {
                    chargerLignes(modele, dao.getClients());
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(null, ex.getMessage());
                }
            }
        });

        btnAjouter.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                JTextField n = new JTextField();
                JTextField tel = new JTextField();
                JTextField mail = new JTextField();
                Object[] champs = {"Nom :", n, "Téléphone :", tel, "Email :", mail};
                if (JOptionPane.showConfirmDialog(null, champs, "Ajouter client", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
                    try {
                        dao.ajouterClient(n.getText().trim(), tel.getText().trim(), mail.getText().trim());
                        chargerLignes(modele, dao.getClients());
                    } catch (Exception ex) {
                        JOptionPane.showMessageDialog(null, ex.getMessage());
                    }
                }
            }
        });

        btnModifier.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                int r = table.getSelectedRow();
                if (r < 0) {
                    return;
                }
                int id = (int) modele.getValueAt(r, 0);
                JTextField n = new JTextField(String.valueOf(modele.getValueAt(r, 1)));
                JTextField tel = new JTextField(String.valueOf(modele.getValueAt(r, 2)));
                JTextField mail = new JTextField(String.valueOf(modele.getValueAt(r, 3)));
                Object[] champs = {"Nom :", n, "Téléphone :", tel, "Email :", mail};
                if (JOptionPane.showConfirmDialog(null, champs, "Modifier client", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
                    try {
                        dao.modifierClient(id, n.getText().trim(), tel.getText().trim(), mail.getText().trim());
                        chargerLignes(modele, dao.getClients());
                    } catch (Exception ex) {
                        JOptionPane.showMessageDialog(null, ex.getMessage());
                    }
                }
            }
        });

        btnSupprimer.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                int r = table.getSelectedRow();
                if (r < 0) {
                    return;
                }
                try {
                    dao.supprimerClient((int) modele.getValueAt(r, 0));
                    chargerLignes(modele, dao.getClients());
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(null, ex.getMessage());
                }
            }
        });

        return panel;
    }

    private JPanel creerPanelVentes() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(couleurFond);
        final DefaultTableModel modele = new DefaultTableModel(new String[]{"ID", "Date", "ID Client", "Total"}, 0);
        final JTable table = creerTable(modele);
        JButton btnActualiser = creerBouton("Actualiser");
        JButton btnNouvelleVente = creerBouton("Nouvelle vente");
        JButton btnDetails = creerBouton("Voir lignes");

        panel.add(creerBarreOutils(btnActualiser, btnNouvelleVente, btnDetails), BorderLayout.NORTH);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        try {
            chargerLignes(modele, dao.getVentes());
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }

        btnActualiser.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                try {
                    chargerLignes(modele, dao.getVentes());
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(null, ex.getMessage());
                }
            }
        });
        
        

        btnNouvelleVente.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                try {
                    String cStr = JOptionPane.showInputDialog("ID Client :");
                    if (cStr == null) {
                        return;
                    }
                    int idClient = Integer.parseInt(cStr.trim());
                    LinkedList<CommerceDAO.ItemVente> panier = new LinkedList<CommerceDAO.ItemVente>();
                    while (true) {
                        JTextField pr = new JTextField();
                        JTextField qt = new JTextField("1");
                        Object[] champs = {"ID Produit :", pr, "Quantité :", qt};
                        if (JOptionPane.showConfirmDialog(null, champs, "Ajouter produit (Annuler = finir)", JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) {
                            break;
                        }
                        panier.add(new CommerceDAO.ItemVente(
                            Integer.parseInt(pr.getText().trim()),
                            Integer.parseInt(qt.getText().trim())
                        ));
                    }
                    if (!panier.isEmpty()) {
                        int idVente = dao.enregistrerVente(idClient, panier);
                        JOptionPane.showMessageDialog(null, "Vente " + idVente + " enregistrée");
                        chargerLignes(modele, dao.getVentes());
                    }
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(null, ex.getMessage());
                }
            }
        });

        btnDetails.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                int r = table.getSelectedRow();
                if (r < 0) {
                    return;
                }
                try {
                    LinkedList<Object[]> lignes = dao.getLignesVente((int) modele.getValueAt(r, 0));
                    String texte = "";
                    for (int i = 0; i < lignes.size(); i++) {
                        Object[] row = lignes.get(i);
                        texte += "Produit " + row[0] + " | Qté: " + row[1] + " | Prix: " + row[2] + "\n";
                    }
                    JOptionPane.showMessageDialog(null, texte.isEmpty() ? "Vide" : texte);
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(null, ex.getMessage());
                }
            }
        });

        return panel;
    }

    private JPanel creerPanelUtilisateurs() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(couleurFond);
        final DefaultTableModel modele = new DefaultTableModel(new String[]{"ID", "Login"}, 0);
        JTable table = creerTable(modele);
        JButton btnActualiser = creerBouton("Actualiser");
        JButton btnAjouter = creerBouton("Ajouter utilisateur");

        panel.add(creerBarreOutils(btnActualiser, btnAjouter), BorderLayout.NORTH);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        try {
            chargerLignes(modele, dao.getUtilisateurs());
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }

        btnActualiser.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                try {
                    chargerLignes(modele, dao.getUtilisateurs());
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(null, ex.getMessage());
                }
            }
        });

        btnAjouter.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                JTextField u = new JTextField();
                JPasswordField pw = new JPasswordField();
                Object[] champs = {"Login :", u, "Mot de passe (8 min) :", pw};
                if (JOptionPane.showConfirmDialog(null, champs, "Nouvel utilisateur", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
                    char[] pass = pw.getPassword();
                    try {
                        if (u.getText().trim().isEmpty() || pass.length < 8) {
                            throw new Exception("Login et 8 caractères min");
                        }
                        dao.ajouterUtilisateur(u.getText().trim(), pass);
                        chargerLignes(modele, dao.getUtilisateurs());
                    } catch (Exception ex) {
                        JOptionPane.showMessageDialog(null, ex.getMessage());
                    } finally {
                        Arrays.fill(pass, '\0');
                    }
                }
            }
        });

        return panel;
    }

    private JPanel creerPanelBilan() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(couleurFond);
        final DefaultTableModel modele = new DefaultTableModel(new String[]{"Indicateur / Produit", "Valeur / Quantité"}, 0);
        JTable table = creerTable(modele);
        LocalDate now = LocalDate.now();
        final JTextField y = new JTextField(String.valueOf(now.getYear()), 6);
        final JTextField mo = new JTextField(String.valueOf(now.getMonthValue()), 4);
        JButton btnGenerer = creerBouton("Générer");

        JPanel top = creerBarreOutils();
        top.add(new JLabel("Année :"));
        top.add(y);
        top.add(new JLabel("Mois :"));
        top.add(mo);
        top.add(btnGenerer);
        panel.add(top, BorderLayout.NORTH);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        btnGenerer.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                try {
                    chargerLignes(modele, dao.getBilanMensuel(
                        Integer.parseInt(y.getText().trim()),
                        Integer.parseInt(mo.getText().trim())
                    ));
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(null, ex.getMessage());
                }
            }
        });

        return panel;
    }
}