package tn.fss.gpc.soap.service;

import jakarta.jws.WebMethod;
import jakarta.jws.WebParam;
import jakarta.jws.WebResult;
import jakarta.jws.WebService;
import tn.fss.gpc.soap.metier.Composant;
import tn.fss.gpc.soap.metier.Devis;
import tn.fss.gpc.soap.metier.Installation;

import java.util.List;

/**
 * Contrat du service (Service Endpoint Interface).
 * JAX-WS génère le WSDL à partir de ces annotations : chaque @WebMethod devient une
 * &lt;wsdl:operation&gt;, chaque @WebParam un élément du message d'entrée, chaque
 * exception @WebFault un &lt;wsdl:fault&gt;.
 */
@WebService(name = "DevisService", targetNamespace = DevisService.NS)
public interface IDevisService {

    /** Dimensionne et chiffre une installation solaire (objets métier échangés via JAXB). */
    @WebMethod(operationName = "calculerDevis")
    @WebResult(name = "devis")
    Devis calculerDevis(@WebParam(name = "installation") Installation installation)
            throws DonneesInvalidesException;

    /** Renvoie un composant du catalogue par son SKU (ex. PV-450). */
    @WebMethod(operationName = "getComposant")
    @WebResult(name = "composant")
    Composant getComposant(@WebParam(name = "sku") String sku)
            throws ComposantIntrouvableException;

    /** Liste les composants, filtrés par catégorie (vide = tous). Le filtre utilise XPath. */
    @WebMethod(operationName = "listerComposants")
    @WebResult(name = "composant")
    List<Composant> listerComposants(@WebParam(name = "categorie") String categorie)
            throws DonneesInvalidesException;
}
