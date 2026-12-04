package tn.fss.gpc.rest.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

/**
 * Entité JPA : un projet d'installation solaire pour un client (table « projet »).
 * Les champs puissanceKwc, montantTtc, netAPayer et retourAns sont remplis par le service SOAP de devis.
 */
@Entity
@Table(name = "projet")
public class Projet {

    public enum Statut { DEMANDE, DEVIS, ACCEPTE, INSTALLE, ANNULE }
    public enum Phase { MONO, TRI }
    public enum Financement { COMPTANT, CREDIT, PROSOL }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 20)
    private String reference;

    /** Relation plusieurs-à-un : un client peut avoir plusieurs projets. */
    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "client_id", nullable = false)
    @JsonIgnore
    private Client client;

    @Column(nullable = false, length = 160)
    private String adresse;

    @Column(name = "consommation_kwh", nullable = false)
    private Double consommationKwh;

    @Column(name = "surface_toit_m2", nullable = false)
    private Double surfaceToitM2;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 4)
    private Phase phase;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private Financement financement;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 15)
    private Statut statut;

    @Column(name = "puissance_kwc")
    private Double puissanceKwc;

    @Column(name = "montant_ttc")
    private Double montantTtc;

    @Column(name = "net_a_payer")
    private Double netAPayer;

    @Column(name = "retour_ans")
    private Double retourAns;

    @Column(name = "date_creation", nullable = false, updatable = false)
    private LocalDateTime dateCreation;

    @Column(name = "date_devis")
    private LocalDateTime dateDevis;

    @PrePersist
    void avantInsertion() {
        if (dateCreation == null) {
            dateCreation = LocalDateTime.now();
        }
        if (statut == null) {
            statut = Statut.DEMANDE;
        }
    }

    /** Exposé en JSON à la place de l'objet client complet. */
    public Long getClientId() {
        return client == null ? null : client.getId();
    }

    public String getClientNom() {
        return client == null ? null : client.getPrenom() + " " + client.getNom();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getReference() { return reference; }
    public void setReference(String reference) { this.reference = reference; }
    public Client getClient() { return client; }
    public void setClient(Client client) { this.client = client; }
    public String getAdresse() { return adresse; }
    public void setAdresse(String adresse) { this.adresse = adresse; }
    public Double getConsommationKwh() { return consommationKwh; }
    public void setConsommationKwh(Double consommationKwh) { this.consommationKwh = consommationKwh; }
    public Double getSurfaceToitM2() { return surfaceToitM2; }
    public void setSurfaceToitM2(Double surfaceToitM2) { this.surfaceToitM2 = surfaceToitM2; }
    public Phase getPhase() { return phase; }
    public void setPhase(Phase phase) { this.phase = phase; }
    public Financement getFinancement() { return financement; }
    public void setFinancement(Financement financement) { this.financement = financement; }
    public Statut getStatut() { return statut; }
    public void setStatut(Statut statut) { this.statut = statut; }
    public Double getPuissanceKwc() { return puissanceKwc; }
    public void setPuissanceKwc(Double puissanceKwc) { this.puissanceKwc = puissanceKwc; }
    public Double getMontantTtc() { return montantTtc; }
    public void setMontantTtc(Double montantTtc) { this.montantTtc = montantTtc; }
    public Double getNetAPayer() { return netAPayer; }
    public void setNetAPayer(Double netAPayer) { this.netAPayer = netAPayer; }
    public Double getRetourAns() { return retourAns; }
    public void setRetourAns(Double retourAns) { this.retourAns = retourAns; }
    public LocalDateTime getDateCreation() { return dateCreation; }
    public void setDateCreation(LocalDateTime dateCreation) { this.dateCreation = dateCreation; }
    public LocalDateTime getDateDevis() { return dateDevis; }
    public void setDateDevis(LocalDateTime dateDevis) { this.dateDevis = dateDevis; }
}
