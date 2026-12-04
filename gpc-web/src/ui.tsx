// Petits composants d'interface partagés : fenêtre modale, message d'erreur, champ de formulaire, badges.
import { ReactNode, useEffect, useRef } from "react";
import { ErreurApi } from "./api";

export function Modale({ titre, onFermer, children, large }: { titre: string; onFermer: () => void; children: ReactNode; large?: boolean }) {
  useEffect(() => {
    const k = (e: KeyboardEvent) => e.key === "Escape" && onFermer();
    window.addEventListener("keydown", k);
    return () => window.removeEventListener("keydown", k);
  }, [onFermer]);
  return (
    <div className="voile" onMouseDown={onFermer}>
      <div className={"modale" + (large ? " large" : "")} onMouseDown={(e) => e.stopPropagation()} role="dialog" aria-label={titre}>
        <div className="modale-tete">
          <h2>{titre}</h2>
          <button className="btn-icone" onClick={onFermer} aria-label="Fermer">✕</button>
        </div>
        {children}
      </div>
    </div>
  );
}

/** Affiche une erreur de l'API : code HTTP, code d'erreur, message et détails. */
export function BlocErreur({ erreur }: { erreur: unknown }) {
  const ref = useRef<HTMLDivElement>(null);
  useEffect(() => { if (erreur) ref.current?.scrollIntoView({ behavior: "smooth", block: "center" }); }, [erreur]);
  if (!erreur) return null;
  const e = erreur instanceof ErreurApi ? erreur : new ErreurApi(0, "ERREUR", String(erreur));
  return (
    <div className="alerte erreur" role="alert" ref={ref}>
      <div className="alerte-tete">
        {e.statut > 0 && <span className="code-http">HTTP {e.statut}</span>}
        <strong>{e.code}</strong>
      </div>
      <div>{e.message}</div>
      {e.details.length > 0 && (
        <ul>{e.details.map((d, i) => <li key={i}>{d}</li>)}</ul>
      )}
    </div>
  );
}

export function Champ({ label, children, aide }: { label: string; children: ReactNode; aide?: string }) {
  return (
    <label className="champ">
      <span>{label}</span>
      {children}
      {aide && <small>{aide}</small>}
    </label>
  );
}

export function Entrepot({ code }: { code: string }) {
  return <span className={"chip " + (code === "W1" ? "w1" : "w2")}>{code}</span>;
}

const LIBELLES: Record<string, string> = {
  DEMANDE: "Demande", DEVIS: "Devis envoyé", ACCEPTE: "Accepté", INSTALLE: "Installé", ANNULE: "Annulé",
};

export function BadgeStatut({ statut }: { statut?: string }) {
  if (!statut) return null;
  return <span className={"statut s-" + statut.toLowerCase()}>{LIBELLES[statut] ?? statut}</span>;
}

export function Notification({ texte, onFin }: { texte: string; onFin: () => void }) {
  useEffect(() => {
    const t = setTimeout(onFin, 3500);
    return () => clearTimeout(t);
  }, [texte, onFin]);
  return <div className="toast" role="status">✔ {texte}</div>;
}

/** Valeur d'un champ numérique : vide pendant la saisie, nombre sinon (évite le « 0 » collé devant). */
export function nombre(v: string): number {
  return (v === "" ? "" : Number(v)) as number;
}
