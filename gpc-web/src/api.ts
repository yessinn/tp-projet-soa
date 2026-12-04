// Client HTTP de l'API REST (fetch + JSON). Toutes les erreurs deviennent une ErreurApi lisible.

export const API = import.meta.env.DEV ? "http://localhost:8080/gpc-rest/api" : "./api";

export type Client = {
  id?: number; prenom: string; nom: string; email: string; telephone: string; ville: string; dateCreation?: string;
};

export type Composant = {
  id?: number; sku: string; designation: string; marque: string; categorie: string; entrepot: string;
  prixUnitaire: number; stock: number; stockMinimum: number; stockBas?: boolean;
};

export type Statut = "DEMANDE" | "DEVIS" | "ACCEPTE" | "INSTALLE" | "ANNULE";

export type Projet = {
  id?: number; reference?: string; clientId: number; clientNom?: string; adresse: string;
  consommationKwh: number; surfaceToitM2: number; phase: "MONO" | "TRI"; financement: "COMPTANT" | "CREDIT" | "PROSOL";
  statut?: Statut; puissanceKwc?: number | null; montantTtc?: number | null; netAPayer?: number | null;
  retourAns?: number | null; dateCreation?: string; dateDevis?: string | null;
};

export type LigneDevis = { sku: string; designation: string; quantite: number; prixUnitaire: number; total: number };

export type Devis = {
  reference: string; referenceProjet: string; dateEmission: string; validiteJours: number; phase: string; financement: string;
  besoinAnnuelKwh: number; puissanceKwc: number; nombrePanneaux: number; productionAnnuelleKwh: number; tauxCouverturePct: number;
  lignes: LigneDevis[]; totalMateriel: number; mainOeuvre: number; fraisAdministratifs: number; totalHT: number;
  tauxTvaPct: number; montantTva: number; totalTTC: number; subventionProsol: number; netAPayer: number;
  acomptePct: number; acompte: number; economieAnnuelle: number; retourInvestissementAns: number; explications: string[];
};

export type Sante = { rest: boolean; baseDeDonnees: boolean; soap: boolean; soapUrl: string };

export class ErreurApi extends Error {
  constructor(public statut: number, public code: string, message: string, public details: string[] = []) {
    super(message);
  }
}

async function appel<T>(methode: string, chemin: string, corps?: unknown): Promise<T> {
  let rep: Response;
  try {
    rep = await fetch(API + chemin, {
      method: methode,
      headers: corps === undefined ? { Accept: "application/json" } : { "Content-Type": "application/json", Accept: "application/json" },
      body: corps === undefined ? undefined : JSON.stringify(corps),
    });
  } catch {
    throw new ErreurApi(0, "RESEAU", "L'API REST ne répond pas. Tomcat est-il démarré sur le port 8080 ?");
  }
  if (rep.status === 204) return undefined as T;
  const texte = await rep.text();
  const json = texte ? safeJson(texte) : null;
  if (!rep.ok) {
    throw new ErreurApi(rep.status, json?.erreur ?? "HTTP_" + rep.status, json?.message ?? (texte || rep.statusText), json?.details ?? []);
  }
  return json as T;
}

function safeJson(t: string) {
  try { return JSON.parse(t); } catch { return null; }
}

export const api = {
  sante: () => appel<Sante>("GET", "/sante"),

  clients: (q = "") => appel<Client[]>("GET", "/clients" + (q ? "?q=" + encodeURIComponent(q) : "")),
  creerClient: (c: Client) => appel<Client>("POST", "/clients", c),
  modifierClient: (id: number, c: Client) => appel<Client>("PUT", "/clients/" + id, c),
  supprimerClient: (id: number) => appel<void>("DELETE", "/clients/" + id),

  composants: (categorie = "", entrepot = "", stockBas = false) => {
    const p = new URLSearchParams();
    if (categorie) p.set("categorie", categorie);
    if (entrepot) p.set("entrepot", entrepot);
    if (stockBas) p.set("stockBas", "true");
    const s = p.toString();
    return appel<Composant[]>("GET", "/composants" + (s ? "?" + s : ""));
  },
  creerComposant: (c: Composant) => appel<Composant>("POST", "/composants", c),
  modifierComposant: (id: number, c: Composant) => appel<Composant>("PUT", "/composants/" + id, c),
  supprimerComposant: (id: number) => appel<void>("DELETE", "/composants/" + id),

  projets: (statut = "") => appel<Projet[]>("GET", "/projets" + (statut ? "?statut=" + statut : "")),
  creerProjet: (p: Projet) => appel<Projet>("POST", "/projets", p),
  modifierProjet: (id: number, p: Projet) => appel<Projet>("PUT", "/projets/" + id, p),
  supprimerProjet: (id: number) => appel<void>("DELETE", "/projets/" + id),
  calculerDevis: (id: number) => appel<Devis>("POST", "/projets/" + id + "/devis"),
};

export const tnd = (v: number | null | undefined, dec = 3) =>
  v == null ? "—" : v.toLocaleString("fr-FR", { minimumFractionDigits: dec, maximumFractionDigits: dec }) + " TND";

export const nb = (v: number | null | undefined, dec = 0) =>
  v == null ? "—" : v.toLocaleString("fr-FR", { minimumFractionDigits: dec, maximumFractionDigits: dec });
