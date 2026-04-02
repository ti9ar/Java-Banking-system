package metier;

import modele.Client;
import modele.CompteBancaire;
import dao.ClientDAO;
import dao.CompteBancaireDAO;
import java.util.List;

public class TraitementImpl implements ITraitement {

    private ClientDAO clientDAO;
    private CompteBancaireDAO compteDAO;

    public TraitementImpl() {
        clientDAO = new ClientDAO();
        compteDAO = new CompteBancaireDAO();
    }

    // ========== CLIENT METHODS ==========

    @Override
    public void ajouterClient(Client client) {
        clientDAO.ajouter(client);
    }

    @Override
    public void modifierClient(Client client) {
        clientDAO.modifier(client);
    }

    @Override
    public void supprimerClient(int id) {
        clientDAO.supprimer(id);
    }

    @Override
    public Client getClient(int id) {
        return clientDAO.getClient(id);
    }

    @Override
    public List<Client> getClients() {
        return clientDAO.getAllClients();
    }

    // ========== COMPTE BANCAIRE METHODS ==========

    @Override
    public void ajouterCompte(CompteBancaire compte) {
        compteDAO.ajouter(compte);
    }

    @Override
    public void modifierCompte(long id, boolean etat) {
        compteDAO.modifierEtat(id, etat);
    }

    @Override
    public boolean transfert(CompteBancaire compteSource,
                             CompteBancaire compteDest,
                             double somme) {
        // Vérifications
        if(compteSource == null || compteDest == null) {
            System.out.println("Comptes invalides !");
            return false;
        }

        if(somme <= 0) {
            System.out.println("Montant invalide !");
            return false;
        }

        if(compteSource.getSolde() < somme) {
            System.out.println("Solde insuffisant !");
            return false;
        }

        // Effectuer le transfert
        try {
            double nouveauSoldeSource = compteSource.getSolde() - somme;
            double nouveauSoldeDest = compteDest.getSolde() + somme;

            compteDAO.modifierSolde(compteSource.getId(), nouveauSoldeSource);
            compteDAO.modifierSolde(compteDest.getId(), nouveauSoldeDest);

            // Mettre à jour les objets en mémoire
            compteSource.setSolde(nouveauSoldeSource);
            compteDest.setSolde(nouveauSoldeDest);

            System.out.println("Transfert effectué avec succès !");
            return true;
        } catch(Exception ex) {
            System.out.println("Erreur lors du transfert : " + ex.getMessage());
            return false;
        }
    }

    @Override
    public CompteBancaire getCompte(int id_client, String rib) {
        return compteDAO.getCompte(id_client, rib);
    }

    @Override
    public List<CompteBancaire> getComptes(int id_client) {
        return compteDAO.getComptesClient(id_client);
    }

    @Override
    public List<CompteBancaire> getComptes() {
        return compteDAO.getAllComptes();
    }

    public void modifierSolde(long id, double nouveauSolde) {
        compteDAO.modifierSolde(id, nouveauSolde);
    }
}