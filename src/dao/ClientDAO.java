package dao;

import modele.Client;
import jdbc_access.Seconnecter;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ClientDAO {

    public void ajouter(Client client) {
        try {
            Connection cxn = Seconnecter.getConnection();
            String requete = "INSERT INTO client(nom, prenom, telephone) VALUES(?, ?, ?)";
            PreparedStatement stm = cxn.prepareStatement(requete, Statement.RETURN_GENERATED_KEYS);

            stm.setString(1, client.getNom());
            stm.setString(2, client.getPrenom());
            stm.setString(3, client.getTelephone());

            int nbr = stm.executeUpdate();

            if(nbr > 0) {
                ResultSet rs = stm.getGeneratedKeys();
                if(rs.next()) {
                    client.setId(rs.getInt(1));
                }
                System.out.println("Client ajouté avec succès !");
            }

            stm.close();
            cxn.close();
        } catch(Exception ex) {
            System.out.println("Erreur ajout client : " + ex.getMessage());
        }
    }

    public void modifier(Client client) {
        try {
            Connection cxn = Seconnecter.getConnection();
            String requete = "UPDATE client SET nom=?, prenom=?, telephone=? WHERE id=?";
            PreparedStatement stm = cxn.prepareStatement(requete);

            stm.setString(1, client.getNom());
            stm.setString(2, client.getPrenom());
            stm.setString(3, client.getTelephone());
            stm.setInt(4, client.getId());

            int nbr = stm.executeUpdate();

            if(nbr > 0) {
                System.out.println("Client modifié avec succès !");
            }

            stm.close();
            cxn.close();
        } catch(Exception ex) {
            System.out.println("Erreur modification client : " + ex.getMessage());
        }
    }

    public void supprimer(int id) {
        try {
            Connection cxn = Seconnecter.getConnection();
            String requete = "DELETE FROM client WHERE id=?";
            PreparedStatement stm = cxn.prepareStatement(requete);

            stm.setInt(1, id);

            int nbr = stm.executeUpdate();

            if(nbr > 0) {
                System.out.println("Client supprimé avec succès !");
            }

            stm.close();
            cxn.close();
        } catch(Exception ex) {
            System.out.println("Erreur suppression client : " + ex.getMessage());
        }
    }

    public Client getClient(int id) {
        Client client = null;
        try {
            Connection cxn = Seconnecter.getConnection();
            String requete = "SELECT * FROM client WHERE id=?";
            PreparedStatement stm = cxn.prepareStatement(requete);

            stm.setInt(1, id);

            ResultSet rs = stm.executeQuery();

            if(rs.next()) {
                client = new Client();
                client.setId(rs.getInt("id"));
                client.setNom(rs.getString("nom"));
                client.setPrenom(rs.getString("prenom"));
                client.setTelephone(rs.getString("telephone"));
            }

            stm.close();
            cxn.close();
        } catch(Exception ex) {
            System.out.println("Erreur récupération client : " + ex.getMessage());
        }
        return client;
    }

    public List<Client> getAllClients() {
        List<Client> clients = new ArrayList<>();
        try {
            Connection cxn = Seconnecter.getConnection();
            String requete = "SELECT * FROM client";
            PreparedStatement stm = cxn.prepareStatement(requete);

            ResultSet rs = stm.executeQuery();

            while(rs.next()) {
                Client client = new Client();
                client.setId(rs.getInt("id"));
                client.setNom(rs.getString("nom"));
                client.setPrenom(rs.getString("prenom"));
                client.setTelephone(rs.getString("telephone"));
                clients.add(client);
            }

            stm.close();
            cxn.close();
        } catch(Exception ex) {
            System.out.println("Erreur récupération clients : " + ex.getMessage());
        }
        return clients;
    }
}