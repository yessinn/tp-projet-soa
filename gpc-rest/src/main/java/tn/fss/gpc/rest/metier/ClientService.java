package tn.fss.gpc.rest.metier;

import tn.fss.gpc.rest.dao.ClientDao;
import tn.fss.gpc.rest.dao.JpaUtil;
import tn.fss.gpc.rest.dao.ProjetDao;
import tn.fss.gpc.rest.model.Client;
import tn.fss.gpc.rest.model.Projet;

import java.util.List;

/** Règles métier des clients : validation, unicité de l'email, suppression protégée. */
public class ClientService {

    public List<Client> lister(String recherche) {
        return JpaUtil.lire(em -> new ClientDao(em).lister(recherche));
    }

    public Client trouver(long id) {
        return JpaUtil.lire(em -> {
            Client c = new ClientDao(em).trouver(id);
            if (c == null) throw ErreurApi.introuvable("Client", id);
            return c;
        });
    }

    public List<Projet> projets(long clientId) {
        trouver(clientId); // 404 si le client n'existe pas
        return JpaUtil.lire(em -> new ProjetDao(em).lister(null, clientId));
    }

    public Client creer(Client donnees) {
        valider(donnees);
        return JpaUtil.ecrire(em -> {
            ClientDao dao = new ClientDao(em);
            if (dao.emailExiste(donnees.getEmail().trim(), null)) {
                throw ErreurApi.conflit("Un client utilise déjà l'email " + donnees.getEmail().trim() + ".");
            }
            Client c = new Client();
            copier(donnees, c);
            dao.ajouter(c);
            return c;
        });
    }

    public Client modifier(long id, Client donnees) {
        valider(donnees);
        return JpaUtil.ecrire(em -> {
            ClientDao dao = new ClientDao(em);
            Client c = dao.trouver(id);
            if (c == null) throw ErreurApi.introuvable("Client", id);
            if (dao.emailExiste(donnees.getEmail().trim(), id)) {
                throw ErreurApi.conflit("Un autre client utilise déjà l'email " + donnees.getEmail().trim() + ".");
            }
            copier(donnees, c); // entité gérée : l'UPDATE est fait au commit
            return c;
        });
    }

    public void supprimer(long id) {
        JpaUtil.ecrire(em -> {
            ClientDao dao = new ClientDao(em);
            Client c = dao.trouver(id);
            if (c == null) throw ErreurApi.introuvable("Client", id);
            long n = dao.nombreDeProjets(id);
            if (n > 0) {
                throw ErreurApi.conflit("Impossible de supprimer ce client : il a " + n + " projet(s). Supprimez d'abord ses projets.");
            }
            dao.supprimer(c);
            return null;
        });
    }

    private static void valider(Client c) {
        if (c == null) throw ErreurApi.invalide(List.of("Le corps de la requête est vide."));
        new Validation()
                .texte("prenom", c.getPrenom(), 2, 60)
                .texte("nom", c.getNom(), 2, 60)
                .texte("email", c.getEmail(), 5, 120).email("email", c.getEmail())
                .texte("telephone", c.getTelephone(), 8, 20).telephone("telephone", c.getTelephone())
                .texte("ville", c.getVille(), 2, 60)
                .verifier();
    }

    private static void copier(Client src, Client dst) {
        dst.setPrenom(src.getPrenom().trim());
        dst.setNom(src.getNom().trim());
        dst.setEmail(src.getEmail().trim().toLowerCase());
        dst.setTelephone(src.getTelephone().trim());
        dst.setVille(src.getVille().trim());
    }
}
