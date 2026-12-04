package tn.fss.gpc.rest.dao;

import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import tn.fss.gpc.rest.model.Projet;

import java.time.Year;
import java.util.List;

/** Accès aux données des projets d'installation. */
public class ProjetDao {

    private final EntityManager em;

    public ProjetDao(EntityManager em) {
        this.em = em;
    }

    public List<Projet> lister(Projet.Statut statut, Long clientId) {
        StringBuilder jpql = new StringBuilder("SELECT p FROM Projet p WHERE 1 = 1");
        if (statut != null) jpql.append(" AND p.statut = :st");
        if (clientId != null) jpql.append(" AND p.client.id = :cl");
        jpql.append(" ORDER BY p.dateCreation DESC, p.id DESC");
        TypedQuery<Projet> q = em.createQuery(jpql.toString(), Projet.class);
        if (statut != null) q.setParameter("st", statut);
        if (clientId != null) q.setParameter("cl", clientId);
        return q.getResultList();
    }

    public Projet trouver(long id) {
        return em.find(Projet.class, id);
    }

    public boolean referenceExiste(String reference, Long saufId) {
        Long n = em.createQuery("SELECT COUNT(p) FROM Projet p WHERE p.reference = :r AND p.id <> :id", Long.class)
                .setParameter("r", reference).setParameter("id", saufId == null ? -1L : saufId).getSingleResult();
        return n > 0;
    }

    /** Prochaine référence libre de l'année : GPC-2026-006 ... */
    public String prochaineReference() {
        String prefixe = "GPC-" + Year.now().getValue() + "-";
        List<String> refs = em.createQuery("SELECT p.reference FROM Projet p WHERE p.reference LIKE :p", String.class)
                .setParameter("p", prefixe + "%").getResultList();
        int max = 0;
        for (String r : refs) {
            try {
                max = Math.max(max, Integer.parseInt(r.substring(prefixe.length())));
            } catch (NumberFormatException ignored) {
                // référence saisie à la main, hors séquence
            }
        }
        return prefixe + String.format("%03d", max + 1);
    }

    public void ajouter(Projet p) {
        em.persist(p);
    }

    public void supprimer(Projet p) {
        em.remove(p);
    }
}
