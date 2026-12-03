# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Projet

CLI Java de gestion des prêts d'une petite médiathèque, utilisé comme référence de travail d'une formation. Le code, les commentaires, les messages et les noms d'identifiants sont en français : garder cette convention.

## Commandes

Prérequis : Java 21, Maven 3.9+. Seule dépendance : JUnit Jupiter (tests).

```bash
mvn test                                   # tous les tests
mvn test -Dtest=ReglesTest                 # une classe de test
mvn test -Dtest=ReglesTest#nomDeLaMethode  # une méthode
mvn -q package -DskipTests                 # construit target/mediatheque-0.1.0.jar
java -jar target/mediatheque-0.1.0.jar stats
java -jar target/mediatheque-0.1.0.jar retards --date 24/11/2026
java -jar target/mediatheque-0.1.0.jar export [--sortie DOSSIER]   # défaut : rapports/
```

Options globales : `--data DOSSIER` (défaut `data`), `--date JJ/MM/AAAA` (défaut : aujourd'hui).

## Architecture

Paquet unique `fr.mediatheque` :

- `Cli` — point d'entrée (`mainClass` du jar) : parse les arguments, charge tout via `Stockage`, puis délègue à `Regles` / `Rapports`.
- `Stockage` — lecture des CSV de `data/` (`livres.csv`, `abonnes.csv`, `prets.csv`) : séparateur `;`, en-tête ignoré, UTF-8, dates au format `dd/MM/yyyy` (`Stockage.FORMAT_DATE`). Une date de retour vide → `null`. Colonne optionnelle `type` dans `prets.csv` : vide ou `standard` → `TypePret.STANDARD`, `longue` → `TypePret.LONGUE_DUREE`, autre valeur → `IllegalArgumentException`.
- `Livre`, `Abonne`, `Pret` — modèles immuables. Un `Pret` référence livre et abonné par identifiant (ISBN / id abonné), pas par objet ; `isRendu()` ⇔ date de retour effective non nulle.
- `Regles` — règles métier, méthodes statiques pures sur des listes de `Pret` et une date « aujourd'hui » explicite. Durée de prêt (`dureePretJours`) : `DUREE_PRET_JOURS = 21` en standard, `DUREE_PRET_LONGUE_JOURS = 60` en longue durée. Prix (`prixPret`) : standard gratuit, longue durée au forfait `PRIX_PRET_LONGUE_DUREE` (2,00 €) ; un retard n'entraîne jamais de frais. Les jours de retard ne sont jamais négatifs ; l'échéance le jour même vaut 0 (pas en retard).
- `Rapports` — export CSV des retards vers `retards_AAAAMMJJ.csv` dans le dossier de sortie (créé si besoin).

## Tests

Les tests `StockageTest` et `RetardsPretsEnCoursTest` lisent les **vrais fichiers** `data/*.csv` (via `new Stockage()`, chemin relatif au répertoire de travail) et figent des valeurs attendues au 24/11/2026 (nombre de livres, jours de retard par prêt…). Toute modification des CSV de `data/` peut donc casser ces tests : les mettre à jour en conséquence.

## Démo des permissions (module M6)

`.env.example` contient de **faux secrets** servant à une démo des permissions ; `cp .env.example .env` pour la démo. `.env` est ignoré par git.
