# Laenu kinnitamise teenus (Loan Approval Service)

Coop Panga tarkvaraarendaja praktika kodutöö lahendus. Rakendus haldab laenutaotluste esitamist, valideerimist ja maksegraafikute genereerimist.

## Eeltingimused

Rakenduse käivitamiseks on vajalik:
* **Java 21**
* **Docker** ja **Docker Compose**
* Maven (kaasas `mvnw` skriptina)

## Käivitamine

Järgige neid samme rakenduse püstitamiseks:

1. Käivita programm Docker Desktop
2. **Andmebaasi käivitamine:**
   ```bash
   docker compose up -d
   ```
3. **Rakenduse käivitamine:**
   ```bash
  ./mvnw spring-boot:run
   ```
   Windowsi terminalis (CMD/PowerShell): mvnw spring-boot:run

## API dokumentatsioon:
Pärast rakenduse käivitumist on Swaggeri liides kättesaadav aadressil:
http://localhost:8080/swagger-ui.html

## Tehnoloogiad  

* Raamistik: Spring Boot 3.4  
* Andmebaas: PostgreSQL  
* Migratsioonid: Liquibase  
* Dokumentatsioon: OpenAPI 3 (Swagger)  
* Konteineriseerimine: Docker
