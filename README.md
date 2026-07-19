# BadWallet V2 – Refactoring SOLID & Architecture Hexagonale

## Présentation

Ce projet est une refonte complète du projet **BadWallet V2** dans le cadre du module de Génie Logiciel.

L'objectif principal est d'améliorer la qualité du code en appliquant les principes **SOLID**, une **architecture hexagonale (Ports & Adapters)** ainsi que plusieurs **Design Patterns**, tout en conservant les fonctionnalités du projet initial.

Le projet est composé de deux microservices :

- **badwallet-api** : gestion des portefeuilles électroniques
- **payment-service** : gestion des paiements de factures

---

# Objectifs du refactoring

Les principaux objectifs étaient :

- améliorer la maintenabilité du code ;
- réduire le couplage entre les composants ;
- séparer clairement le domaine métier de l'infrastructure ;
- appliquer les principes SOLID ;
- remplacer la communication HTTP synchrone entre microservices par RabbitMQ ;
- faciliter les tests et les évolutions futures.

---

# Architecture du projet

```
badwallet-solid-refactoring
│
├── badwallet-api
│
├── payment-service
│
├── docker-compose.yml
│
├── AUDIT_REFACTORING.md
│
├── README.md
│
└── pom.xml
```

---

# Architecture après refactoring

```
                    Client
                       │
                       ▼
                 REST Controllers
                       │
                       ▼
                 Application Layer
                 (Use Cases)
                       │
                       ▼
                 Domain Layer
             (Business Rules)
                       │
      ┌────────────────┴────────────────┐
      │                                 │
      ▼                                 ▼
Persistence Ports                 External Ports
      │                                 │
      ▼                                 ▼
JPA / MongoDB / Redis          Twilio / Stripe / RabbitMQ
```

L'architecture repose sur le principe **Ports & Adapters**, permettant au domaine métier de rester indépendant des technologies utilisées.

---

# Technologies utilisées

## Backend

- Java 17
- Spring Boot 3
- Spring Data JPA
- Spring Data MongoDB
- Spring Data Redis
- Spring AMQP

## Bases de données

- PostgreSQL
- MongoDB
- Redis

## Messaging

- RabbitMQ

## Paiement

- Stripe

## Notifications

- Twilio

## Stockage

- MinIO

## Outils

- Maven
- Docker
- Docker Compose
- Git
- GitHub

---

# Principes SOLID appliqués

- **SRP (Single Responsibility Principle)** : séparation des responsabilités dans les services.
- **OCP (Open/Closed Principle)** : ajout de nouvelles fonctionnalités sans modifier les services existants.
- **LSP (Liskov Substitution Principle)** : utilisation du polymorphisme pour les différents types de factures.
- **ISP (Interface Segregation Principle)** : création de ports spécialisés.
- **DIP (Dependency Inversion Principle)** : dépendance vers des abstractions plutôt que vers des implémentations concrètes.

---

# Design Patterns utilisés

Le projet met en œuvre plusieurs Design Patterns :

- Strategy
- Factory
- Observer
- Ports & Adapters (Architecture Hexagonale)
- Repository
- Event Publisher / Listener

---

# Refactoring réalisé

Les principales améliorations apportées sont :

- suppression de la classe God Object `WalletManagerService` ;
- création de Use Cases indépendants ;
- séparation de la logique métier et de l'infrastructure ;
- création des Ports d'entrée et de sortie ;
- création des Adapters d'infrastructure ;
- mise en place d'un système d'événements métier ;
- remplacement du webhook HTTP par RabbitMQ ;
- externalisation des notifications SMS ;
- externalisation de l'audit des transactions ;
- simplification des services métier.

Les détails de l'audit sont disponibles dans le fichier **AUDIT_REFACTORING.md**.

---

# Communication entre microservices

### Avant

```
payment-service
       │
 RestTemplate (HTTP)
       │
       ▼
badwallet-api
```

### Après

```
payment-service
       │
       ▼
RabbitMQ
       │
       ▼
badwallet-api
       │
       ▼
NotificationListener
       │
       ▼
TwilioSmsAdapter
```

Cette nouvelle architecture réduit le couplage et améliore la résilience du système.

---

# Lancement du projet

## 1. Cloner le dépôt

```bash
git clone <url-du-projet>
```

## 2. Démarrer les services Docker

```bash
docker compose up -d
```

## 3. Compiler le projet

```bash
mvn clean compile
```

## 4. Lancer les microservices

### badwallet-api

```bash
mvn -pl badwallet-api spring-boot:run
```

### payment-service

```bash
mvn -pl payment-service spring-boot:run
```

---

# Vérification

Compilation :

```bash
mvn clean compile
```

Tests :

```bash
mvn clean test
```

Vérification Maven :

```bash
mvn clean verify
```

Génération des exécutables :

```bash
mvn clean package
```

---

# Résultat obtenu

À l'issue du refactoring :

- architecture plus modulaire ;
- faible couplage ;
- meilleure maintenabilité ;
- meilleure extensibilité ;
- communication asynchrone entre microservices ;
- meilleure séparation des responsabilités ;
- respect des principes SOLID.

---

# Auteur

**Ndeye Madeleine DIALLO - M2 CDSD ISM**

Projet réalisé dans le cadre du module Approche SOLID – Refactoring d'une architecture microservices avec application des principes SOLID, de l'Architecture Hexagonale et des Design Patterns.