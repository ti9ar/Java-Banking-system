package dao;

import modele.CompteBancaire;
import modele.Client;
import jdbc_access.Seconnecter;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CompteBancaireDAO {

    public void ajouter(CompteBancaire compte) {
        try {
            Connection cxn = Seconnecter.getConnection();
            String requete = "INSERT INTO compte_bancaire(rib, solde, date_creation, actif, id_client) VALUES(?, ?, ?, ?, ?)";
            PreparedStatement stm = cxn.prepareStatement(requete, Statement.RETURN_GENERATED_KEYS);

            stm.setString(1, compte.getRIB());
            stm.setDouble(2, compte.getSolde());
            stm.setDate(3, new java.sql.Date(compte.getDatecreation().getTime()));
            stm.setBoolean(4, true);
            stm.setInt(5, compte.getClient().getId());

            int nbr = stm.executeUpdate();

            if(nbr > 0) {
                ResultSet rs = stm.getGeneratedKeys();
                if(rs.next()) {
                    compte.setId(rs.getLong(1));
                }
                System.out.println("Compte ajouté avec succès !");
            }

            stm.close();
            cxn.close();
        } catch(Exception ex) {
            System.out.println("Erreur ajout compte : " + ex.getMessage());
        }
    }

    public void modifierEtat(long id, boolean etat) {
        try {
            Connection cxn = Seconnecter.getConnection();
            String requete = "UPDATE compte_bancaire SET actif=? WHERE id=?";
            PreparedStatement stm = cxn.prepareStatement(requete);

            stm.setBoolean(1, etat);
            stm.setLong(2, id);

            int nbr = stm.executeUpdate();

            if(nbr > 0) {
                System.out.println("État du compte modifié avec succès !");
            }

            stm.close();
            cxn.close();
        } catch(Exception ex) {
            System.out.println("Erreur modification compte : " + ex.getMessage());
        }
    }

    public void modifierSolde(long id, double nouveauSolde) {
        try {
            Connection cxn = Seconnecter.getConnection();
            String requete = "UPDATE compte_bancaire SET solde=? WHERE id=?";
            PreparedStatement stm = cxn.prepareStatement(requete);

            stm.setDouble(1, nouveauSolde);
            stm.setLong(2, id);

            stm.executeUpdate();

            stm.close();
            cxn.close();
        } catch(Exception ex) {
            System.out.println("Erreur modification solde : " + ex.getMessage());
        }
    }

    public CompteBancaire getCompte(int id_client, String rib) {
        CompteBancaire compte = null;
        try {
            Connection cxn = Seconnecter.getConnection();
            String requete = "SELECT * FROM compte_bancaire WHERE id_client=? AND rib=?";
            PreparedStatement stm = cxn.prepareStatement(requete);

            stm.setInt(1, id_client);
            stm.setString(2, rib);

            ResultSet rs = stm.executeQuery();

            if(rs.next()) {
                compte = new CompteBancaire();
                compte.setId(rs.getLong("id"));
                compte.setRIB(rs.getString("rib"));
                compte.setSolde(rs.getDouble("solde"));
                compte.setDatecreation(rs.getDate("date_creation"));
                compte.setActif(rs.getBoolean("actif"));

                ClientDAO clientDAO = new ClientDAO();
                compte.setClient(clientDAO.getClient(id_client));
            }

            stm.close();
            cxn.close();
        } catch(Exception ex) {
            System.out.println("Erreur récupération compte : " + ex.getMessage());
        }
        return compte;
    }

    public List<CompteBancaire> getComptesClient(int id_client) {
        List<CompteBancaire> comptes = new ArrayList<>();
        try {
            Connection cxn = Seconnecter.getConnection();
            String requete = "SELECT * FROM compte_bancaire WHERE id_client=?";
            PreparedStatement stm = cxn.prepareStatement(requete);

            stm.setInt(1, id_client);

            ResultSet rs = stm.executeQuery();

            while(rs.next()) {
                CompteBancaire compte = new CompteBancaire();
                compte.setId(rs.getLong("id"));
                compte.setRIB(rs.getString("rib"));
                compte.setSolde(rs.getDouble("solde"));
                compte.setDatecreation(rs.getDate("date_creation"));
                compte.setActif(rs.getBoolean("actif"));

                ClientDAO clientDAO = new ClientDAO();
                compte.setClient(clientDAO.getClient(id_client));

                comptes.add(compte);
            }

            stm.close();
            cxn.close();
        } catch(Exception ex) {
            System.out.println("Erreur récupération comptes : " + ex.getMessage());
        }
        return comptes;
    }

    public List<CompteBancaire> getAllComptes() {
        List<CompteBancaire> comptes = new ArrayList<>();
        try {
            Connection cxn = Seconnecter.getConnection();
            String requete = "SELECT * FROM compte_bancaire";
            PreparedStatement stm = cxn.prepareStatement(requete);

            ResultSet rs = stm.executeQuery();

            while(rs.next()) {
                CompteBancaire compte = new CompteBancaire();
                compte.setId(rs.getLong("id"));
                compte.setRIB(rs.getString("rib"));
                compte.setSolde(rs.getDouble("solde"));
                compte.setDatecreation(rs.getDate("date_creation"));
                compte.setActif(rs.getBoolean("actif"));

                ClientDAO clientDAO = new ClientDAO();
                compte.setClient(clientDAO.getClient(rs.getInt("id_client")));

                comptes.add(compte);
            }

            stm.close();
            cxn.close();
        } catch(Exception ex) {
            System.out.println("Erreur récupération comptes : " + ex.getMessage());
        }
        return comptes;
    }
}