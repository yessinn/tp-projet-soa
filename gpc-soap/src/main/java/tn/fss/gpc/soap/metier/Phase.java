package tn.fss.gpc.soap.metier;

import jakarta.xml.bind.annotation.XmlEnum;
import jakarta.xml.bind.annotation.XmlType;

/** Raccordement STEG : monophasé (230 V) ou triphasé (400 V). Devient un xs:enumeration dans le WSDL. */
@XmlType(name = "phase")
@XmlEnum
public enum Phase {
    MONO, TRI
}
