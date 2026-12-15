# StockFlow — Application desktop de gestion de stock

Projet académique Java — fondation de l'interface.

## Prérequis

- JDK 21
- Apache Maven 3.9+
- Interface graphique disponible (Windows, macOS ou Linux)

## Exécution

```sh
java -version
mvn -version
mvn clean javafx:run
```

## Tests

```sh
mvn clean test
```

Sous Linux sans écran : `xvfb-run -a mvn clean test`.

## Structure

- `src/main/java` : application et contrôleurs JavaFX.
- `src/main/resources/fxml` : vues.
- `src/main/resources/css` : styles.
- `src/test/java` : tests JUnit et interactions JavaFX.

Cette étape ne contient ni base de données, ni authentification, ni données réelles.
Les couches modèle, service et DAO seront ajoutées avec les fonctionnalités correspondantes.
