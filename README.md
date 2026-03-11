# Delivery System API

Système de gestion des livraisons avec modes de livraison configurables et créneaux réservables.

## Fonctionnalités MVP

### 1. Sélection du mode de livraison
Les clients peuvent choisir parmi les modes de livraison disponibles:
- **DRIVE**: Collecte en magasin
- **DELIVERY**: Livraison standard (3 jours)
- **DELIVERY_TODAY**: Livraison le jour même
- **DELIVERY_ASAP**: Livraison dès que possible (1 jour)

### 2. Sélection des créneaux horaires
- Les créneaux sont spécifiques à chaque mode de livraison
- Les créneaux sont réservables et leur capacité est limitée
- Les clients peuvent voir les créneaux disponibles par mode et par date

## Fonctionnalités Bonus Implémentées

### API REST
- ✅ API REST complète avec endpoints CRUD
- ✅ Principes HATEOAS implémentés (liens de navigation)
- ✅ Documentation OpenAPI/Swagger
- ✅ Gestion centralisée des exceptions

### Persistance
- ✅ Base de données H2 (développement)
- ✅ JPA/Hibernate pour la persistance
- ✅ Cache Caffeine pour les données fréquemment consultées

### Streaming et Événements
- ✅ Apache Kafka pour la production/consommation d'événements
- ✅ Événements de réservation et annulation de réservation
- ✅ Listener pour les événements de réservation

### Sécurité
- ✅ Configuration Spring Security
- ✅ Endpoints publics pour les modes de livraison et créneaux
- ✅ Chiffrage des mots de passe avec BCrypt

## Structure du Projet

```
delivery-system/
├── src/main/java/com/delivery/
│   ├── model/
│   │   ├── DeliveryMode.java
│   │   ├── TimeSlot.java
│   │   └── Booking.java
│   ├── repository/
│   │   ├── DeliveryModeRepository.java
│   │   ├── TimeSlotRepository.java
│   │   └── BookingRepository.java
│   ├── service/
│   │   ├── DeliveryModeService.java
│   │   ├── TimeSlotService.java
│   │   ├── BookingService.java
│   │   ├── BookingEventPublisher.java
│   │   └── BookingEventListener.java
│   ├── controller/
│   │   ├── DeliveryModeController.java
│   │   ├── TimeSlotController.java
│   │   └── BookingController.java
│   ├── dto/
│   │   ├── DeliveryModeDTO.java
│   │   ├── TimeSlotDTO.java
│   │   └── BookingDTO.java
│   ├── config/
│   │   ├── SecurityConfig.java
│   │   ├── KafkaConfig.java
│   │   └── OpenApiConfig.java
│   ├── exception/
│   │   ├── DeliveryException.java
│   │   └── GlobalExceptionHandler.java
│   ├── listener/
│   │   └── BookingEventListener.java
│   ├── init/
│   │   └── DataInitializer.java
│   └── DeliveryApplication.java
├── src/test/java/com/delivery/
│   ├── service/
│   │   ├── DeliveryModeServiceTest.java
│   │   └── TimeSlotServiceTest.java
│   └── controller/
│       └── DeliveryModeControllerTest.java
├── src/main/resources/
│   └── application.yml
└── pom.xml
```

## Endpoints API

### Modes de Livraison
- `GET /api/delivery-modes` - Récupérer tous les modes
- `GET /api/delivery-modes/{id}` - Récupérer un mode par ID
- `POST /api/delivery-modes` - Créer un nouveau mode
- `PUT /api/delivery-modes/{id}` - Modifier un mode
- `DELETE /api/delivery-modes/{id}` - Supprimer un mode

### Créneaux Horaires
- `GET /api/time-slots` - Récupérer tous les créneaux
- `GET /api/time-slots/{id}` - Récupérer un créneau par ID
- `GET /api/time-slots/by-mode/{modeId}` - Créneaux disponibles pour un mode
- `GET /api/time-slots/by-mode-and-date/{modeId}` - Créneaux par mode et plage de dates
- `POST /api/time-slots` - Créer un nouveau créneau
- `PUT /api/time-slots/{id}` - Modifier un créneau
- `DELETE /api/time-slots/{id}` - Supprimer un créneau

### Réservations
- `GET /api/bookings/{id}` - Récupérer une réservation
- `GET /api/bookings/customer/{customerId}` - Réservations d'un client
- `GET /api/bookings` - Toutes les réservations
- `POST /api/bookings` - Créer une réservation
- `DELETE /api/bookings/{id}` - Annuler une réservation

## Configuration

### application.yml
```yaml
spring:
  application:
    name: delivery-system
  jpa:
    hibernate:
      ddl-auto: update
    show-sql: false
  datasource:
    url: jdbc:h2:mem:testdb
    driverClassName: org.h2.Driver
  kafka:
    bootstrap-servers: localhost:9092
  cache:
    type: caffeine
    caffeine:
      spec: maximumSize=500,expireAfterWrite=10m
```

## Technologies Utilisées

- **Framework**: Spring Boot 3.2.0
- **Java**: 21
- **Base de données**: H2 (développement)
- **ORM**: JPA/Hibernate
- **Cache**: Caffeine
- **Message Queue**: Apache Kafka
- **Sécurité**: Spring Security
- **Documentation**: Springdoc OpenAPI/Swagger
- **Tests**: JUnit 5, Mockito
- **Build**: Maven

## Démarrage de l'Application

### Prérequis
- Java 21+
- Maven 3.8+
- Kafka (pour les événements)

### Installation
```bash
mvn clean install
```

### Lancer l'application
```bash
mvn spring-boot:run
```

L'application sera accessible à `http://localhost:8080`

### Documentation API
Swagger UI: `http://localhost:8080/swagger-ui.html`

## Exemples d'Utilisation

### Créer une réservation
```bash
curl -X POST http://localhost:8080/api/bookings \
  -H "Content-Type: application/json" \
  -d '{
    "deliveryModeId": 1,
    "timeSlotId": 1,
    "customerId": "customer-123"
  }'
```

### Voir les créneaux disponibles
```bash
curl http://localhost:8080/api/time-slots/by-mode/1
```

### Annuler une réservation
```bash
curl -X DELETE http://localhost:8080/api/bookings/1
```

## Points d'Extension Futurs

1. **Authentification JWT**: Ajouter JWT pour l'authentification des clients
2. **Notifications**: Email/SMS lors des changements de réservation
3. **Paiement**: Intégration de passerelles de paiement
4. **Géolocalisation**: Support pour les livraisons avec géolocalisation
5. **Tableau de bord**: Interface web pour la gestion
6. **Mobile**: Application mobile iOS/Android
7. **Analytics**: Dashboard d'analyse des réservations
8. **Multi-langage**: Support multilingue de l'API

## Architecture

### Design Patterns Utilisés
- **Repository Pattern**: Abstraction de la persistance
- **Service Layer**: Logique métier centralisée
- **DTO Pattern**: Transfert de données entre couches
- **HATEOAS**: Navigation hypermedia dans l'API
- **Event-Driven**: Architecture basée sur les événements Kafka

## Caching Strategy

Les entités suivantes sont cachées:
- **DeliveryModes**: Cache 10 minutes, invalidé lors de modifications
- **TimeSlots**: Cache 10 minutes, invalidé lors de modifications
- **Bookings**: Cache avec clé par ID

## Sécurité

- ✅ CORS configuré
- ✅ CSRF désactivé (API sans état)
- ✅ Endpoints documentés
- ✅ Validation des entrées via DTOs
- ✅ Gestion centralisée des erreurs

## Contribution

Pour contribuer à ce projet:
1. Fork le repository
2. Créer une branche feature
3. Valider que les tests passent
4. Soumettre une Pull Request

## Licence

MIT License

