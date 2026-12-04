package tn.fss.gpc.rest.dao;

import jakarta.persistence.EntityManager;
import tn.fss.gpc.rest.model.Client;

import java.util.List;

/** Accès aux données des clients (requêtes JPQL). */
public class ClientDao {

    private final EntityManager em;

    public ClientDao(EntityManager em) {
        this.em = em;
    }

    public List<Client> lister(String recherche) {
        if (recherche == null || recherche.isBlank()) {
            return em.createQuery("SELECT c FROM Client c ORDER BY c.nom, c.prenom", Client.class).getResultList();
        }
        String motif = "%" + recherche.trim().toLowerCase() + "%";
        return em.createQuery("SELECT c FROM Client c WHERE LOWER(c.nom) LIKE :m OR LOWER(c.prenom) LIKE :m "
                        + "OR LOWER(c.ville) LIKE :m OR LOWER(c.email) LIKE :m ORDER BY c.nom, c.prenom", Client.class)
                .setParameter("m", motif).getResultList();
    }

    public Client trouver(long id) {
        return em.find(Client.class, id);
    }

    public boolean emailExiste(String email, Long saufId) {
        Long n = em.createQuery("SELECT COUNT(c) FROM Client c WHERE LOWER(c.email) = :e AND c.id <> :id", Long.class)
                .setParameter("e", email.toLowerCase()).setParameter("id", saufId == null ? -1L : saufId).getSingleResult();
        return n > 0;
    }

    public long nombreDeProjets(long clientId) {
        return em.createQuery("SELECT COUNT(p) FROM Projet p WHERE p.client.id = :id", Long.class)
                .setParameter("id", clientId).getSingleResult();
    }

    public void ajouter(Client c) {
        em.persist(c);
    }

    public void supprimer(Client c) {
        em.remove(c);
    }
}
