# API Spring Boot – Gestion d'employés

Petit projet réalisé dans le cadre du cours OpenClassrooms **[Créez une application Java avec Spring Boot](https://openclassrooms.com/fr/courses/6900101-creez-une-application-java-avec-spring-boot)**.

L'objectif initial était de découvrir Spring Boot de A à Z : création et structuration d'un projet Maven, configuration, écriture d'une API REST avec Spring Data JPA, puis tests automatisés.

Le projet fournit une API REST simple permettant de gérer une liste d'employés : créer, lister, consulter, modifier et supprimer. Les données sont stockées dans une base H2 en mémoire, réinitialisée à chaque démarrage.

## Fonctionnalités

- API REST CRUD pour la ressource `Employee`.
- Séparation entre les données reçues, l'entité JPA et les réponses HTTP.
- Validation des requêtes entrantes avec Jakarta Validation.
- Hachage des mots de passe avant leur stockage.
- Réponses JSON ne contenant jamais le mot de passe ni son empreinte.
- Gestion des erreurs de validation, des corps JSON incorrects et des identifiants inexistants.
- Tests unitaires et tests d'intégration avec JUnit et MockMvc.

## Ce que j'ai appris / mis en pratique

- Structurer un projet Spring Boot en couches : `controller`, `service`, `repository`, `model`.
- Créer une entité JPA (`@Entity`, `@Table`, `@Column`, `@Id`, `@GeneratedValue`) mappée sur une table H2.
- Utiliser `CrudRepository` de Spring Data pour les opérations CRUD.
- Exposer une ressource via un `@RestController` avec `@GetMapping`, `@PostMapping`, `@PutMapping` et `@DeleteMapping`.
- Injecter les dépendances par constructeur.
- Initialiser une base H2 au démarrage via un script `data.sql`.
- Utiliser Lombok pour réduire le code répétitif.
- Valider les données d'entrée avec `@NotBlank`, `@Email` et `@Size`.
- Séparer les DTO d'entrée (`EmployeeRequest`) et de sortie (`EmployeeResponse`) de l'entité persistée.
- Hacher les mots de passe avec PBKDF2-HMAC-SHA256.
- Écrire des tests avec `@SpringBootTest`, `@AutoConfigureMockMvc` et `MockMvc`.

## Stack technique

- Java 25
- Spring Boot 4.1.1-SNAPSHOT
- Spring Web MVC
- Spring Data JPA
- Spring Security Crypto
- Jakarta Validation
- Base de données H2 en mémoire
- Lombok
- Maven Wrapper
- JUnit 5 / MockMvc

## Structure du projet

```text
src/main/java/com/openclassrooms/api/
├── ApiApplication.java              # Point d'entrée de l'application
├── model/
│   └── Employee.java                # Entité JPA représentant un employé
├── repository/
│   └── EmployeeRepository.java      # Accès aux données
├── service/
│   └── EmployeeService.java         # Logique métier et hachage des mots de passe
└── controller/
    ├── EmployeeController.java      # Endpoints REST et réponses HTTP
    └── EmployeeRequest.java         # DTO des requêtes entrantes et validation

src/main/resources/
├── application.properties           # Configuration du serveur et de H2
└── data.sql                         # Données d'initialisation

src/test/java/com/openclassrooms/api/
├── ApiApplicationTests.java         # Test de chargement du contexte Spring
├── EmployeeControllerTest.java      # Tests du contrôleur
└── EmployeeContractTest.java        # Tests d'intégration du contrat HTTP et de la sécurité
```

## Modèle de données

Un `Employee` possède les champs suivants :

| Champ       | Type   | Colonne en base |
|-------------|--------|------------------|
| id          | Long   | id               |
| firstName   | String | first_name       |
| lastName    | String | last_name        |
| email       | String | mail             |
| password    | String | password         |

Le champ `password` est conservé dans l'entité pour la persistance, mais il est exclu des réponses JSON ainsi que des représentations `toString()`, `equals()` et `hashCode()` générées par Lombok.

## Endpoints de l'API

| Méthode | URL               | Description                           |
|---------|-------------------|---------------------------------------|
| GET     | `/employees`      | Récupère la liste de tous les employés |
| GET     | `/employees/{id}` | Récupère un employé par son identifiant |
| POST    | `/employees`      | Crée un nouvel employé                 |
| PUT     | `/employees/{id}` | Met à jour un employé existant         |
| DELETE  | `/employees/{id}` | Supprime un employé                    |

Les réponses des endpoints de lecture, de création et de modification contiennent uniquement `id`, `firstName`, `lastName` et `email`.

## Règles de validation

- `firstName` et `lastName` sont obligatoires et limités à 250 caractères.
- `email` est obligatoire, doit respecter un format d'adresse e-mail et est limité à 250 caractères.
- `password` est obligatoire lors d'une création.
- Un mot de passe doit contenir entre 12 et 128 caractères et ne doit pas être vide ou uniquement composé d'espaces.
- Lors d'une modification, l'omission du champ `password` ou l'envoi de `null` conserve l'empreinte déjà enregistrée.
- Une requête invalide ou un corps JSON illisible retourne `400 Bad Request` sans renvoyer les valeurs rejetées.
- Un identifiant inexistant lors d'une lecture, d'une modification ou d'une suppression retourne `404 Not Found`.

## Sécurité actuellement implémentée

- Les mots de passe sont hachés avec PBKDF2-HMAC-SHA256, 600 000 itérations et un sel de 16 octets.
- Le mot de passe en clair n'est jamais stocké dans la base.
- Les DTO empêchent l'exposition du mot de passe dans les réponses HTTP.
- Le `toString()` de `EmployeeRequest` masque les données reçues, notamment le mot de passe.
- La console H2 est désactivée.
- L'application écoute uniquement sur `127.0.0.1`.
- Les messages, erreurs de validation et traces internes ne sont pas inclus dans les réponses HTTP par défaut.
- Les données d'exemple dans `data.sql` utilisent la valeur sentinelle `!disabled` et ne correspondent pas à des comptes authentifiables.

> **Limitation importante :** l'authentification et les autorisations des appelants ne sont pas encore implémentées. Cette API est destinée à un usage local de développement et ne doit pas être exposée sur un réseau ni utilisée avec des données réelles.

## Lancer le projet

Le projet inclut le Maven Wrapper : aucune installation globale de Maven n'est nécessaire.

```bash
git clone https://github.com/clem-221/api_springboot.git
cd api_springboot
./mvnw spring-boot:run
```

L'application démarre sur **http://127.0.0.1:9000**.

À chaque démarrage, la base H2 en mémoire est réinitialisée avec trois employés d'exemple définis dans `src/main/resources/data.sql`.

## Tester l'API

Avec `curl` :

```bash
# Lister tous les employés
curl http://127.0.0.1:9000/employees

# Récupérer un employé par identifiant
curl http://127.0.0.1:9000/employees/1

# Créer un employé
curl -X POST http://127.0.0.1:9000/employees \
  -H "Content-Type: application/json" \
  -d '{"firstName":"Jean","lastName":"Dupont","email":"jean.dupont@mail.com","password":"Exemple-local-2026"}'

# Modifier un employé et conserver son mot de passe existant
curl -X PUT http://127.0.0.1:9000/employees/1 \
  -H "Content-Type: application/json" \
  -d '{"firstName":"Jean","lastName":"Dupont","email":"jean.dupont@mail.com"}'

# Modifier un employé avec un nouveau mot de passe
curl -X PUT http://127.0.0.1:9000/employees/1 \
  -H "Content-Type: application/json" \
  -d '{"firstName":"Jean","lastName":"Dupont","email":"jean.dupont@mail.com","password":"Nouveau-local-2026"}'

# Supprimer un employé
curl -X DELETE http://127.0.0.1:9000/employees/1
```

## Lancer les tests

```bash
./mvnw test
```

Les tests vérifient notamment le chargement du contexte, les endpoints du contrôleur, le cycle de vie CRUD, l'absence du mot de passe dans les réponses, le hachage en base, la conservation de l'empreinte lors d'une modification partielle et les réponses `400` et `404` attendues.

## Pistes d'amélioration

- Ajouter une authentification et des autorisations avant tout déploiement partagé.
- Prévoir un parcours distinct et contrôlé pour les changements de mot de passe.
- Remplacer H2 en mémoire par une base adaptée à l'environnement cible.
- Ajouter une configuration distincte pour le développement, les tests et la production.
- Compléter la validation métier, notamment la gestion des doublons d'adresses e-mail.
- Mettre en place une intégration continue pour automatiser la compilation et les tests.

## Ressources

- [Cours OpenClassrooms : Créez une application Java avec Spring Boot](https://openclassrooms.com/fr/courses/6900101-creez-une-application-java-avec-spring-boot)
- [Documentation Spring Boot](https://docs.spring.io/spring-boot/index.html)
