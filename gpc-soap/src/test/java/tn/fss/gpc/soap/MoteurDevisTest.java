package tn.fss.gpc.soap;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import tn.fss.gpc.soap.catalogue.DepotCatalogue;
import tn.fss.gpc.soap.metier.Devis;
import tn.fss.gpc.soap.metier.Financement;
import tn.fss.gpc.soap.metier.Installation;
import tn.fss.gpc.soap.metier.Phase;
import tn.fss.gpc.soap.service.ComposantIntrouvableException;
import tn.fss.gpc.soap.service.DevisService;
import tn.fss.gpc.soap.service.DonneesInvalidesException;

import static org.junit.jupiter.api.Assertions.*;

class MoteurDevisTest {

    static DevisService service;

    @BeforeAll
    static void init() {
        service = new DevisService(new DepotCatalogue());
    }

    @Test
    void maisonMonophaseeAvecProsol() throws Exception {
        Devis d = service.calculerDevis(new Installation(4800, 60, Phase.MONO, Financement.PROSOL));
        assertEquals(3.30, d.getPuissanceKwc(), 0.01, "4800 kWh / 1600 = 3 kWc visés ; INV-3.6 impose au moins 3,24 kWc -> 6 x 550 W");
        assertTrue(d.getLignes().stream().anyMatch(l -> l.getSku().equals("INV-3.6")));
        assertTrue(d.getSubventionProsol() > 0);
        assertEquals(d.getTotalTTC() - d.getSubventionProsol(), d.getNetAPayer(), 0.01);
        assertTrue(d.getRetourInvestissementAns() > 0 && d.getRetourInvestissementAns() < 25);
    }

    @Test
    void grosseConsommationTriphasee() throws Exception {
        Devis d = service.calculerDevis(new Installation(14500, 120, Phase.TRI, Financement.CREDIT));
        assertTrue(d.getLignes().stream().anyMatch(l -> l.getSku().startsWith("INV-T")));
        assertTrue(d.getLignes().stream().anyMatch(l -> l.getSku().startsWith("BRK-AC4")));
        assertEquals(0, d.getAcompte(), 0.001);
    }

    @Test
    void toitTropPetitDonneUneFault() {
        DonneesInvalidesException e = assertThrows(DonneesInvalidesException.class,
                () -> service.calculerDevis(new Installation(6000, 5, Phase.MONO, Financement.COMPTANT)));
        assertEquals("TOIT_TROP_PETIT", e.getFaultInfo().getCode());
    }

    @Test
    void consommationNegativeDonneUneFault() {
        DonneesInvalidesException e = assertThrows(DonneesInvalidesException.class,
                () -> service.calculerDevis(new Installation(-10, 60, Phase.MONO, Financement.COMPTANT)));
        assertEquals("CONSOMMATION_INVALIDE", e.getFaultInfo().getCode());
    }

    @Test
    void composantInconnu() {
        assertThrows(ComposantIntrouvableException.class, () -> service.getComposant("XX-999"));
    }

    @Test
    void filtreXPathParCategorie() throws Exception {
        assertEquals(4, service.listerComposants("onduleur").size());
        assertEquals(21, service.listerComposants("").size());
        assertThrows(DonneesInvalidesException.class, () -> service.listerComposants("batterie"));
    }
}
