# GPC Solar : application orientée services (XML, SOAP, REST)

Mini-projet du cours **Architecture SOA et services web**, LSI3, Faculté des Sciences de Sfax (2026-2027).

**Green Power Company (GPC)** est un installateur de panneaux solaires à Sfax. Aujourd'hui, un devis se fait à la main :
un technicien lit les factures STEG du client, choisit les panneaux et l'onduleur, puis calcule le prix et la rentabilité.
L'application automatise ce travail et gère les clients, le stock et les projets :

- **Service SOAP `DevisService`** : il dimensionne l'installation (nombre de panneaux, onduleur, disjoncteurs) et chiffre
  le devis (TVA, subvention ANME PROSOL Elec, retour sur investissement) à partir du **catalogue XML** des composants.
- **Service REST** : il gère les clients, les composants en stock et les projets dans **MySQL** (CRUD complet). Pour calculer
  un devis, il appelle lui-même le service SOAP.
- **Interface web** : React, servie par Tomcat avec l'API.

Données d'exemple : les personnes, les prix et les stocks sont inventés.

## Architecture

```
 Navigateur (React)
      │  HTTP + JSON
      ▼
 Tomcat 10 ── gpc-rest.war ─────────────────────────────┐
 │  Jersey (JAX-RS)  /gpc-rest/api/clients, composants, projets
 │  couche web → couche métier → DAO (JPA / Hibernate)  ──► MySQL  gpc_solar
 │                     │
 │                     │ proxy généré par wsimport (gpc-soap-client)
 └─────────────────────┼─────────────────────────────────┘
                       │  HTTP + SOAP (XML)
                       ▼
 ServeurJWS (Endpoint.publish) ── DevisService   http://localhost:8081/gpc/DevisService?wsdl
       couche service → couche métier (MoteurDevis) → catalogue.xml (validé par XSD, lu par JAXB, filtré par XPath)
```

| Module | Rôle | Technologies |
|---|---|---|
| `gpc-xml` | Catalogue `catalogue.xml`, schéma `catalogue.xsd`, validation et requêtes XPath | JAXP (SchemaFactory, Validator, XPath) |
| `gpc-soap` | Service SOAP `DevisService` (3 opérations, 2 SOAP Faults) | Jakarta XML Web Services, JAXB, Endpoint.publish |
| `gpc-soap-client` | Proxy généré à partir du WSDL + client console | wsimport (jaxws-maven-plugin) |
| `gpc-rest` | API REST + interface web compilée, déployée en `.war` | JAX-RS Jersey 3, Jackson, JPA Hibernate 6, MySQL, Tomcat 10 |
| `gpc-web` | Sources de l'interface (déjà compilée dans `gpc-rest/src/main/webapp`) | React 18, TypeScript, Vite |
| `sql/gpc_solar.sql` | Création de la base et jeu de données de test | MySQL 8 |
| `docs/` | Collection Postman (29 requêtes) et requêtes SoapUI | Postman, SoapUI |

## Prérequis

- **JDK 17** ou plus récent, **Maven 3.8+** (ou IntelliJ IDEA, qui inclut Maven)
- **MySQL 8** (ou MariaDB), par exemple avec XAMPP ou WampServer
- Pour les tests : **SoapUI** et **Postman**
- Node.js 18+ seulement pour modifier l'interface (elle est déjà compilée)

Tomcat n'a pas besoin d'être installé : `mvn cargo:run` le télécharge et le lance.

## Installation

```bash
git clone https://github.com/yessinn/tp-projet-soa.git
cd tp-projet-soa

# 1. Base de données (crée gpc_solar et insère 6 clients, 21 composants, 5 projets)
mysql -u root -p < sql/gpc_solar.sql

# 2. Compilation de tous les modules (génère aussi le proxy SOAP avec wsimport)
mvn clean install
```

Le script crée aussi l'utilisateur MySQL `gpc` (mot de passe `gpc123`), limité à la base `gpc_solar` : c'est lui que l'API
utilise par défaut. Pour un autre compte, définissez les variables d'environnement avant de lancer Tomcat :

```bash
# Windows (PowerShell)
$env:DB_USER="root"; $env:DB_PASSWORD="motdepasse"
# Linux / macOS
export DB_USER=root DB_PASSWORD=motdepasse
```

`DB_URL` et `SOAP_URL` peuvent aussi être changés de la même façon.

## Lancement (3 terminaux, dans cet ordre)

```bash
# Terminal 1 : partie XML (validation XSD et requêtes XPath, affichage console)
mvn -pl gpc-xml exec:java

# Terminal 2 : service SOAP (reste ouvert)
mvn -pl gpc-soap exec:java
#   WSDL : http://localhost:8081/gpc/DevisService?wsdl
#   XSD  : http://localhost:8081/gpc/DevisService?xsd=1

# Terminal 3 : service REST et interface sur Tomcat 10 (reste ouvert)
mvn -pl gpc-rest package cargo:run
#   Interface : http://localhost:8080/gpc-rest/
#   API       : http://localhost:8080/gpc-rest/api/sante
```

Client SOAP console (proxy généré), avec le service SOAP démarré :

```bash
mvn -pl gpc-soap-client exec:java
```

Autre possibilité pour le REST : copier `gpc-rest/target/gpc-rest.war` dans le dossier `webapps` d'un Tomcat 10 déjà installé.

Pour modifier l'interface : `cd gpc-web && npm install && npm run dev` (http://localhost:5173, appelle l'API sur le port 8080).
`npm run build` recompile l'interface dans `gpc-rest/src/main/webapp`.

## Service SOAP `DevisService`

| Opération | Entrée | Sortie | SOAP Fault |
|---|---|---|---|
| `calculerDevis` | `installation` (objet JAXB : consommation, toit, phase, financement) | `devis` (kit, prix, rentabilité) | `DonneesInvalides` (consommation hors bornes, toit trop petit ...) |
| `getComposant` | `sku` | `composant` | `ComposantIntrouvable` |
| `listerComposants` | `categorie` (vide = tout) | liste de `composant` (filtre XPath) | `DonneesInvalides` (catégorie inconnue) |

Cycle de vie : annotations `@WebService` / `@WebMethod` / `@WebParam` (`IDevisService`) → publication `Endpoint.publish`
(`ServeurJWS`) → contrat `?wsdl` et `?xsd=1` → proxy `wsimport` (`gpc-soap-client`) → tests SoapUI (`docs/soapui/`).

## API REST

Base : `http://localhost:8080/gpc-rest/api`

| Méthode | URI | Rôle | Codes |
|---|---|---|---|
| GET | `/clients?q=` | lister, rechercher | 200 |
| GET | `/clients/{id}` | lire | 200, 404 |
| GET | `/clients/{id}/projets` | projets du client | 200, 404 |
| POST | `/clients` | créer | 201 + `Location`, 400, 409 (email en double) |
| PUT | `/clients/{id}` | modifier | 200, 400, 404, 409 |
| DELETE | `/clients/{id}` | supprimer | 204, 404, 409 (le client a des projets) |
| GET | `/composants?categorie=&entrepot=&stockBas=` | lister, filtrer | 200 |
| GET, POST, PUT, DELETE | `/composants`, `/composants/{id}` | CRUD | 200, 201, 204, 400, 404, 409 (SKU en double) |
| GET | `/projets?statut=&clientId=` | lister, filtrer | 200, 400 |
| GET, POST, PUT, DELETE | `/projets`, `/projets/{id}` | CRUD | 200, 201, 204, 400, 404, 409 |
| POST | `/projets/{id}/devis` | calculer le devis **via le service SOAP** | 200, 404, 409, 422 (SOAP Fault), 503 (SOAP arrêté) |
| GET | `/sante` | état REST, MySQL, SOAP | 200 |

Les erreurs sont toujours renvoyées en JSON :
`{ "statut": 409, "erreur": "CONFLIT", "message": "...", "details": [] }`.

## Tests

- `mvn test` : tests unitaires du moteur de devis et des SOAP Faults (module `gpc-soap`).
- **Postman** : importer `docs/GPC-Solar.postman_collection.json`, puis lancer la collection (chaque requête vérifie son code HTTP).
  Pour la rejouer, réinitialisez d'abord la base avec `sql/gpc_solar.sql`.
- **SoapUI** : nouveau projet SOAP à partir de `http://localhost:8081/gpc/DevisService?wsdl`, puis coller les requêtes
  de `docs/soapui/` (cas valides et cas qui renvoient une SOAP Fault).

## Structure en couches

| Couche | SOAP (`gpc-soap`) | REST (`gpc-rest`) |
|---|---|---|
| Modèle | `metier.Installation`, `Devis`, `Composant` (JAXB) | `model.Client`, `Composant`, `Projet` (entités JPA) |
| Métier | `metier.MoteurDevis` (dimensionnement, prix) | `metier.ClientService`, `ComposantService`, `ProjetService` (règles, validation) |
| Accès aux données | `catalogue.DepotCatalogue` (XSD + JAXB + XPath) | `dao.*Dao` + `JpaUtil` (JPA) |
| Service | `service.DevisService` (`@WebService`) | `web.*Ressource` (`@Path`), `GestionErreurs`, `FiltreCors` |
| Publication | `serveur.ServeurJWS` (`Endpoint.publish`) | `web.RestApplication` (`@ApplicationPath`) sur Tomcat |
