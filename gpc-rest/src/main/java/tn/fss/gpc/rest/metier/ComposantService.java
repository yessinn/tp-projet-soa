package tn.fss.gpc.rest.metier;

import tn.fss.gpc.rest.dao.ComposantDao;
import tn.fss.gpc.rest.dao.JpaUtil;
import tn.fss.gpc.rest.model.Composant;

import java.util.List;
import java.util.Set;

/** Règles métier du stock : SKU unique et bien formé, prix positif, entrepôt et catégorie connus. */
public class ComposantService {

    public static final Set<String> CATEGORIES =
            Set.of("panneau", "onduleur", "structure", "disjoncteur", "coffret", "cable", "accessoire");
    public static final Set<String> ENTREPOTS = Set.of("W1", "W2");

    public List<Composant> lister(String categorie, String entrepot, boolean stockBas) {
        return JpaUtil.lire(em -> new ComposantDao(em).lister(categorie, entrepot, stockBas));
    }

    public Composant trouver(long id) {
        return JpaUtil.lire(em -> {
            Composant c = new ComposantDao(em).trouver(id);
            if (c == null) throw ErreurApi.introuvable("Composant", id);
            return c;
        });
    }

    public Composant creer(Composant donnees) {
        valider(donnees);
        return JpaUtil.ecrire(em -> {
            ComposantDao dao = new ComposantDao(em);
            if (dao.skuExiste(donnees.getSku().trim(), null)) {
                throw ErreurApi.conflit("Le SKU " + donnees.getSku().trim() + " existe déjà.");
            }
            Composant c = new Composant();
            copier(donnees, c);
            dao.ajouter(c);
            return c;
        });
    }

    public Composant modifier(long id, Composant donnees) {
        valider(donnees);
        return JpaUtil.ecrire(em -> {
            ComposantDao dao = new ComposantDao(em);
            Composant c = dao.trouver(id);
            if (c == null) throw ErreurApi.introuvable("Composant", id);
            if (dao.skuExiste(donnees.getSku().trim(), id)) {
                throw ErreurApi.conflit("Le SKU " + donnees.getSku().trim() + " est déjà utilisé par un autre composant.");
            }
            copier(donnees, c);
            return c;
        });
    }

    public void supprimer(long id) {
        JpaUtil.ecrire(em -> {
            ComposantDao dao = new ComposantDao(em);
            Composant c = dao.trouver(id);
            if (c == null) throw ErreurApi.introuvable("Composant", id);
            dao.supprimer(c);
            return null;
        });
    }

    private static void valider(Composant c) {
        if (c == null) throw ErreurApi.invalide(List.of("Le corps de la requête est vide."));
        new Validation()
                .texte("sku", c.getSku(), 4, 20).sku("sku", c.getSku())
                .texte("designation", c.getDesignation(), 2, 120)
                .texte("marque", c.getMarque(), 2, 80)
                .parmi("categorie", c.getCategorie(), CATEGORIES)
                .parmi("entrepot", c.getEntrepot(), ENTREPOTS)
                .nombre("prixUnitaire", c.getPrixUnitaire(), 0.001, 100_000)
                .nombre("stock", c.getStock(), 0, 1_000_000)
                .nombre("stockMinimum", c.getStockMinimum(), 0, 1_000_000)
                .verifier();
    }

    private static void copier(Composant src, Composant dst) {
        dst.setSku(src.getSku().trim());
        dst.setDesignation(src.getDesignation().trim());
        dst.setMarque(src.getMarque().trim());
        dst.setCategorie(src.getCategorie().trim());
        dst.setEntrepot(src.getEntrepot().trim());
        dst.setPrixUnitaire(src.getPrixUnitaire());
        dst.setStock(src.getStock());
        dst.setStockMinimum(src.getStockMinimum());
    }
}
