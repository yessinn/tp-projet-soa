package tn.fss.gpc.soap.metier;

import tn.fss.gpc.soap.catalogue.DepotCatalogue;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Couche métier : dimensionne une installation photovoltaïque raccordée au réseau et la chiffre.
 *
 *  besoin annuel  = consommation x (1 + hausse prévue)
 *  puissance visée = besoin / productible de Sfax (1600 kWh par kWc et par an)
 *  limite du toit  = surface x 60 % utilisable / surface d'un panneau
 *  choix           pour chaque onduleur de la bonne phase et chaque panneau : le nombre de panneaux qui garde
 *                  le rapport DC/AC dans [0,9 ; 1,3] et tient sur le toit ; on garde le plus proche du besoin
 *  disjoncteur AC  plus petit calibre >= 1,25 x puissance onduleur / tension
 *  prix            catalogue + 25 % de marge, main-d'œuvre par kWc, frais STEG, TVA 19 %
 *
 * Les valeurs sont des hypothèses de travail reprises du projet GPC (IEEE IAS TSYP14).
 */
public class MoteurDevis {

    // ---- Hypothèses de dimensionnement
    static final double PRODUCTIBLE_KWH_PAR_KWC = 1600;
    static final double PART_TOIT_UTILISABLE = 0.6;
    static final double DC_AC_MIN = 0.9;
    static final double DC_AC_MAX = 1.3;
    static final double FACTEUR_DISJONCTEUR = 1.25;
    static final int[] CALIBRES = {10, 16, 20, 25, 32, 40, 50, 63};

    // ---- Hypothèses de prix (TND)
    static final double MARGE_PCT = 25;
    static final double MAIN_OEUVRE_PAR_KWC = 300;
    static final double FRAIS_ADMINISTRATIFS = 250;
    static final double TVA_PCT = 19;
    static final double TARIF_STEG_KWH = 0.30;
    static final double SUBVENTION_PROSOL_PAR_KWC = 500;
    static final double PLAFOND_PROSOL = 1500;
    static final int VALIDITE_JOURS = 30;

    // ---- Composants utilisés par le dimensionnement (puissances et prix lus dans le catalogue)
    static final List<String> PANNEAUX = List.of("PV-450", "PV-550");
    static final List<String> ONDULEURS_MONO = List.of("INV-3.6", "INV-5.0");
    static final List<String> ONDULEURS_TRI = List.of("INV-T6", "INV-T10");
    static final Map<Integer, String> DISJ_AC_MONO = Map.of(20, "BRK-AC-20", 32, "BRK-AC-32");
    static final Map<Integer, String> DISJ_AC_TRI = Map.of(16, "BRK-AC4-16", 20, "BRK-AC4-20");

    private static final AtomicInteger COMPTEUR = new AtomicInteger();

    private final DepotCatalogue catalogue;

    public MoteurDevis(DepotCatalogue catalogue) {
        this.catalogue = catalogue;
    }

    public Devis calculer(Installation in) {
        valider(in);
        List<String> explications = new ArrayList<>();

        // 1. Besoin et puissance visée
        double besoin = in.getConsommationAnnuelleKwh() * (1 + in.getAugmentationPct() / 100);
        double cibleKwc = besoin / PRODUCTIBLE_KWH_PAR_KWC;
        double surfaceUtile = in.getSurfaceToitM2() * PART_TOIT_UTILISABLE;
        explications.add(String.format(Locale.FRANCE,
                "Besoin annuel %.0f kWh / %.0f kWh par kWc = %.2f kWc visés.", besoin, PRODUCTIBLE_KWH_PAR_KWC, cibleKwc));

        // 2. Choix onduleur + panneau
        Choix meilleur = null;
        List<String> onduleurs = in.getPhase() == Phase.MONO ? ONDULEURS_MONO : ONDULEURS_TRI;
        for (String skuOnd : onduleurs) {
            int wOnd = catalogue.exiger(skuOnd).puissanceW();
            for (String skuPv : PANNEAUX) {
                Composant pv = catalogue.exiger(skuPv);
                int wPv = pv.puissanceW();
                double surfacePv = pv.getCaracteristiques().getSurfaceM2();
                int nMin = (int) Math.ceil(DC_AC_MIN * wOnd / wPv);
                int nMax = Math.min((int) Math.floor(DC_AC_MAX * wOnd / wPv), (int) Math.floor(surfaceUtile / surfacePv));
                if (nMin > nMax) {
                    continue;
                }
                int n = Math.min(Math.max((int) Math.round(cibleKwc * 1000 / wPv), nMin), nMax);
                double kwc = n * wPv / 1000.0;
                Choix c = new Choix(skuOnd, wOnd, skuPv, n, kwc, Math.abs(kwc - cibleKwc));
                if (meilleur == null || c.ecart < meilleur.ecart - 1e-9 || (Math.abs(c.ecart - meilleur.ecart) < 1e-9 && c.n < meilleur.n)) {
                    meilleur = c;
                }
            }
        }
        if (meilleur == null) {
            throw new RegleMetierException("TOIT_TROP_PETIT", String.format(Locale.FRANCE,
                    "Surface utile du toit %.0f m² trop petite pour un kit %s du catalogue.",
                    surfaceUtile, in.getPhase() == Phase.MONO ? "monophasé" : "triphasé"));
        }
        explications.add(String.format(Locale.FRANCE, "Kit retenu : %d x %s avec l'onduleur %s (rapport DC/AC %.2f).",
                meilleur.n, meilleur.skuPv, meilleur.skuOnd, meilleur.kwc * 1000 / meilleur.wOnd));

        // 3. Disjoncteur AC
        double tension = in.getPhase() == Phase.MONO ? 230 : Math.sqrt(3) * 400;
        double courant = FACTEUR_DISJONCTEUR * meilleur.wOnd / tension;
        int calibre = 0;
        for (int c : CALIBRES) {
            if (c >= courant) { calibre = c; break; }
        }
        Map<Integer, String> famille = in.getPhase() == Phase.MONO ? DISJ_AC_MONO : DISJ_AC_TRI;
        final int cal = calibre;
        String skuAc = famille.keySet().stream().filter(r -> r >= cal).sorted().map(famille::get).findFirst()
                .orElseThrow(() -> new RegleMetierException("DISJONCTEUR_INDISPONIBLE",
                        "Aucun disjoncteur AC de " + cal + " A au catalogue pour cet onduleur."));

        // 4. Nomenclature (mêmes ratios que les modèles de kit GPC)
        int n = meilleur.n;
        int chaines = n <= 12 ? 1 : 2;
        Map<String, Integer> kit = new LinkedHashMap<>();
        kit.put(meilleur.skuPv, n);
        kit.put(meilleur.skuOnd, 1);
        kit.put("BRK-DC-16", chaines);
        kit.put(skuAc, 1);
        kit.put("CAB-MC4-M", 2 * chaines);
        kit.put("CAB-MC4-F", 2 * chaines);
        kit.put("BOX-BRK", 2);
        kit.put("BOX-INV", 1);
        kit.put("BAL-25", n);
        kit.put("RAIL-2M", (int) Math.ceil(n / 2.0));
        kit.put("RAIL-1M", (int) Math.ceil(1.5 * n));
        kit.put("CLAMP-AL", (int) Math.ceil(n / 2.0));
        kit.put("CAB-EARTH-6", 1);
        kit.put("TIE-CAB", 1);

        // 5. Chiffrage
        Devis d = new Devis();
        double materiel = 0;
        for (Map.Entry<String, Integer> e : kit.entrySet()) {
            Composant c = catalogue.exiger(e.getKey());
            double prixVente = Arrondi.dinars(c.getPrixUnitaire() * (1 + MARGE_PCT / 100));
            LigneDevis l = new LigneDevis(c.getSku(), c.getDesignation(), e.getValue(), prixVente);
            d.getLignes().add(l);
            materiel += l.getTotal();
        }
        materiel = Arrondi.dinars(materiel);
        double mainOeuvre = Arrondi.dinars(meilleur.kwc * MAIN_OEUVRE_PAR_KWC);
        double totalHT = Arrondi.dinars(materiel + mainOeuvre + FRAIS_ADMINISTRATIFS);
        double tva = Arrondi.dinars(totalHT * TVA_PCT / 100);
        double ttc = Arrondi.dinars(totalHT + tva);

        double subvention = in.getFinancement() == Financement.PROSOL
                ? Arrondi.dinars(Math.min(meilleur.kwc * SUBVENTION_PROSOL_PAR_KWC, PLAFOND_PROSOL)) : 0;
        double net = Arrondi.dinars(ttc - subvention);
        double acomptePct = switch (in.getFinancement()) {
            case COMPTANT -> 50;
            case PROSOL -> 30;
            case CREDIT -> 0; // la banque règle GPC, le client rembourse la banque
        };

        double production = meilleur.kwc * PRODUCTIBLE_KWH_PAR_KWC;
        double economie = Arrondi.dinars(production * TARIF_STEG_KWH);

        d.setReference(nouvelleReference());
        d.setReferenceProjet(in.getReferenceProjet());
        d.setDateEmission(LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE));
        d.setValiditeJours(VALIDITE_JOURS);
        d.setPhase(in.getPhase());
        d.setFinancement(in.getFinancement());
        d.setBesoinAnnuelKwh(Arrondi.un(besoin));
        d.setPuissanceKwc(Arrondi.deux(meilleur.kwc));
        d.setNombrePanneaux(n);
        d.setProductionAnnuelleKwh(Arrondi.un(production));
        d.setTauxCouverturePct(Arrondi.un(Math.min(100, production / besoin * 100)));
        d.setTotalMateriel(materiel);
        d.setMainOeuvre(mainOeuvre);
        d.setFraisAdministratifs(FRAIS_ADMINISTRATIFS);
        d.setTotalHT(totalHT);
        d.setTauxTvaPct(TVA_PCT);
        d.setMontantTva(tva);
        d.setTotalTTC(ttc);
        d.setSubventionProsol(subvention);
        d.setNetAPayer(net);
        d.setAcomptePct(acomptePct);
        d.setAcompte(Arrondi.dinars(net * acomptePct / 100));
        d.setEconomieAnnuelle(economie);
        d.setRetourInvestissementAns(Arrondi.un(net / economie));

        explications.add(String.format(Locale.FRANCE,
                "Matériel %.3f TND (prix catalogue + %.0f %% de marge), main-d'œuvre %.2f kWc x %.0f TND, dossier STEG %.0f TND.",
                materiel, MARGE_PCT, meilleur.kwc, MAIN_OEUVRE_PAR_KWC, FRAIS_ADMINISTRATIFS));
        if (subvention > 0) {
            explications.add(String.format(Locale.FRANCE, "Subvention ANME PROSOL Elec : %.0f TND déduits.", subvention));
        }
        explications.add(String.format(Locale.FRANCE,
                "Économie %.0f TND/an = %.0f kWh x %.2f TND/kWh ; retour sur investissement en %.1f ans (durée de vie des panneaux : 25 ans).",
                economie, production, TARIF_STEG_KWH, d.getRetourInvestissementAns()));
        d.setExplications(explications);
        return d;
    }

    /** Règles de validation des données d'entrée (cohérence métier). */
    private void valider(Installation in) {
        if (in == null) {
            throw new RegleMetierException("DONNEES_MANQUANTES", "La demande d'installation est vide.");
        }
        if (in.getPhase() == null) {
            throw new RegleMetierException("PHASE_MANQUANTE", "Le raccordement doit être MONO ou TRI.");
        }
        if (in.getFinancement() == null) {
            throw new RegleMetierException("FINANCEMENT_MANQUANT", "Le financement doit être COMPTANT, CREDIT ou PROSOL.");
        }
        if (in.getConsommationAnnuelleKwh() < 500 || in.getConsommationAnnuelleKwh() > 100_000) {
            throw new RegleMetierException("CONSOMMATION_INVALIDE",
                    "La consommation annuelle doit être comprise entre 500 et 100 000 kWh (reçu : "
                            + in.getConsommationAnnuelleKwh() + ").");
        }
        if (in.getSurfaceToitM2() <= 0 || in.getSurfaceToitM2() > 5000) {
            throw new RegleMetierException("SURFACE_INVALIDE",
                    "La surface du toit doit être comprise entre 1 et 5 000 m² (reçu : " + in.getSurfaceToitM2() + ").");
        }
        if (in.getAugmentationPct() < 0 || in.getAugmentationPct() > 200) {
            throw new RegleMetierException("AUGMENTATION_INVALIDE", "La hausse prévue doit être entre 0 et 200 %.");
        }
    }

    private static String nouvelleReference() {
        return "DEV-" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss"))
                + "-" + String.format("%03d", COMPTEUR.incrementAndGet() % 1000);
    }

    private record Choix(String skuOnd, int wOnd, String skuPv, int n, double kwc, double ecart) {
    }
}
