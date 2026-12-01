# mediatheque

Gestion des prêts d'une petite médiathèque, en ligne de commande.

## Prérequis

- Java 21 (JDK)
- Maven 3.9+

## Tests

```bash
mvn test
```

## Utilisation

```bash
mvn -q package -DskipTests
java -jar target/mediatheque-0.1.0.jar stats
java -jar target/mediatheque-0.1.0.jar retards --date 24/11/2026
java -jar target/mediatheque-0.1.0.jar export
```

## Démo des permissions (M6)

```bash
cp .env.example .env
```

Le `.env` contient de faux secrets, utilisés uniquement pour la démo.
