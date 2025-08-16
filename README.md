# Billing Module (Spring Boot 3, Java 17)

Mini-module de facturation avec gestion des clients, factures, calcul auto des montants et export JSON.

## Tech
- Java 17
- Spring Boot 3.x (Web, Validation, Data JPA)
- H2 en mémoire
- Spring Security (Basic Auth, en mémoire)
- Swagger (springdoc-openapi)
- Tests JUnit
- MVC clair, code commenté

## Lancer
```bash
mvn spring-boot:run
```
Swagger UI : `http://localhost:8080/swagger-ui.html`  
H2 console : `http://localhost:8080/h2-console` (JDBC URL: `jdbc:h2:mem:billingdb`)

Authentification basique (par défaut) :
- `admin` / `password`
- `user` / `password`

## Endpoints (résumé)
- `GET /api/clients` : liste des clients
- `POST /api/clients` : créer un client `{name,email,siret}`
- `GET /api/clients/{id}` : détail client

- `GET /api/invoices` : liste des factures
- `POST /api/invoices` : créer une facture `{clientId,date,lines:[{description,quantity,unitPriceHt,vatRate}]}`
- `GET /api/invoices/{id}` : détail facture
- `GET /api/invoices/search?clientId=&start=&end=` : recherche (bonus)

## Exemple POST facture
```json
{
  "clientId": 1,
  "date": "2025-08-01",
  "lines": [
    { "description": "Dev", "quantity": 10, "unitPriceHt": 400, "vatRate": "VAT_20" },
    { "description": "Audit", "quantity": 2, "unitPriceHt": 500, "vatRate": "VAT_10" }
  ]
}
```

## Règles métier
- Au moins une ligne par facture (validé côté backend)
- Aucun champ vide (validation Jakarta)
- TVA: 0%, 5.5%, 10% ou 20% (Enum `VatRate`)

## Export JSON
Les endpoints retournent des DTO complets (facture + lignes + totaux) en JSON prêt à l'export.

## Notes
- Remplace H2 par PostgreSQL si besoin (profile prod).
- Ajoute plus de tests métier si nécessaire.
```
