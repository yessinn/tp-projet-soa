package tn.fss.gpc.rest.metier;

import tn.fss.gpc.rest.dao.ClientDao;
import tn.fss.gpc.rest.dao.JpaUtil;
import tn.fss.gpc.rest.dao.ProjetDao;
import tn.fss.gpc.rest.model.Client;
import tn.fss.gpc.rest.model.Projet;
import tn.fss.gpc.rest.soap.DevisJson;
import tn.fss.gpc.rest.soap.PasserelleSoap;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Règles métier des projets :
 *  - le client doit exister (clé étrangère) ;
 *  - la référence est unique (générée si absente) ;
 *  - un projet ne passe à ACCEPTE ou INSTALLE qu'après un devis ;
 *  - le devis est calculé par le service SOAP puis enregistré dans le projet.
 */
public class ProjetService {

    private static final Set<String> PHASES = noms(Projet.Phase.values());
    private static final Set<String> FINANCEMENTS = noms(Projet.Financement.values());
    private static final Set<String> STATUTS = noms(Projet.Statut.values());

    private final PasserelleSoap soap;

    public ProjetService(PasserelleSoap soap) {
        this.soap = soap;
    }

    public List<Projet> lister(String statut, Long clientId) {
        Projet.Statut st = null;
        if (statut != null && !statut.isBlank()) {
            new Validation().parmi("statut", statut.toUpperCase(), STATUTS).verifier();
            st = Projet.Statut.valueOf(statut.toUpperCase());
        }
        Projet.Statut filtre = st;
        return JpaUtil.lire(em -> new ProjetDao(em).lister(filtre, clientId));
    }

    public Projet trouver(long id) {
        return JpaUtil.lire(em -> {
            Projet p = new ProjetDao(em).trouver(id);
            if (p == null) throw ErreurApi.introuvable("Projet", id);
            return p;
        });
    }

    public Projet creer(ProjetRequete r) {
        valider(r, false);
        return JpaUtil.ecrire(em -> {
            ProjetDao dao = new ProjetDao(em);
            Client client = new ClientDao(em).trouver(r.clientId);
            if (client == null) throw ErreurApi.introuvable("Client", r.clientId);
            String ref = r.reference == null || r.reference.isBlank() ? dao.prochaineReference() : r.reference.trim();
            if (dao.referenceExiste(ref, null)) throw ErreurApi.conflit("La référence " + ref + " existe déjà.");
            Projet p = new Projet();
            p.setReference(ref);
            p.setClient(client);
            copier(r, p);
            p.setStatut(Projet.Statut.DEMANDE);
            dao.ajouter(p);
            return p;
        });
    }

    public Projet modifier(long id, ProjetRequete r) {
        valider(r, true);
        return JpaUtil.ecrire(em -> {
            ProjetDao dao = new ProjetDao(em);
            Projet p = dao.trouver(id);
            if (p == null) throw ErreurApi.introuvable("Projet", id);
            Client client = new ClientDao(em).trouver(r.clientId);
            if (client == null) throw ErreurApi.introuvable("Client", r.clientId);
            if (r.reference != null && !r.reference.isBlank()) {
                if (dao.referenceExiste(r.reference.trim(), id)) {
                    throw ErreurApi.conflit("La référence " + r.reference.trim() + " existe déjà.");
                }
                p.setReference(r.reference.trim());
            }

            boolean donneesTechniquesChangees = !p.getConsommationKwh().equals(r.consommationKwh)
                    || !p.getSurfaceToitM2().equals(r.surfaceToitM2)
                    || p.getPhase() != Projet.Phase.valueOf(r.phase.toUpperCase())
                    || p.getFinancement() != Projet.Financement.valueOf(r.financement.toUpperCase());

            p.setClient(client);
            copier(r, p);

            Projet.Statut nouveau = r.statut == null || r.statut.isBlank()
                    ? p.getStatut() : Projet.Statut.valueOf(r.statut.toUpperCase());
            if (donneesTechniquesChangees && p.getMontantTtc() != null) {
                // L'ancien devis ne correspond plus : on l'efface, il faudra le recalculer
                effacerDevis(p);
                if (nouveau != Projet.Statut.ANNULE) nouveau = Projet.Statut.DEMANDE;
            }
            if ((nouveau == Projet.Statut.ACCEPTE || nouveau == Projet.Statut.INSTALLE) && p.getMontantTtc() == null) {
                throw ErreurApi.conflit("Le projet doit avoir un devis avant de passer au statut " + nouveau + ".");
            }
            p.setStatut(nouveau);
            return p;
        });
    }

    public void supprimer(long id) {
        JpaUtil.ecrire(em -> {
            ProjetDao dao = new ProjetDao(em);
            Projet p = dao.trouver(id);
            if (p == null) throw ErreurApi.introuvable("Projet", id);
            if (p.getStatut() == Projet.Statut.INSTALLE) {
                throw ErreurApi.conflit("Un projet installé ne peut pas être supprimé (garantie et suivi).");
            }
            dao.supprimer(p);
            return null;
        });
    }

    /** POST /api/projets/{id}/devis : appelle le service SOAP puis enregistre le résumé du devis. */
    public DevisJson calculerDevis(long id) {
        Projet p = trouver(id);
        if (p.getStatut() == Projet.Statut.INSTALLE || p.getStatut() == Projet.Statut.ANNULE) {
            throw ErreurApi.conflit("Pas de nouveau devis pour un projet " + p.getStatut() + ".");
        }
        DevisJson devis = soap.calculerDevis(p); // appel SOAP (hors transaction)
        JpaUtil.ecrire(em -> {
            Projet q = new ProjetDao(em).trouver(id);
            q.setPuissanceKwc(devis.puissanceKwc);
            q.setMontantTtc(devis.totalTTC);
            q.setNetAPayer(devis.netAPayer);
            q.setRetourAns(devis.retourInvestissementAns);
            q.setDateDevis(LocalDateTime.now());
            if (q.getStatut() == Projet.Statut.DEMANDE) q.setStatut(Projet.Statut.DEVIS);
            return q;
        });
        return devis;
    }

    private static void effacerDevis(Projet p) {
        p.setPuissanceKwc(null);
        p.setMontantTtc(null);
        p.setNetAPayer(null);
        p.setRetourAns(null);
        p.setDateDevis(null);
    }

    private static void valider(ProjetRequete r, boolean modification) {
        if (r == null) throw ErreurApi.invalide(List.of("Le corps de la requête est vide."));
        Validation v = new Validation()
                .si(r.clientId == null, "clientId est obligatoire.")
                .texte("adresse", r.adresse, 5, 160)
                .nombre("consommationKwh", r.consommationKwh, 500, 100_000)
                .nombre("surfaceToitM2", r.surfaceToitM2, 1, 5000)
                .parmi("phase", r.phase == null ? null : r.phase.toUpperCase(), PHASES)
                .parmi("financement", r.financement == null ? null : r.financement.toUpperCase(), FINANCEMENTS);
        if (r.reference != null && !r.reference.isBlank()) {
            v.si(!r.reference.trim().matches("[A-Z0-9-]{3,20}"), "reference : 3 à 20 caractères A-Z, 0-9 ou '-'.");
        }
        if (modification && r.statut != null && !r.statut.isBlank()) {
            v.parmi("statut", r.statut.toUpperCase(), STATUTS);
        }
        v.verifier();
    }

    private static void copier(ProjetRequete r, Projet p) {
        p.setAdresse(r.adresse.trim());
        p.setConsommationKwh(r.consommationKwh);
        p.setSurfaceToitM2(r.surfaceToitM2);
        p.setPhase(Projet.Phase.valueOf(r.phase.toUpperCase()));
        p.setFinancement(Projet.Financement.valueOf(r.financement.toUpperCase()));
    }

    private static Set<String> noms(Enum<?>[] valeurs) {
        return Arrays.stream(valeurs).map(Enum::name).collect(Collectors.toCollection(java.util.LinkedHashSet::new));
    }
}
