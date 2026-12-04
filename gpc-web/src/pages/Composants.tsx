import { FormEvent, useEffect, useState } from "react";
import { api, Composant, tnd } from "../api";
import { BlocErreur, Champ, Entrepot, Modale, nombre } from "../ui";

const CATEGORIES = ["panneau", "onduleur", "structure", "disjoncteur", "coffret", "cable", "accessoire"];
const VIDE: Composant = { sku: "", designation: "", marque: "", categorie: "panneau", entrepot: "W1", prixUnitaire: 0, stock: 0, stockMinimum: 0 };

/** CRUD des composants en stock (ressource REST /api/composants). */
export function Composants({ notifier }: { notifier: (t: string) => void }) {
  const [liste, setListe] = useState<Composant[]>([]);
  const [categorie, setCategorie] = useState("");
  const [entrepot, setEntrepot] = useState("");
  const [stockBas, setStockBas] = useState(false);
  const [edition, setEdition] = useState<Composant | null>(null);
  const [aSupprimer, setASupprimer] = useState<Composant | null>(null);
  const [erreur, setErreur] = useState<unknown>(null);
  const [charge, setCharge] = useState(true);

  const charger = async () => {
    setCharge(true);
    try { setListe(await api.composants(categorie, entrepot, stockBas)); setErreur(null); }
    catch (e) { setErreur(e); }
    finally { setCharge(false); }
  };
  useEffect(() => { charger(); }, [categorie, entrepot, stockBas]);

  const supprimer = async () => {
    if (!aSupprimer?.id) return;
    try {
      await api.supprimerComposant(aSupprimer.id);
      notifier(`Composant ${aSupprimer.sku} supprimé (DELETE → 204)`);
      setASupprimer(null);
      charger();
    } catch (e) { setErreur(e); setASupprimer(null); }
  };

  return (
    <div className="page">
      <div className="entete-page">
        <div>
          <h1>Catalogue et stock</h1>
          <p className="muet">GET /api/composants · {liste.length} composant(s)</p>
        </div>
        <button className="btn primaire" onClick={() => setEdition({ ...VIDE })}>+ Nouveau composant</button>
      </div>

      <div className="filtres">
        <select value={categorie} onChange={(e) => setCategorie(e.target.value)} aria-label="Catégorie">
          <option value="">Toutes les catégories</option>
          {CATEGORIES.map((c) => <option key={c} value={c}>{c}</option>)}
        </select>
        <select value={entrepot} onChange={(e) => setEntrepot(e.target.value)} aria-label="Entrepôt">
          <option value="">W1 et W2</option>
          <option value="W1">W1 - matériel lourd</option>
          <option value="W2">W2 - petit matériel</option>
        </select>
        <label className="case"><input type="checkbox" checked={stockBas} onChange={(e) => setStockBas(e.target.checked)} /> Stock bas seulement</label>
      </div>

      <BlocErreur erreur={erreur} />

      {charge ? <p className="muet">Chargement…</p> : (
        <div className="grille-composants">
          {liste.map((c) => (
            <div key={c.id} className="carte-composant">
              <div className="photo">
                <img src={`./parts/${c.sku}.webp`} alt={c.designation} onError={(e) => (e.currentTarget.style.visibility = "hidden")} />
              </div>
              <div className="corps">
                <div className="ligne-haut"><code>{c.sku}</code><Entrepot code={c.entrepot} /></div>
                <b>{c.designation}</b>
                <small className="muet">{c.marque} · {c.categorie}</small>
                <div className="ligne-bas">
                  <span className="prix">{tnd(c.prixUnitaire)}</span>
                  <span className={"stock" + (c.stockBas ? " bas" : "")}>{c.stock} en stock{c.stockBas ? " ⚠" : ""}</span>
                </div>
              </div>
              <div className="actions">
                <button className="btn petit" onClick={() => setEdition({ ...c })}>Modifier</button>
                <button className="btn petit danger" onClick={() => setASupprimer(c)}>Supprimer</button>
              </div>
            </div>
          ))}
          {liste.length === 0 && <p className="muet">Aucun composant pour ces filtres.</p>}
        </div>
      )}

      {edition && (
        <FormComposant initial={edition} onFermer={() => setEdition(null)}
          onEnregistre={(c, cree) => { setEdition(null); notifier(`${c.sku} ${cree ? "créé (POST → 201)" : "modifié (PUT → 200)"}`); charger(); }} />
      )}
      {aSupprimer && (
        <Modale titre="Supprimer le composant" onFermer={() => setASupprimer(null)}>
          <p>Supprimer <b>{aSupprimer.sku}</b> – {aSupprimer.designation} ? Cette action est définitive.</p>
          <div className="pied-modale">
            <button className="btn" onClick={() => setASupprimer(null)}>Annuler</button>
            <button className="btn danger plein" onClick={supprimer}>Supprimer</button>
          </div>
        </Modale>
      )}
    </div>
  );
}

function FormComposant({ initial, onFermer, onEnregistre }:
  { initial: Composant; onFermer: () => void; onEnregistre: (c: Composant, cree: boolean) => void }) {
  const [c, setC] = useState<Composant>(initial);
  const [erreur, setErreur] = useState<unknown>(null);
  const [envoi, setEnvoi] = useState(false);
  const maj = (k: keyof Composant, v: string | number) => setC({ ...c, [k]: v });

  const envoyer = async (e: FormEvent) => {
    e.preventDefault();
    setEnvoi(true);
    try {
      const res = c.id ? await api.modifierComposant(c.id, c) : await api.creerComposant(c);
      onEnregistre(res, !c.id);
    } catch (err) { setErreur(err); }
    finally { setEnvoi(false); }
  };

  return (
    <Modale titre={c.id ? `Modifier ${initial.sku}` : "Nouveau composant"} onFermer={onFermer}>
      <form onSubmit={envoyer} className="formulaire">
        <div className="deux">
          <Champ label="SKU" aide="ex. PV-450, INV-3.6"><input value={c.sku} onChange={(e) => maj("sku", e.target.value.toUpperCase())} /></Champ>
          <Champ label="Marque"><input value={c.marque} onChange={(e) => maj("marque", e.target.value)} /></Champ>
        </div>
        <Champ label="Désignation"><input value={c.designation} onChange={(e) => maj("designation", e.target.value)} /></Champ>
        <div className="deux">
          <Champ label="Catégorie">
            <select value={c.categorie} onChange={(e) => maj("categorie", e.target.value)}>
              {CATEGORIES.map((x) => <option key={x}>{x}</option>)}
            </select>
          </Champ>
          <Champ label="Entrepôt">
            <select value={c.entrepot} onChange={(e) => maj("entrepot", e.target.value)}>
              <option value="W1">W1 - matériel lourd</option>
              <option value="W2">W2 - petit matériel</option>
            </select>
          </Champ>
        </div>
        <div className="trois">
          <Champ label="Prix unitaire (TND)"><input type="number" step="0.001" value={c.prixUnitaire} onChange={(e) => maj("prixUnitaire", nombre(e.target.value))} /></Champ>
          <Champ label="Stock"><input type="number" value={c.stock} onChange={(e) => maj("stock", nombre(e.target.value))} /></Champ>
          <Champ label="Stock minimum"><input type="number" value={c.stockMinimum} onChange={(e) => maj("stockMinimum", nombre(e.target.value))} /></Champ>
        </div>
        <BlocErreur erreur={erreur} />
        <div className="pied-modale">
          <button type="button" className="btn" onClick={onFermer}>Annuler</button>
          <button type="submit" className="btn primaire" disabled={envoi}>{envoi ? "Envoi…" : c.id ? "Enregistrer (PUT)" : "Créer (POST)"}</button>
        </div>
      </form>
    </Modale>
  );
}
