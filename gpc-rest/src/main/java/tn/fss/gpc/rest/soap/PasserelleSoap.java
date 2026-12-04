package tn.fss.gpc.rest.soap;

import jakarta.xml.ws.WebServiceException;
import tn.fss.gpc.client.FabriqueProxy;
import tn.fss.gpc.client.proxy.Devis;
import tn.fss.gpc.client.proxy.DevisService;
import tn.fss.gpc.client.proxy.DonneesInvalidesException;
import tn.fss.gpc.client.proxy.Financement;
import tn.fss.gpc.client.proxy.Installation;
import tn.fss.gpc.client.proxy.Phase;
import tn.fss.gpc.rest.metier.ErreurApi;
import tn.fss.gpc.rest.model.Projet;

import java.util.List;

/**
 * Le service REST devient client du service SOAP (composition de services, orchestration).
 * Il passe par le proxy généré par wsimport : pour le code Java, appeler calculerDevis(...)
 * ressemble à un appel local ; le proxy fabrique l'enveloppe SOAP et l'envoie en HTTP.
 *
 * Erreurs : SOAP Fault « DonneesInvalides » -> HTTP 422 ; service injoignable -> HTTP 503.
 */
public class PasserelleSoap {

    private final DevisService proxy;

    public PasserelleSoap() {
        this.proxy = FabriqueProxy.creer();
    }

    public DevisJson calculerDevis(Projet p) {
        Installation inst = new Installation();
        inst.setReferenceProjet(p.getReference());
        inst.setConsommationAnnuelleKwh(p.getConsommationKwh());
        inst.setAugmentationPct(0);
        inst.setSurfaceToitM2(p.getSurfaceToitM2());
        inst.setPhase(Phase.fromValue(p.getPhase().name()));
        inst.setFinancement(Financement.fromValue(p.getFinancement().name()));
        try {
            Devis d;
            synchronized (proxy) { // un proxy JAX-WS n'est pas garanti thread-safe
                d = proxy.calculerDevis(inst);
            }
            return DevisJson.depuis(d);
        } catch (DonneesInvalidesException e) {
            throw new ErreurApi(422, "DEVIS_REFUSE", "Le service SOAP a refusé la demande.",
                    List.of(e.getFaultInfo().getCode() + " : " + e.getFaultInfo().getMessage()));
        } catch (WebServiceException e) {
            throw new ErreurApi(503, "SOAP_INDISPONIBLE",
                    "Le service SOAP de devis ne répond pas (" + FabriqueProxy.adresse() + "). Lancez ServeurJWS.");
        }
    }

    /** Ping du service SOAP pour l'écran d'état. */
    public boolean disponible() {
        try {
            synchronized (proxy) {
                proxy.getComposant("PV-450");
            }
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}
