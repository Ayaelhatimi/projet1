# TP Kafka et Spring Boot

**Étudiante : Sara Berrada**

Ce TP illustre une communication asynchrone entre une API REST et des consommateurs Kafka dans un système de commandes.

## Prérequis

- JDK 17 ou supérieur, IntelliJ IDEA, Docker Desktop et connexion Internet.
- Spring Boot 3.5.0, Spring Kafka, Maven et Lombok.
- Kafka et ZooKeeper : images Confluent 7.5.0 (comme dans le sujet).
- Le sujet indique Spring Boot 4.1.2 et Java 21 dans son POM. Ici, Spring Boot 3.5.0 et Java 17 sont choisis pour conserver les API JsonSerializer/JsonDeserializer et permettre l'ouverture avec un JDK 17. Les fonctionnalités et le package du sujet sont conservés.

## 1. Importer dans IntelliJ

1. Décompresser le ZIP.
2. Dans IntelliJ IDEA, choisir File > Open et sélectionner le dossier kafkaBroker (contenant pom.xml).
3. Accepter Trust Project et importer le projet Maven si demandé.
4. Choisir un JDK 17 ou supérieur dans File > Project Structure > Project SDK.
5. Attendre la synchronisation Maven. Si les annotations Lombok ne sont pas reconnues, activer l'annotation processing dans Settings > Build, Execution, Deployment > Compiler > Annotation Processors.

## 2. Démarrer Kafka

Ouvrir Docker Desktop, puis dans le terminal IntelliJ, exécuter :

```powershell
docker compose up -d
docker compose ps
```

Attendre que Kafka soit healthy. Si les conteneurs du TP sont déjà créés et correctement configurés, **ne pas lancer Docker Compose en parallèle** : utiliser plutôt `docker start zookeeper` puis `docker start kafka`. Vérifier avec `docker ps`.

## 3. Lancer Spring Boot

Ouvrir `src/main/java/ma/formation/jms/kafkabroker/KafkaBrokerApplication.java` et cliquer sur Run. Le serveur HTTP écoute sur le port 8081 et Kafka sur le port 9092. Attendre l'initialisation des consommateurs et l'attribution des partitions.

## 4. Tests

Importer le fichier `postman/TP_Kafka.postman_collection.json` dans Postman et envoyer les requêtes.

Exemple : POST http://localhost:8081/commandes, Content-Type: application/json

```json
{"id":"1","produit":"PC Portable","quantite":10}
```

Réponse attendue : HTTP 200 et « Commande envoyée ». Cette réponse signifie que l'envoi a été initié, non que le stock et le mail ont terminé leur traitement. La publication confirmée ou son échec apparaît dans les logs du producteur.

Envoyer plusieurs commandes de clés différentes. Les logs attendus (ordre variable) :
- Commande envoyée : Commande(id=1, produit=PC Portable, quantite=10) (partition ..., offset ...)
- Serveur Stock 1: PC Portable **ou** Serveur Stock 2: PC Portable
- Mail envoyé pour : PC Portable

Chaque commande est attribuée à un seul consommateur du groupe stock-group en fonctionnement normal ; mail-group la reçoit indépendamment. Kafka peut livrer un message à nouveau en cas de reprise. Le stock et le mail sont simulés par les logs, sans modification de base de données ni envoi d'e-mail réel. Deux ID différents ne garantissent pas deux partitions différentes : envoyer les six commandes de la collection pour observer la répartition.

## 5. Vérifier le topic et les groupes

```powershell
docker exec kafka kafka-topics --bootstrap-server localhost:9092 --describe --topic commandes
docker exec kafka kafka-consumer-groups --bootstrap-server localhost:9092 --describe --group stock-group
docker exec kafka kafka-consumer-groups --bootstrap-server localhost:9092 --describe --group mail-group
```

- Topic commandes : 3 partitions, facteur de réplication 1.
- stock-group : 2 consommateurs qui se partagent les partitions.
- mail-group : 1 consommateur qui reçoit tous les messages.
- La clé id garantit normalement la même partition pour une même commande tant que le nombre de partitions reste identique.

## 6. Pousser le projet sur Git

Créer un dépôt vide sur GitHub ou sur la plateforme demandée par le professeur. Depuis le dossier kafkaBroker :

```powershell
git init
git add .
git commit -m "TP Kafka Spring Boot"
git branch -M main
git remote add origin URL_DU_DEPOT
git push -u origin main
```

Remplacer URL_DU_DEPOT par l'URL du dépôt réellement créé. Vérifier les fichiers sur la plateforme avant d'envoyer le lien au professeur.

## Arrêter le TP

Arrêter l'application IntelliJ puis utiliser `docker compose stop` si les conteneurs ont été créés par Compose.
