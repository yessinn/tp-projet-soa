import { useEffect, useState } from "react";
import { api, Composant, Projet, Sante, tnd } from "../api";
import { BlocErreur } from "../ui";

/** Tableau de bord : état des services (REST, MySQL, SOAP) et chiffres clés. */
export function Accueil({ aller }: { aller: (page: string) => void }) {
  const [sante, setSante] = useState<Sante | null>(null);
  const [projets, setProjets] = useState<Projet[]>([]);
  const [composants, setComposants] = useState<Composant[]>([]);
  const [nbClients, setNbClients] = useState(0);
  const [erreur, setErreur] = useState<unknown>(null);

  const charger = async () => {
    setErreur(null);
    try {
      const s = await api.sante();
      setSante(s);
      if (s.baseDeDonnees) {
        const [p, c, cl] = await Promise.all([api.projets(), api.composants(), api.clients()]);
        setProjets(p); setComposants(c); setNbClients(cl.length);
      }
    } catch (e) {
      setSante(null);
      setErreur(e);
    }
  };
  useEffect(() => { charger(); }, []);

  const stockBas = composants.filter((c) => c.stockBas);
  const chiffre = projets.filter((p) => p.statut === "ACCEPTE" || p.statut === "INSTALLE")
    .reduce((s, p) => s + (p.montantTtc ?? 0), 0);
  const kwc = projets.reduce((s, p) => s + (p.puissanceKwc ?? 0), 0);

  return (
    <div className="page">
      <div className="hero">
        <div>
          <h1>Green Power Company</h1>
          <p>Installateur photovoltaïque à Sfax. Cette application relie un service <b>REST</b> (clients, stock, projets
            dans MySQL) et un service <b>SOAP</b> (dimensionnement et devis à partir du catalogue XML).</p>
        </div>
        <button className="btn" onClick={charger}>↻ Actualiser</button>
      </div>

      <BlocErreur erreur={erreur} />

      <h3 className="sous-titre">Architecture en marche</h3>
      <div className="etat-services">
        <CarteService nom="Interface web" detail="React, ce navigateur" ok={true} />
        <span className="fleche">JSON →</span>
        <CarteService nom="Service REST" detail="Jersey sur Tomcat 10 · /gpc-rest/api" ok={!!sante?.rest} />
        <span className="fleche">JPA →</span>
        <CarteService nom="Base MySQL" detail="gpc_solar · Hibernate" ok={!!sante?.baseDeDonnees} />
        <span className="fleche">REST → SOAP</span>
        <CarteService nom="Service SOAP" detail={sante?.soapUrl ?? "DevisService"} ok={!!sante?.soap} />
      </div>
      {sante && !sante.soap && (
        <div className="alerte avertissement">Le service SOAP est arrêté : les devis afficheront une erreur 503.
          Lancez <code>mvn -pl gpc-soap exec:java</code>.</div>
      )}

      <div className="tuiles">
        <Tuile titre="Projets" valeur={String(projets.length)} note={projets.filter((p) => p.statut === "DEMANDE").length + " en attente de devis"} onClick={() => aller("projets")} />
        <Tuile titre="Clients" valeur={String(nbClients)} note="particuliers et entreprises" onClick={() => aller("clients")} />
        <Tuile titre="Puissance chiffrée" valeur={kwc.toLocaleString("fr-FR", { maximumFractionDigits: 1 }) + " kWc"} note="somme des devis" onClick={() => aller("projets")} />
        <Tuile titre="Chiffre d'affaires signé" valeur={tnd(chiffre, 0)} note="projets acceptés ou installés" onClick={() => aller("projets")} />
      </div>

      <h3 className="sous-titre">Alerte stock ({stockBas.length})</h3>
      {stockBas.length === 0 ? <p className="muet">Aucun composant sous son seuil minimum.</p> : (
        <div className="liste-alerte">
          {stockBas.map((c) => (
            <div key={c.id} className="ligne-alerte" onClick={() => aller("composants")}>
              <img src={`./parts/${c.sku}.webp`} alt="" onError={(e) => (e.currentTarget.style.visibility = "hidden")} />
              <span><b>{c.sku}</b> {c.designation}</span>
              <span className="statut s-annule">{c.stock} / min {c.stockMinimum}</span>
            </div>
          ))}
        </div>
      )}
    </div>
  );
}

function CarteService({ nom, detail, ok }: { nom: string; detail: string; ok: boolean }) {
  return (
    <div className={"carte-service " + (ok ? "ok" : "ko")}>
      <span className="pastille" />
      <div><b>{nom}</b><small>{detail}</small></div>
      <span className="etat">{ok ? "OK" : "Arrêté"}</span>
    </div>
  );
}

function Tuile({ titre, valeur, note, onClick }: { titre: string; valeur: string; note: string; onClick: () => void }) {
  return (
    <button className="tuile" onClick={onClick}>
      <span>{titre}</span>
      <strong>{valeur}</strong>
      <small>{note}</small>
    </button>
  );
}
