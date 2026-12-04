package tn.fss.gpc.soap.metier;

import jakarta.xml.bind.annotation.XmlEnum;
import jakarta.xml.bind.annotation.XmlType;

/**
 * Mode de paiement du devis :
 * COMPTANT (acompte de 50 % à la signature), CREDIT (la banque paie GPC),
 * PROSOL (subvention ANME PROSOL Elec déduite, acompte de 30 %).
 */
@XmlType(name = "financement")
@XmlEnum
public enum Financement {
    COMPTANT, CREDIT, PROSOL
}
