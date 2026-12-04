import { FormEvent, useEffect, useState } from "react";
import { api, Client, Devis, nb, Projet, Statut, tnd } from "../api";
import { BadgeStatut, BlocErreur, Champ, Modale, nombre } from "../ui";

const STATUTS: Statut[] = ["DEMANDE", "DEVIS", "ACCEPTE", "INSTALLE", "ANNULE"];

/** CRUD des projets + calcul du devis (REST → SOAP). */
export function Projets({ notifier }: { notifier: (t: string) => void }) {
  const [liste, setListe] = useState<Projet[]>([]);
  const [clients, setClients] = useState<Client[]>([]);
  const [statut, setStatut] = useState("");
  const [edition, setEdition] = useState<Projet | null>(null);
  const [aSupprimer, setASupprimer] = useState<Projet | null>(null);
  const [devis, setDevis] = useState<Devis | null>(null);
  const [enCalcul, setEnCalcul] = useState<number | null>(null);
  const [erreur, setErreur] = useState<unknown>(null);

  const charger = async () => {
    try {
      const [p, c] = await Promise.all([api.projets(statut), api.clients()]);
      setListe(p); setClients(c); setErreur(null);
    } catch (e) { setErreur(e); }
  };
  useEffect(() => { charger(); }, [statut]);

  const calculer = async (p: Projet) => {
    setEnCalcul(p.id!); setErreur(null);
    try {
      const d = await api.calculerDevis(p.id!);
      setDevis(d);
      notifier(`Devis ${d.reference} calculé par le service SOAP`);
      charger();
    } catch (e) { setErreur(e); }
    finally { setEnCalcul(null); }
  };

  const changerStatut = async (p: Projet, s: Statut) => {
    try {
      await api.modifierProjet(p.id!, { ...p, statut: s });
      notifier(`${p.reference} → ${s} (PUT → 200)`);
      charger();
    } catch (e) { setErreur(e); }
  };

  const supprimer = async () => {
    if (!aSupprimer?.id) return;
    try {
      await api.supprimerProjet(aSupprimer.id);
      notifier(`Projet ${aSupprimer.reference} supprimé (DELETE → 204)`);
      charger();
    } catch (e) { setErreur(e); }
    setASupprimer(null);
  };

  const nouveau = (): Projet => ({
    clientId: clients[0]?.id ?? 0, adresse: "", consommationKwh: 4800, surfaceToitM2: 60, phase: "MONO", financement: "PROSOL",
  });

  return (
    <div className="page">
      <div className="entete-page">
        <div>
          <h1>Projets d'installation</h1>
          <p className="muet">GET /api/projets{statut ? "?statut=" + statut : ""} · {liste.length} projet(s)</p>
        </div>
        <button className="btn primaire" onClick={() => setEdition(nouveau())} disabled={clients.length === 0}>+ Nouveau projet</button>
      </div>
      <div className="filtres">
        <div className="onglets">
          <button className={statut === "" ? "actif" : ""} onClick={() => setStatut("")}>Tous</button>
          {STATUTS.map((s) => <button key={s} className={statut === s ? "actif" : ""} onClick={() => setStatut(s)}>{s.charAt(0) + s.slice(1).toLowerCase()}</button>)}
        </div>
      </div>
      <BlocErreur erreur={erreur} />

      <div className="liste-projets">
        {liste.map((p) => (
          <div key={p.id} className="carte-projet">
            <div className="cp-tete">
              <div>
                <code>{p.reference}</code> <BadgeStatut statut={p.statut} />
                <h3>{p.clientNom}</h3>
                <small className="muet">{p.adresse}</small>
              </div>
              <div className="cp-chiffres">
                <div><span>Consommation</span><b>{nb(p.consommationKwh)} kWh/an</b></div>
                <div><span>Toit</span><b>{nb(p.surfaceToitM2)} m²</b></div>
                <div><span>Raccordement</span><b>{p.phase === "MONO" ? "Monophasé" : "Triphasé"}</b></div>
                <div><span>Financement</span><b>{p.financement}</b></div>
              </div>
            </div>
            <div className="cp-devis">
              {p.montantTtc != null ? (
                <>
                  <div><span>Puissance</span><b>{nb(p.puissanceKwc, 2)} kWc</b></div>
                  <div><span>Total TTC</span><b>{tnd(p.montantTtc)}</b></div>
                  <div><span>Net à payer</span><b>{tnd(p.netAPayer)}</b></div>
                  <div><span>Retour</span><b>{nb(p.retourAns, 1)} ans</b></div>
                </>
              ) : <span className="muet">Pas encore de devis.</span>}
            </div>
            <div className="cp-actions">
              <button className="btn soleil" onClick={() => calculer(p)} disabled={enCalcul === p.id || p.statut === "INSTALLE" || p.statut === "ANNULE"}>
                {enCalcul === p.id ? "Appel SOAP…" : p.montantTtc != null ? "↻ Recalculer le devis" : "☀ Calculer le devis"}
              </button>
              {p.statut === "DEVIS" && <button className="btn succes" onClick={() => changerStatut(p, "ACCEPTE")}>✔ Accepté</button>}
              {p.statut === "ACCEPTE" && <button className="btn succes" onClick={() => changerStatut(p, "INSTALLE")}>✔ Installé</button>}
              <button className="btn petit" onClick={() => setEdition({ ...p })}>Modifier</button>
              <button className="btn petit danger" onClick={() => setASupprimer(p)}>Supprimer</button>
            </div>
          </div>
        ))}
        {liste.length === 0 && <p className="muet">Aucun projet.</p>}
      </div>

      {edition && <FormProjet initial={edition} clients={clients} onFermer={() => setEdition(null)}
        onEnregistre={(p, cree) => { setEdition(null); notifier(`${p.reference} ${cree ? "créé (POST → 201)" : "modifié (PUT → 200)"}`); charger(); }} />}
      {devis && <VueDevis devis={devis} onFermer={() => setDevis(null)} />}
      {aSupprimer && (
        <Modale titre="Supprimer le projet" onFermer={() => setASupprimer(null)}>
          <p>Supprimer le projet <b>{aSupprimer.reference}</b> de {aSupprimer.clientNom} ?</p>
          <div className="pied-modale">
            <button className="btn" onClick={() => setASupprimer(null)}>Annuler</button>
            <button className="btn danger plein" onClick={supprimer}>Supprimer</button>
          </div>
        </Modale>
      )}
    </div>
  );
}

function FormProjet({ initial, clients, onFermer, onEnregistre }:
  { initial: Projet; clients: Client[]; onFermer: () => void; onEnregistre: (p: Projet, cree: boolean) => void }) {
  const [p, setP] = useState(initial);
  const [erreur, setErreur] = useState<unknown>(null);
  const maj = (k: keyof Projet, v: unknown) => setP({ ...p, [k]: v });

  const envoyer = async (e: FormEvent) => {
    e.preventDefault();
    try {
      const res = p.id ? await api.modifierProjet(p.id, p) : await api.creerProjet(p);
      onEnregistre(res, !p.id);
    } catch (err) { setErreur(err); }
  };

  return (
    <Modale titre={p.id ? `Modifier ${initial.reference}` : "Nouveau projet"} onFermer={onFermer}>
      <form onSubmit={envoyer} className="formulaire">
        <Champ label="Client">
          <select value={p.clientId} onChange={(e) => maj("clientId", nombre(e.target.value))}>
            {clients.map((c) => <option key={c.id} value={c.id}>{c.prenom} {c.nom} – {c.ville}</option>)}
          </select>
        </Champ>
        <Champ label="Adresse du site"><input value={p.adresse} onChange={(e) => maj("adresse", e.target.value)} /></Champ>
        <div className="deux">
          <Champ label="Consommation annuelle (kWh)" aide="somme des 12 dernières factures STEG">
            <input type="number" value={p.consommationKwh} onChange={(e) => maj("consommationKwh", nombre(e.target.value))} />
          </Champ>
          <Champ label="Surface du toit (m²)" aide="60 % est utilisable pour les panneaux">
            <input type="number" value={p.surfaceToitM2} onChange={(e) => maj("surfaceToitM2", nombre(e.target.value))} />
          </Champ>
        </div>
        <div className="deux">
          <Champ label="Raccordement">
            <select value={p.phase} onChange={(e) => maj("phase", e.target.value)}>
              <option value="MONO">Monophasé (230 V)</option>
              <option value="TRI">Triphasé (400 V)</option>
            </select>
          </Champ>
          <Champ label="Financement">
            <select value={p.financement} onChange={(e) => maj("financement", e.target.value)}>
              <option value="COMPTANT">Comptant (acompte 50 %)</option>
              <option value="CREDIT">Crédit bancaire</option>
              <option value="PROSOL">PROSOL Elec (subvention ANME)</option>
            </select>
          </Champ>
        </div>
        {p.id && (
          <Champ label="Statut" aide="Accepté et Installé exigent un devis (sinon 409)">
            <select value={p.statut} onChange={(e) => maj("statut", e.target.value)}>
              {STATUTS.map((s) => <option key={s}>{s}</option>)}
            </select>
          </Champ>
        )}
        <BlocErreur erreur={erreur} />
        <div className="pied-modale">
          <button type="button" className="btn" onClick={onFermer}>Annuler</button>
          <button type="submit" className="btn primaire">{p.id ? "Enregistrer (PUT)" : "Créer (POST)"}</button>
        </div>
      </form>
    </Modale>
  );
}

/** Affichage du devis renvoyé par le service SOAP (converti en JSON par le service REST). */
function VueDevis({ devis: d, onFermer }: { devis: Devis; onFermer: () => void }) {
  return (
    <Modale titre={`Devis ${d.reference}`} onFermer={onFermer} large>
      <div className="devis">
        <div className="devis-tete">
          <img src="./gpc-logo.png" alt="Green Power Company" />
          <div>
            <div>Projet <b>{d.referenceProjet}</b></div>
            <div className="muet">Émis le {new Date(d.dateEmission).toLocaleDateString("fr-FR")} · valable {d.validiteJours} jours</div>
            <div className="muet">{d.phase === "MONO" ? "Monophasé" : "Triphasé"} · {d.financement}</div>
          </div>
        </div>

        <div className="devis-kpi">
          <div><span>Puissance</span><b>{nb(d.puissanceKwc, 2)} kWc</b><small>{d.nombrePanneaux} panneaux</small></div>
          <div><span>Production</span><b>{nb(d.productionAnnuelleKwh)} kWh/an</b><small>{nb(d.tauxCouverturePct)} % du besoin</small></div>
          <div><span>Économie</span><b>{tnd(d.economieAnnuelle, 0)}/an</b><small>facture STEG en moins</small></div>
          <div className="fort"><span>Retour sur investissement</span><b>{nb(d.retourInvestissementAns, 1)} ans</b><small>panneaux garantis 25 ans</small></div>
        </div>

        <table className="tableau compact">
          <thead><tr><th></th><th>Article</th><th>Désignation</th><th className="num">Qté</th><th className="num">P.U. HT</th><th className="num">Total HT</th></tr></thead>
          <tbody>
            {d.lignes.map((l) => (
              <tr key={l.sku}>
                <td><img className="mini" src={`./parts/${l.sku}.webp`} alt="" onError={(e) => (e.currentTarget.style.visibility = "hidden")} /></td>
                <td><code>{l.sku}</code></td><td>{l.designation}</td>
                <td className="num">{l.quantite}</td><td className="num">{nb(l.prixUnitaire, 3)}</td><td className="num">{nb(l.total, 3)}</td>
              </tr>
            ))}
          </tbody>
        </table>

        <div className="devis-totaux">
          <div><span>Matériel</span><b>{tnd(d.totalMateriel)}</b></div>
          <div><span>Main-d'œuvre</span><b>{tnd(d.mainOeuvre)}</b></div>
          <div><span>Dossier STEG</span><b>{tnd(d.fraisAdministratifs)}</b></div>
          <div className="trait"><span>Total HT</span><b>{tnd(d.totalHT)}</b></div>
          <div><span>TVA {nb(d.tauxTvaPct)} %</span><b>{tnd(d.montantTva)}</b></div>
          <div className="trait"><span>Total TTC</span><b>{tnd(d.totalTTC)}</b></div>
          {d.subventionProsol > 0 && <div><span>Subvention PROSOL</span><b>− {tnd(d.subventionProsol)}</b></div>}
          <div className="net"><span>Net à payer</span><b>{tnd(d.netAPayer)}</b></div>
          <div><span>Acompte à la signature ({nb(d.acomptePct)} %)</span><b>{tnd(d.acompte)}</b></div>
        </div>

        <ul className="explications">{d.explications.map((e, i) => <li key={i}>{e}</li>)}</ul>
        <p className="muet petit-texte">Calculé par l'opération SOAP <code>calculerDevis</code> (DevisService), à partir du catalogue XML. Prix et stocks d'exemple.</p>
      </div>
      <div className="pied-modale">
        <button className="btn" onClick={() => window.print()}>Imprimer</button>
        <button className="btn primaire" onClick={onFermer}>Fermer</button>
      </div>
    </Modale>
  );
}
