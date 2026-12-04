package tn.fss.gpc.rest.web;

import tn.fss.gpc.rest.metier.ClientService;
import tn.fss.gpc.rest.metier.ComposantService;
import tn.fss.gpc.rest.metier.ProjetService;
import tn.fss.gpc.rest.soap.PasserelleSoap;

/** Instances uniques de la couche métier, partagées par les ressources REST. */
final class Services {

    static final PasserelleSoap SOAP = new PasserelleSoap();
    static final ClientService CLIENTS = new ClientService();
    static final ComposantService COMPOSANTS = new ComposantService();
    static final ProjetService PROJETS = new ProjetService(SOAP);

    private Services() {
    }
}
