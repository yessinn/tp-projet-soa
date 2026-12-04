package tn.fss.gpc.rest.metier;

/**
 * Corps JSON reçu par POST /api/projets et PUT /api/projets/{id}.
 * On reçoit l'identifiant du client (clientId) et non l'objet client complet.
 * Les énumérations sont reçues en texte pour pouvoir renvoyer une erreur 400 claire.
 */
public class ProjetRequete {

    public String reference;
    public Long clientId;
    public String adresse;
    public Double consommationKwh;
    public Double surfaceToitM2;
    public String phase;
    public String financement;
    public String statut;
}
