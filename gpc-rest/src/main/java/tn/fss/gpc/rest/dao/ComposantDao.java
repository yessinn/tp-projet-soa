package tn.fss.gpc.rest.dao;

import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import tn.fss.gpc.rest.model.Composant;

import java.util.List;

/** Accès aux données des composants en stock. */
public class ComposantDao {

    private final EntityManager em;

    public ComposantDao(EntityManager em) {
        this.em = em;
    }

    public List<Composant> lister(String categorie, String entrepot, boolean stockBas) {
        StringBuilder jpql = new StringBuilder("SELECT c FROM Composant c WHERE 1 = 1");
        if (categorie != null && !categorie.isBlank()) jpql.append(" AND c.categorie = :cat");
        if (entrepot != null && !entrepot.isBlank()) jpql.append(" AND c.entrepot = :ent");
        if (stockBas) jpql.append(" AND c.stock < c.stockMinimum");
        jpql.append(" ORDER BY c.entrepot, c.categorie, c.sku");
        TypedQuery<Composant> q = em.createQuery(jpql.toString(), Composant.class);
        if (categorie != null && !categorie.isBlank()) q.setParameter("cat", categorie.trim());
        if (entrepot != null && !entrepot.isBlank()) q.setParameter("ent", entrepot.trim().toUpperCase());
        return q.getResultList();
    }

    public Composant trouver(long id) {
        return em.find(Composant.class, id);
    }

    public boolean skuExiste(String sku, Long saufId) {
        Long n = em.createQuery("SELECT COUNT(c) FROM Composant c WHERE c.sku = :s AND c.id <> :id", Long.class)
                .setParameter("s", sku).setParameter("id", saufId == null ? -1L : saufId).getSingleResult();
        return n > 0;
    }

    public void ajouter(Composant c) {
        em.persist(c);
    }

    public void supprimer(Composant c) {
        em.remove(c);
    }
}
