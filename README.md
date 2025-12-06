 Architecture Microservices 

Un projet pédagogique qui illustre la conception et l'intégration d'une architecture microservices pour gérer la facturation : clients, produits et factures. Ce document explique l'architecture, montre comment lancer et tester les services, et donne des exemples d'appels pour générer une facture.

---

**Table des matières**

- **Présentation**
- **Architecture**
- **Diagramme d'interactions**
- **Ports des services**
- **Démarrage (ordre recommandé)**
- **Tester les API**
- **Exemple : création d'une facture**
- **Découvertes & Feign**
- **Routage Gateway (statique / dynamique)**
- **Config Server et repo de configuration**
- **Dépannage (Troubleshooting)**
- **Améliorations possibles**

---

**Présentation** 

Ce TP a pour objectif de faire pratiquer les concepts clés des architectures microservices : séparation des responsabilités, découverte de services, configuration centralisée, routage et communication inter-services via OpenFeign. Les services sont conçus pour être autonomes et interconnectés via une gateway et des composants d'infrastructure.

**Objectifs pédagogiques**

- Comprendre la conception de microservices modulaires.
- Mettre en place la découverte de services avec Eureka.
- Centraliser la configuration via un Config Server (mode natif/git).
- Implémenter une Gateway Spring Cloud avec routage statique et dynamique.
- Utiliser OpenFeign pour la communication inter-services.

---

**Architecture — Vue d'ensemble** 

Le système est composé des modules suivants :

- `eureka-server` : annuaire de services (Service Discovery).
- `config-server` : serveur de configuration centralisé (mode natif/git).
- `gateway` : Gateway Spring Cloud pour exposer/diriger les APIs.
- `customer-service` : gestion des clients.
- `inventory-service` : gestion des produits.
- `billing-service` : création et gestion des factures (utilise OpenFeign).
- (optionnel) `docker-compose` : orchestrer les conteneurs localement.

---

**Diagramme d'interactions** (texte)

```
                       +-------------------+
                       |   config-server   |  (config-repo)
                       +---------+---------+
                                 |
                                 v
   [client HTTP] --> [gateway] -->+--------------------------------+
                  (routage)       |                                |
                                  v                                v
                         +---------------+                  +---------------+
                         | customer-svc  |                  | inventory-svc |
                         | (clients)     |                  | (produits)    |
                         +-------+-------+                  +-------+-------+
                                 ^                                  ^
                                 |                                  |
                                 +-----------+  +-------------------+
                                             |  |
                                         +---v--v---+
                                         | billing   |
                                         | (facturation) <-- uses Feign
                                         +-----------+

  Eureka (service discovery) est consulté par tous les services pour se localiser.
```

---

**Ports utilisés (valeurs par défaut proposées)**

| Service | Module / Dossier | Port |
|---|---:|:---:|
| Eureka Discovery | `eureka-server` | `8761` |
| Config Server | `config-server` | `8888` |
| Gateway | `gateway` | `8080` |
| Customer Service | `customer-service` | `8081` |
| Inventory Service | `inventory-service` | `8082` |
| Billing Service | `billing-service` | `8083` |

> Remarque : si vous modifiez les ports dans `application.yml`, adaptez les commandes et les exemples ci-dessous.

---

**Démarrage — ordre recommandé** 

Il est préférable de lancer les services dans l'ordre suivant pour éviter des erreurs de résolution :

1. `eureka-server` (annuaire)
2. `config-server` (serveur de configuration)
3. `gateway` (gateway)
4. `customer-service` (clients)
5. `inventory-service` (produits)
6. `billing-service` (facturation)

Méthodes possibles :

- Exécution Maven depuis les dossiers :

```powershell
cd eureka-server
mvn clean package
mvn spring-boot:run

cd ..\config-server
mvn clean package
mvn spring-boot:run

cd ..\gateway
mvn clean package
mvn spring-boot:run

cd ..\customer-service
mvn clean package
mvn spring-boot:run

cd ..\inventory-service
mvn clean package
mvn spring-boot:run

cd ..\billing-service
mvn clean package
mvn spring-boot:run
```

- Ou construire puis lancer les JAR :

```powershell
mvn -T1C -DskipTests clean package
java -jar eureka-server/target/*.jar
java -jar config-server/target/*.jar
# etc.
```

- Option Docker Compose (si disponible) :

```powershell
docker-compose up --build
```

---

**Tester les API — endpoints principaux** 🧪

Endpoints exposés (exemples) :

- Customer Service
  - `GET  http://localhost:8081/api/customers` — lister
  - `GET  http://localhost:8081/api/customers/{id}` — récupérer
  - `POST http://localhost:8081/api/customers` — créer

- Inventory Service
  - `GET  http://localhost:8082/api/products` — lister
  - `GET  http://localhost:8082/api/products/{id}` — récupérer
  - `POST http://localhost:8082/api/products` — créer

- Billing Service
  - `POST http://localhost:8083/api/bills` — créer une facture (payload ci-dessous)
  - `GET  http://localhost:8083/api/bills/{id}` — récupérer facture

Exemples d'appels `curl` (cross-shell) et `Invoke-RestMethod` PowerShell :

Créer un client (JSON) — `curl` :

```bash
curl -X POST "http://localhost:8081/api/customers" \
  -H "Content-Type: application/json" \
  -d '{"name":"Société Exemple","email":"contact@exemple.com"}'
```

PowerShell équivalent :

```powershell
Invoke-RestMethod -Method Post -Uri http://localhost:8081/api/customers -ContentType 'application/json' -Body '{"name":"Société Exemple","email":"contact@exemple.com"}'
```

Créer un produit :

```bash
curl -X POST "http://localhost:8082/api/products" -H "Content-Type: application/json" -d '{"name":"Widget","price":12.5}'
```

---

**Exemple complet : créer une facture (Billing Service)** 💳

Le `billing-service` reçoit un payload qui référence un `customerId` et une liste de `productId` + quantités. Il consulte `customer-service` et `inventory-service` via OpenFeign pour enrichir les données et calculer le total.

Exemple de requête :

```bash
curl -X POST "http://localhost:8083/api/bills" \
  -H "Content-Type: application/json" \
  -d '{
    "customerId": 1,
    "items": [
      {"productId": 10, "quantity": 2},
      {"productId": 11, "quantity": 1}
    ]
  }'
```

Réponse attendue (exemple) :

```json
{
  "id": 123,
  "customer": {"id":1,"name":"Société Exemple","email":"contact@exemple.com"},
  "items": [
    {"productId":10,"name":"Widget","price":12.5,"quantity":2},
    {"productId":11,"name":"Gadget","price":8.0,"quantity":1}
  ],
  "total": 33.0,
  "createdAt": "2025-12-01T10:00:00Z"
}
```

---

**Adresse du Dashboard Eureka** 

Après le lancement, l'interface de monitoring d'Eureka est accessible par défaut à :

`http://localhost:8761` (vous y verrez la liste des instances enregistrées).

---

**OpenFeign & Service Discovery — principe** 

- OpenFeign : client HTTP déclaratif. Le `billing-service` définit des interfaces annotées (ex : `@FeignClient("customer-service")`) et Spring génère l'implémentation qui effectue les appels REST.
- Service Discovery (Eureka) : chaque service s'enregistre auprès d'Eureka et récupère la liste des instances. Feign, combiné à la découverte, permet d'appeler les services par nom logique (p.ex. `customer-service`) sans connaître les adresses physiques.

Flux simplifié : Billing → Feign client → Eureka résout le nom → Requête HTTP vers l'instance trouvée.

---

**Gateway : routage statique vs routage dynamique** 

- Routage statique : règles fixées dans la configuration locale de la gateway (`application.yml`). Exemple :

```yaml
spring:
  cloud:
    gateway:
      routes:
        - id: customers
          uri: lb://customer-service
          predicates:
            - Path=/api/customers/**
```

- Routage dynamique via Config Server : la gateway lit sa configuration depuis le `config-server` (qui récupère le `config-repo` Git). En changeant le fichier dans le dépôt de configuration et en rechargeant la gateway (ou via refresh endpoint), les routes peuvent être modifiées sans rebuilding.

Points clés :

- Le routage statique est simple et direct pour des démos.
- Le routage dynamique est approprié pour les environnements où la configuration doit évoluer sans redéploiement.

---

**Config Server & `config-repo`** 

Le `config-server` expose les configurations centralisées à partir d'un dépôt (ici en mode natif/git). Structure typique du `config-repo` :

```
config-repo/
  application.yml               # valeurs globales
  gateway.yml                   # configuration spécifique à gateway
  customer-service.yml
  inventory-service.yml
  billing-service.yml
```

Chaque application récupère `/{application}/{profile}` sur le `config-server`, par exemple `http://localhost:8888/customer-service/default`.

Important : sécuriser les accesses en production et gérer les profils (dev/test/prod) pour éviter les fuites de secrets.

---

**Troubleshooting — cas courants** 

- Eureka ne voit pas mes services : vérifiez que chaque application a `spring.application.name` et `eureka.client.serviceUrl.defaultZone` configurés, et que le port n'est pas déjà occupé.
- Config Server renvoie 404 : assurez-vous que le `config-repo` est présent et que le `spring.cloud.config.server.native.searchLocations` (ou git URI) est correctement défini.
- Feign lève des erreurs 404/500 : vérifier les routes exposées par le service cible et le mapping des controllers.
- Gateway retourne 404 pour une route : contrôlez les `predicates` et `uri` dans la configuration; redémarrez ou émettez un /actuator/refresh si configuration dynamique.
- Problèmes de CORS : ajouter une configuration CORS sur la gateway ou sur les services concernés.

Conseil : inspectez les logs (niveau INFO/DEBUG) et le dashboard Eureka pour diagnostiquer la topologie.

---
