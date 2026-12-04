import { StrictMode, useCallback, useEffect, useState } from "react";
import { createRoot } from "react-dom/client";
import "./tokens.css";
import "./styles.css";
import { Accueil } from "./pages/Accueil";
import { Clients } from "./pages/Clients";
import { Composants } from "./pages/Composants";
import { Projets } from "./pages/Projets";
import { Notification } from "./ui";

const PAGES = [
  { id: "accueil", libelle: "Tableau de bord", icone: "◧" },
  { id: "projets", libelle: "Projets", icone: "☀" },
  { id: "clients", libelle: "Clients", icone: "☺" },
  { id: "composants", libelle: "Catalogue", icone: "▦" },
];

function App() {
  const lire = () => (location.hash.replace("#/", "") || "accueil");
  const [page, setPage] = useState(lire());
  const [toast, setToast] = useState<string | null>(null);

  useEffect(() => {
    const f = () => { setPage(lire()); window.scrollTo(0, 0); };
    window.addEventListener("hashchange", f);
    return () => window.removeEventListener("hashchange", f);
  }, []);

  const aller = (p: string) => { location.hash = "#/" + p; };
  const notifier = useCallback((t: string) => setToast(t), []);
  const finToast = useCallback(() => setToast(null), []);

  return (
    <div className="app">
      <aside className="menu">
        <div className="marque">
          <img src="./gpc-logo.png" alt="Green Power Company" />
        </div>
        <nav>
          {PAGES.map((p) => (
            <a key={p.id} href={"#/" + p.id} className={page === p.id ? "actif" : ""}>
              <span className="icone">{p.icone}</span>{p.libelle}
            </a>
          ))}
        </nav>
        <div className="pied-menu">
          <b>GPC Solar</b>
          <span>Mini-projet SOA · LSI3 FSS</span>
          <span>XML · SOAP · REST</span>
        </div>
      </aside>
      <main>
        {page === "accueil" && <Accueil aller={aller} />}
        {page === "projets" && <Projets notifier={notifier} />}
        {page === "clients" && <Clients notifier={notifier} />}
        {page === "composants" && <Composants notifier={notifier} />}
      </main>
      {toast && <Notification texte={toast} onFin={finToast} />}
    </div>
  );
}

createRoot(document.getElementById("root")!).render(<StrictMode><App /></StrictMode>);
