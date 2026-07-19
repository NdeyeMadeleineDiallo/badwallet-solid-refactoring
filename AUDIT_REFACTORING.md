# Audit de Conception du Projet Initial (Avant Refactoring)

## 1. Présentation

Le projet **BadWallet V2** est une application composée de deux microservices :

- **badwallet-api** : gestion des portefeuilles électroniques
- **payment-service** : gestion des paiements de factures

L'objectif de cet audit est d'analyser l'architecture initiale fournie, d'identifier les problèmes de conception et de justifier les choix effectués lors du refactoring.

---

# 2. Architecture initiale

L'architecture d'origine reposait sur une séparation en microservices mais présentait plusieurs problèmes de conception.

Les principales couches étaient :

```
Controller
        │
        ▼
WalletManagerService
        │
        ├────────► MongoDB
        ├────────► Redis
        ├────────► PostgreSQL
        ├────────► Twilio
        ├────────► Stripe
        ├────────► Payment Service
        └────────► MinIO
```

Une grande partie de la logique métier était centralisée dans une seule classe.

---

# 3. Problèmes identifiés

## 3.1 Violation du principe SRP (Single Responsibility Principle)

La classe **WalletManagerService** assurait simultanément plusieurs responsabilités :

- création des portefeuilles
- dépôts
- retraits
- transferts
- paiements
- notifications SMS
- audit MongoDB
- génération des références
- appels HTTP
- stockage des évènements

Une modification sur une fonctionnalité pouvait impacter toutes les autres.

---

## 3.2 Couplage fort

Les services métier dépendaient directement des technologies d'infrastructure.

Exemples :

- Twilio
- Stripe
- MongoDB
- RestTemplate
- Redis
- MinIO

Le code métier connaissait directement les implémentations techniques.

Cela rendait les tests difficiles et limitait l'évolutivité.

---

## 3.3 Violation du principe Open/Closed

L'ajout d'un nouveau type de transaction nécessitait de modifier plusieurs méthodes existantes.

Le code n'était donc pas fermé à la modification.

---

## 3.4 Violation du principe Dependency Inversion

Les services dépendaient directement des classes concrètes.

Exemple :

```
WalletManagerService

↓

TwilioSmsService
```

Au lieu de dépendre d'abstractions.

---

## 3.5 Absence d'architecture hexagonale

Le domaine métier dépendait directement :

- de Spring
- de MongoDB
- de Stripe
- de Twilio
- de RestTemplate

Le domaine n'était donc pas indépendant de l'infrastructure.

---

## 3.6 Communication synchrone entre microservices

Le microservice Payment utilisait RestTemplate pour communiquer avec BadWallet.

```
payment-service
      │
 HTTP
      ▼
badwallet-api
```

Cette approche présentait plusieurs limites :

- couplage fort
- dépendance réseau
- faible résilience
- indisponibilité en cas de panne du service distant

---

## 3.7 Services trop volumineux

Certaines méthodes dépassaient plusieurs dizaines de lignes.

Exemples :

- processDeposit()
- processWithdraw()
- processTransfer()
- processPayment()

Ces méthodes mélangeaient :

- validation
- logique métier
- persistance
- audit
- notifications

---

## 3.8 Duplication de logique

Le calcul des références, l'audit et les notifications étaient répétés dans plusieurs méthodes.

Cette duplication augmentait les risques d'erreurs.

---

# 4. Conséquences

Les problèmes identifiés entraînaient :

- faible maintenabilité
- faible extensibilité
- difficulté de test
- couplage élevé
- responsabilités mal réparties
- forte dépendance aux technologies utilisées

---

# 5. Objectifs du refactoring

Le refactoring avait pour objectifs :

- appliquer les principes SOLID
- introduire une architecture hexagonale
- réduire le couplage
- améliorer la maintenabilité
- favoriser la réutilisation
- faciliter les tests
- remplacer les appels HTTP synchrones par RabbitMQ
- séparer clairement le domaine métier de l'infrastructure

---

# 6. Résultat attendu

À l'issue du refactoring :

- les responsabilités sont séparées ;
- les services métiers sont simplifiés ;
- les dépendances sont inversées grâce aux Ports & Adapters ;
- les notifications sont gérées par Observer ;
- la communication inter-microservices repose sur RabbitMQ ;
- l'architecture est plus modulaire, testable et évolutive.