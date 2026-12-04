package tn.fss.gpc.soap.service;

import jakarta.jws.WebService;
import tn.fss.gpc.soap.catalogue.DepotCatalogue;
import tn.fss.gpc.soap.metier.Composant;
import tn.fss.gpc.soap.metier.Devis;
import tn.fss.gpc.soap.metier.Installation;
import tn.fss.gpc.soap.metier.MoteurDevis;
import tn.fss.gpc.soap.metier.RegleMetierException;

import java.util.List;
import java.util.Set;
import java.util.logging.Logger;

/**
 * Implémentation du service (le « skeleton » côté serveur est généré par JAX-WS à partir de cette classe).
 * Couche service : reçoit les objets désérialisés par JAXB, délègue à la couche métier
 * et traduit les erreurs métier en SOAP Faults.
 */
@WebService(
        serviceName = "DevisService",
        portName = "DevisServicePort",
        targetNamespace = DevisService.NS,
        endpointInterface = "tn.fss.gpc.soap.service.IDevisService")
public class DevisService implements IDevisService {

    public static final String NS = "http://soap.gpc.fss.tn/";
    private static final Logger LOG = Logger.getLogger(DevisService.class.getName());
    private static final Set<String> CATEGORIES =
            Set.of("panneau", "onduleur", "structure", "disjoncteur", "coffret", "cable", "accessoire");

    private final DepotCatalogue catalogue;
    private final MoteurDevis moteur;

    public DevisService() {
        this(new DepotCatalogue());
    }

    public DevisService(DepotCatalogue catalogue) {
        this.catalogue = catalogue;
        this.moteur = new MoteurDevis(catalogue);
    }

    @Override
    public Devis calculerDevis(Installation installation) throws DonneesInvalidesException {
        try {
            Devis d = moteur.calculer(installation);
            LOG.info(() -> "Devis " + d.getReference() + " : " + d.getPuissanceKwc() + " kWc, " + d.getTotalTTC() + " TND TTC");
            return d;
        } catch (RegleMetierException e) {
            LOG.warning(() -> "Demande refusée [" + e.getCode() + "] " + e.getMessage());
            throw new DonneesInvalidesException(e.getCode(), e.getMessage());
        }
    }

    @Override
    public Composant getComposant(String sku) throws ComposantIntrouvableException {
        return catalogue.trouver(sku).orElseThrow(() -> new ComposantIntrouvableException(sku));
    }

    @Override
    public List<Composant> listerComposants(String categorie) throws DonneesInvalidesException {
        if (categorie == null || categorie.isBlank()) {
            return catalogue.tous();
        }
        String c = categorie.trim().toLowerCase();
        if (!CATEGORIES.contains(c)) {
            throw new DonneesInvalidesException("CATEGORIE_INCONNUE",
                    "Catégorie '" + categorie + "' inconnue. Valeurs possibles : " + CATEGORIES);
        }
        return catalogue.parCategorie(c);
    }
}
