import { FormEvent, useEffect, useState } from "react";
import { api, Client } from "../api";
import { BlocErreur, Champ, Modale } from "../ui";

const VIDE: Client = { prenom: "", nom: "", email: "", telephone: "", ville: "Sfax" };

/** CRUD des clients (ressource REST /api/clients). */
export function Clients({ notifier }: { notifier: (t: string) => void }) {
  const [liste, setListe] = useState<Client[]>([]);
  const [q, setQ] = useState("");
  const [edition, setEdition] = useState<Client | null>(null);
  const [aSupprimer, setASupprimer] = useState<Client | null>(null);
  const [erreur, setErreur] = useState<unknown>(null);

  const charger = async () => {
    try { setListe(await api.clients(q)); setErreur(null); }
    catch (e) { setErreur(e); }
  };
  useEffect(() => { const t = setTimeout(charger, 250); return () => clearTimeout(t); }, [q]);

  const supprimer = async () => {
    if (!aSupprimer?.id) return;
    try {
      await api.supprimerClient(aSupprimer.id);
      notifier(`Client ${aSupprimer.prenom} ${aSupprimer.nom} supprimé (DELETE → 204)`);
      charger();
    } catch (e) { setErreur(e); }
    setASupprimer(null);
  };

  return (
    <div className="page">
      <div className="entete-page">
        <div>
          <h1>Clients</h1>
          <p className="muet">GET /api/clients{q ? "?q=" + q : ""} · {liste.length} client(s)</p>
        </div>
        <button className="btn primaire" onClick={() => setEdition({ ...VIDE })}>+ Nouveau client</button>
      </div>
      <div className="filtres">
        <input className="recherche" placeholder="Rechercher un nom, une ville, un email…" value={q} onChange={(e) => setQ(e.target.value)} />
      </div>
      <BlocErreur erreur={erreur} />
      <table className="tableau">
        <thead><tr><th>Nom</th><th>Email</th><th>Téléphone</th><th>Ville</th><th>Client depuis</th><th></th></tr></thead>
        <tbody>
          {liste.map((c) => (
            <tr key={c.id}>
              <td><b>{c.prenom} {c.nom}</b></td>
              <td>{c.email}</td>
              <td>{c.telephone}</td>
              <td>{c.ville}</td>
              <td className="muet">{c.dateCreation ? new Date(c.dateCreation).toLocaleDateString("fr-FR") : ""}</td>
              <td className="actions-ligne">
                <button className="btn petit" onClick={() => setEdition({ ...c })}>Modifier</button>
                <button className="btn petit danger" onClick={() => setASupprimer(c)}>Supprimer</button>
              </td>
            </tr>
          ))}
          {liste.length === 0 && <tr><td colSpan={6} className="muet">Aucun client.</td></tr>}
        </tbody>
      </table>

      {edition && <FormClient initial={edition} onFermer={() => setEdition(null)}
        onEnregistre={(c, cree) => { setEdition(null); notifier(`${c.prenom} ${c.nom} ${cree ? "créé (POST → 201)" : "modifié (PUT → 200)"}`); charger(); }} />}
      {aSupprimer && (
        <Modale titre="Supprimer le client" onFermer={() => setASupprimer(null)}>
          <p>Supprimer <b>{aSupprimer.prenom} {aSupprimer.nom}</b> ? Un client qui a des projets ne peut pas être supprimé (erreur 409).</p>
          <div className="pied-modale">
            <button className="btn" onClick={() => setASupprimer(null)}>Annuler</button>
            <button className="btn danger plein" onClick={supprimer}>Supprimer</button>
          </div>
        </Modale>
      )}
    </div>
  );
}

function FormClient({ initial, onFermer, onEnregistre }: { initial: Client; onFermer: () => void; onEnregistre: (c: Client, cree: boolean) => void }) {
  const [c, setC] = useState(initial);
  const [erreur, setErreur] = useState<unknown>(null);
  const maj = (k: keyof Client, v: string) => setC({ ...c, [k]: v });

  const envoyer = async (e: FormEvent) => {
    e.preventDefault();
    try {
      const res = c.id ? await api.modifierClient(c.id, c) : await api.creerClient(c);
      onEnregistre(res, !c.id);
    } catch (err) { setErreur(err); }
  };

  return (
    <Modale titre={c.id ? "Modifier le client" : "Nouveau client"} onFermer={onFermer}>
      <form onSubmit={envoyer} className="formulaire">
        <div className="deux">
          <Champ label="Prénom"><input value={c.prenom} onChange={(e) => maj("prenom", e.target.value)} /></Champ>
          <Champ label="Nom"><input value={c.nom} onChange={(e) => maj("nom", e.target.value)} /></Champ>
        </div>
        <Champ label="Email" aide="unique : un doublon renvoie 409"><input value={c.email} onChange={(e) => maj("email", e.target.value)} /></Champ>
        <div className="deux">
          <Champ label="Téléphone"><input value={c.telephone} onChange={(e) => maj("telephone", e.target.value)} /></Champ>
          <Champ label="Ville"><input value={c.ville} onChange={(e) => maj("ville", e.target.value)} /></Champ>
        </div>
        <BlocErreur erreur={erreur} />
        <div className="pied-modale">
          <button type="button" className="btn" onClick={onFermer}>Annuler</button>
          <button type="submit" className="btn primaire">{c.id ? "Enregistrer (PUT)" : "Créer (POST)"}</button>
        </div>
      </form>
    </Modale>
  );
}
