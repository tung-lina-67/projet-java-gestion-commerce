    package ma.ac.uir.commerce.dao;

    import ma.ac.uir.commerce.util.DB;
    import ma.ac.uir.commerce.util.Passwords;
    import java.sql.*;
    import java.time.LocalDate;
    import java.util.LinkedList;

    public class CommerceDAO {

        public static class ItemVente {
            public int idProduit;
            public int quantite;

            public ItemVente(int idProduit, int quantite) {
                this.idProduit = idProduit;
                this.quantite = quantite;
            }
        }

        public boolean existeUtilisateurs() throws Exception {
            Connection conn = DB.getConnection();
            PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM utilisateur");
            ResultSet rs = ps.executeQuery();
            rs.next();
            boolean ok = rs.getInt(1) > 0;
            rs.close();
            ps.close();
            return ok;
        }

        public void creerPremierUtilisateur(String login, char[] motDePasse) throws Exception {
            if (existeUtilisateurs()) {
                throw new Exception("Un compte existe déjà");
            }
            ajouterUtilisateur(login, motDePasse);
        }

        public boolean verifierConnexion(String login, char[] motDePasse) throws Exception {
            Connection conn = DB.getConnection();
            PreparedStatement ps = conn.prepareStatement("SELECT password FROM utilisateur WHERE login=?");
            ps.setString(1, login);
            ResultSet rs = ps.executeQuery();
            boolean ok = false;
            if (rs.next()) {
                ok = Passwords.verify(motDePasse, rs.getString(1));
            }
            rs.close();
            ps.close();
            return ok;
        }

        public void ajouterUtilisateur(String login, char[] motDePasse) throws Exception {
            Connection conn = DB.getConnection();
            PreparedStatement ps = conn.prepareStatement("INSERT INTO utilisateur(login, password) VALUES(?, ?)");
            ps.setString(1, login);
            ps.setString(2, Passwords.hash(motDePasse));
            ps.executeUpdate();
            ps.close();
        }

        public LinkedList<Object[]> getUtilisateurs() throws Exception {
            LinkedList<Object[]> liste = new LinkedList<Object[]>();
            Connection conn = DB.getConnection();
            PreparedStatement ps = conn.prepareStatement("SELECT id, login FROM utilisateur ORDER BY id");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                liste.add(new Object[]{rs.getInt("id"), rs.getString("login")});
            }
            rs.close();
            ps.close();
            return liste;
        }

        public void ajouterCategorie(String designation, String description) throws Exception {
            Connection conn = DB.getConnection();
            PreparedStatement ps = conn.prepareStatement("INSERT INTO categorie(designation, description) VALUES(?, ?)");
            ps.setString(1, designation);
            ps.setString(2, description);
            ps.executeUpdate();
            ps.close();
        }

        public void modifierCategorie(int id, String designation, String description) throws Exception {
            Connection conn = DB.getConnection();
            PreparedStatement ps = conn.prepareStatement("UPDATE categorie SET designation=?, description=? WHERE id=?");
            ps.setString(1, designation);
            ps.setString(2, description);
            ps.setInt(3, id);
            ps.executeUpdate();
            ps.close();
        }

        public void supprimerCategorie(int id) throws Exception {
            Connection conn = DB.getConnection();
            PreparedStatement ps = conn.prepareStatement("DELETE FROM categorie WHERE id=?");
            ps.setInt(1, id);
            ps.executeUpdate();
            ps.close();
        }

        public LinkedList<Object[]> getCategories() throws Exception {
            LinkedList<Object[]> liste = new LinkedList<Object[]>();
            Connection conn = DB.getConnection();
            PreparedStatement ps = conn.prepareStatement("SELECT * FROM categorie ORDER BY id");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                liste.add(new Object[]{rs.getInt("id"), rs.getString("designation"), rs.getString("description")});
            }
            rs.close();
            ps.close();
            return liste;
        }

        public void ajouterProduit(String designation, double prix, int stock, int idCategorie) throws Exception {
            Connection conn = DB.getConnection();
            PreparedStatement ps = conn.prepareStatement("INSERT INTO produit(designation, prix_unitaire, quantite_stock, categorie_id) VALUES(?, ?, ?, ?)");
            ps.setString(1, designation);
            ps.setDouble(2, prix);
            ps.setInt(3, stock);
            ps.setInt(4, idCategorie);
            ps.executeUpdate();
            ps.close();
        }

        public void modifierProduit(int id, String designation, double prix, int stock, int idCategorie) throws Exception {
            Connection conn = DB.getConnection();
            PreparedStatement ps = conn.prepareStatement("UPDATE produit SET designation=?, prix_unitaire=?, quantite_stock=?, categorie_id=? WHERE id=?");
            ps.setString(1, designation);
            ps.setDouble(2, prix);
            ps.setInt(3, stock);
            ps.setInt(4, idCategorie);
            ps.setInt(5, id);
            ps.executeUpdate();
            ps.close();
        }

        public void supprimerProduit(int id) throws Exception {
            Connection conn = DB.getConnection();
            PreparedStatement ps = conn.prepareStatement("DELETE FROM produit WHERE id=?");
            ps.setInt(1, id);
            ps.executeUpdate();
            ps.close();
        }

        public LinkedList<Object[]> getProduits() throws Exception {
            LinkedList<Object[]> liste = new LinkedList<Object[]>();
            Connection conn = DB.getConnection();
            PreparedStatement ps = conn.prepareStatement("SELECT * FROM produit ORDER BY id");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                liste.add(new Object[]{rs.getInt("id"), rs.getString("designation"), rs.getDouble("prix_unitaire"), rs.getInt("quantite_stock"), rs.getInt("categorie_id")});
            }
            rs.close();
            ps.close();
            return liste;
        }

        public void ajouterClient(String nom, String tel, String email) throws Exception {
            Connection conn = DB.getConnection();
            PreparedStatement ps = conn.prepareStatement("INSERT INTO client(nom, telephone, email) VALUES(?, ?, ?)");
            ps.setString(1, nom);
            ps.setString(2, tel);
            ps.setString(3, email);
            ps.executeUpdate();
            ps.close();
        }

        public void modifierClient(int id, String nom, String tel, String email) throws Exception {
            Connection conn = DB.getConnection();
            PreparedStatement ps = conn.prepareStatement("UPDATE client SET nom=?, telephone=?, email=? WHERE id=?");
            ps.setString(1, nom);
            ps.setString(2, tel);
            ps.setString(3, email);
            ps.setInt(4, id);
            ps.executeUpdate();
            ps.close();
        }

        public void supprimerClient(int id) throws Exception {
            Connection conn = DB.getConnection();
            PreparedStatement ps = conn.prepareStatement("DELETE FROM client WHERE id=?");
            ps.setInt(1, id);
            ps.executeUpdate();
            ps.close();
        }

        public LinkedList<Object[]> getClients() throws Exception {
            LinkedList<Object[]> liste = new LinkedList<Object[]>();
            Connection conn = DB.getConnection();
            PreparedStatement ps = conn.prepareStatement("SELECT * FROM client ORDER BY id");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                liste.add(new Object[]{rs.getInt("id"), rs.getString("nom"), rs.getString("telephone"), rs.getString("email")});
            }
            rs.close();
            ps.close();
            return liste;
        }

        public int enregistrerVente(int idClient, LinkedList<ItemVente> panier) throws Exception {
            if (panier.isEmpty()) {
                throw new Exception("Panier vide");
            }
            Connection conn = DB.getConnection();
            conn.setAutoCommit(false);
            try {
                PreparedStatement psV = conn.prepareStatement("INSERT INTO vente(client_id, montant_total) VALUES(?, 0)", Statement.RETURN_GENERATED_KEYS);
                psV.setInt(1, idClient);
                psV.executeUpdate();
                ResultSet rsKey = psV.getGeneratedKeys();
                rsKey.next();
                int idVente = rsKey.getInt(1);
                rsKey.close();
                psV.close();

                double total = 0;
                for (int i = 0; i < panier.size(); i++) {
                    ItemVente item = panier.get(i);
                    if (item.quantite <= 0) {
                        throw new Exception("Quantité invalide");
                    }

                    PreparedStatement psP = conn.prepareStatement("SELECT prix_unitaire, quantite_stock FROM produit WHERE id=? FOR UPDATE");
                    psP.setInt(1, item.idProduit);
                    ResultSet rsP = psP.executeQuery();
                    if (!rsP.next()) {
                        rsP.close();
                        psP.close();
                        throw new Exception("Produit introuvable : " + item.idProduit);
                    }

                    double prix = rsP.getDouble("prix_unitaire");
                    int stock = rsP.getInt("quantite_stock");
                    rsP.close();
                    psP.close();

                    if (stock < item.quantite) {
                        throw new Exception("Stock insuffisant pour produit " + item.idProduit);
                    }

                    PreparedStatement psU = conn.prepareStatement("UPDATE produit SET quantite_stock = quantite_stock - ? WHERE id=?");
                    psU.setInt(1, item.quantite);
                    psU.setInt(2, item.idProduit);
                    psU.executeUpdate();
                    psU.close();

                    PreparedStatement psL = conn.prepareStatement("INSERT INTO ligne_vente(vente_id, produit_id, quantite, prix_unitaire) VALUES(?, ?, ?, ?)");
                    psL.setInt(1, idVente);
                    psL.setInt(2, item.idProduit);
                    psL.setInt(3, item.quantite);
                    psL.setDouble(4, prix);
                    psL.executeUpdate();
                    psL.close();

                    total += prix * item.quantite;
                }

                PreparedStatement psTot = conn.prepareStatement("UPDATE vente SET montant_total=? WHERE id=?");
                psTot.setDouble(1, total);
                psTot.setInt(2, idVente);
                psTot.executeUpdate();
                psTot.close();

                conn.commit();
                return idVente;
            } catch (Exception ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(true);
            }
        }

        public LinkedList<Object[]> getVentes() throws Exception {
            LinkedList<Object[]> liste = new LinkedList<Object[]>();
            Connection conn = DB.getConnection();
            PreparedStatement ps = conn.prepareStatement("SELECT * FROM vente ORDER BY id DESC");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                liste.add(new Object[]{rs.getInt("id"), rs.getString("date_vente"), rs.getInt("client_id"), rs.getDouble("montant_total")});
            }
            rs.close();
            ps.close();
            return liste;
        }

        public LinkedList<Object[]> getLignesVente(int idVente) throws Exception {
            LinkedList<Object[]> liste = new LinkedList<Object[]>();
            Connection conn = DB.getConnection();
            PreparedStatement ps = conn.prepareStatement("SELECT produit_id, quantite, prix_unitaire FROM ligne_vente WHERE vente_id=?");
            ps.setInt(1, idVente);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                liste.add(new Object[]{rs.getInt("produit_id"), rs.getInt("quantite"), rs.getDouble("prix_unitaire")});
            }
            rs.close();
            ps.close();
            return liste;
        }

        public LinkedList<Object[]> getBilanMensuel(int annee, int mois) throws Exception {
            LinkedList<Object[]> rows = new LinkedList<Object[]>();
            LocalDate debut = LocalDate.of(annee, mois, 1);
            Connection conn = DB.getConnection();

            PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*), COALESCE(SUM(montant_total), 0) FROM vente WHERE date_vente >= ? AND date_vente < ?");
            ps.setTimestamp(1, Timestamp.valueOf(debut.atStartOfDay()));
            ps.setTimestamp(2, Timestamp.valueOf(debut.plusMonths(1).atStartOfDay()));
            ResultSet rs = ps.executeQuery();
            rs.next();
            rows.add(new Object[]{"Nombre de ventes", rs.getInt(1)});
            rows.add(new Object[]{"Chiffre d'affaires", rs.getDouble(2)});
            rs.close();
            ps.close();

            PreparedStatement psTop = conn.prepareStatement(
                "SELECT p.designation, SUM(l.quantite) AS qte " +
                "FROM ligne_vente l JOIN produit p ON p.id = l.produit_id JOIN vente v ON v.id = l.vente_id " +
                "WHERE v.date_vente >= ? AND v.date_vente < ? " +
                "GROUP BY p.id, p.designation ORDER BY qte DESC LIMIT 5"
            );
            psTop.setTimestamp(1, Timestamp.valueOf(debut.atStartOfDay()));
            psTop.setTimestamp(2, Timestamp.valueOf(debut.plusMonths(1).atStartOfDay()));
            ResultSet rsTop = psTop.executeQuery();
            while (rsTop.next()) {
                rows.add(new Object[]{rsTop.getString(1), rsTop.getInt(2)});
            }
            rsTop.close();
            psTop.close();

            return rows;
        }
    }