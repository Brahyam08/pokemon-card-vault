# Pokémon Card Vault

REST API for managing a personal Pokémon TCG card collection and trading cards with other users. Built by a Pokémon TCG collector who wanted a real way to track a collection's market value and handle trades — not just a spreadsheet.

## Tech Stack

- **Java 21** + **Spring Boot 3.x**
- **PostgreSQL 16**
- **Spring Security** with JWT authentication
- **Spring Data JPA** with Hibernate
- **Pokémon TCG API** integration (external REST API consumption)
- **Swagger/OpenAPI** for interactive documentation
- **Docker** + Docker Compose
- **Lombok** for boilerplate reduction
- **BCrypt** for password hashing

## Features

- JWT-based authentication (all users register as standard `USER`; `ADMIN` accounts are provisioned manually for platform moderation)
- **Live integration with the [Pokémon TCG API](https://pokemontcg.io)** — cards are enriched automatically with real name, type, rarity, set, artwork, and market price by just providing a card ID
- **Public card search** (`/api/pokemon/search`) — look up any Pokémon card in the TCG catalog before deciding to add it to a collection, no login required
- Personal card collection management — each card tracks physical condition (Mint, Near Mint, Excellent, Good, Played) and trade availability, independent from its market data
- **Full trade workflow** with state machine: `PROPOSED → ACCEPTED/REJECTED → COMPLETED`. On completion, card ownership is transferred between users automatically
- Global error handling with meaningful HTTP status codes
- Input validation on all request bodies
- Dockerized for easy deployment

## Getting Started

### Prerequisites

- Java 21
- Maven
- PostgreSQL 16
- Docker (optional)

### Option 1 — Run locally

1. Create the database:

```bash
psql -U your_username postgres
CREATE DATABASE pokemon_card_vault;
\q
```

2. Update `src/main/resources/application.yml` with your database credentials.

3. Run the application:

```bash
mvn spring-boot:run
```

### Option 2 — Run with Docker

```bash
docker compose up --build
```

This starts both the API and a PostgreSQL instance. No local database setup needed.

### Access the API

- API base URL: `http://localhost:8080`
- Swagger UI: `http://localhost:8080/swagger-ui/index.html`

## Live Demo

- **API:** [https://pokemon-card-vault.onrender.com](https://pokemon-card-vault.onrender.com)
- **Swagger UI:** [https://pokemon-card-vault.onrender.com/swagger-ui/index.html](https://pokemon-card-vault.onrender.com/swagger-ui/index.html)

> Hosted on Render's free tier — the service spins down after periods of inactivity, so the first request after idle time can take a few seconds to respond.

## API Endpoints

### Authentication (public)

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/auth/register` | Register a new user (always assigned role `USER`) |
| POST | `/api/auth/login` | Login and receive a JWT token |

### Pokémon TCG Search (public)

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/pokemon/search?name={name}` | Search the Pokémon TCG catalog by card name |

### Cards (requires token)

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/cards` | List all cards across all collections |
| GET | `/api/cards/user/{userId}` | List a specific user's collection |
| GET | `/api/cards/{id}` | Get a card by ID |
| POST | `/api/cards` | Add a card to your collection by its Pokémon TCG API ID |
| PUT | `/api/cards/{id}` | Update a card's condition or trade availability |
| DELETE | `/api/cards/{id}` | Remove a card from your collection |

### Trades (requires token)

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/trades` | Propose a trade (offered card, requested card, receiving user) |
| PATCH | `/api/trades/{id}/accept` | Accept a proposed trade |
| PATCH | `/api/trades/{id}/reject` | Reject a proposed trade |
| PATCH | `/api/trades/{id}/complete` | Complete an accepted trade — swaps card ownership |
| GET | `/api/trades/{id}` | Get trade details |

### Users (requires token)

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/users` | List all users |
| GET | `/api/users/{id}` | Get user by ID |
| DELETE | `/api/users/{id}` | Delete a user |

## Typical Flow

1. **Search for a card** you own, no account needed:

```
GET /api/pokemon/search?name=Charizard
```

2. **Register** and **login** to get a JWT:

```json
POST /api/auth/register
{
    "username": "ash",
    "email": "ash@pallet.town",
    "password": "pikachu123"
}
```

3. **Add the card** to your collection using the ID from the search results:

```json
POST /api/cards
Authorization: Bearer <token>
{
    "apiCardId": "gym2-2",
    "condition": "NEAR_MINT",
    "availableForTrade": true
}
```

The API automatically fetches and stores the card's name, type, rarity, set, artwork, and current market price.

4. **Propose a trade** with another user:

```json
POST /api/trades
Authorization: Bearer <token>
{
    "offeredCardId": 3,
    "requestedCardId": 4,
    "receiverUserId": 2
}
```

5. The receiving user **accepts**, then either party **completes** the trade — at which point both cards actually change owners in the database.

## Project Structure

```
src/main/java/com/brahyam/pokemoncardvault/
├── config/          → Security, JWT, error handling, Swagger
├── controller/      → REST endpoints
├── dto/             → Request/response objects
├── entity/          → Database models
├── repository/      → Data access layer
├── service/         → Business logic, Pokémon TCG API client
└── PokemonCardVaultApplication.java
```

## Design Decisions

- **Single role for regular users** — anyone can register and immediately trade; there's no reason to gate that behind a role choice. `ADMIN` exists only for moderation and is never assignable through the public registration endpoint.
- **Cards are enriched server-side, not client-side** — a user only ever needs to supply an `apiCardId`. The API calls the Pokémon TCG API itself and populates name, type, rarity, images, and market price, keeping the client contract minimal and the source of truth consistent.
- **Trade as a state machine** — rather than a single boolean flag, trades move through explicit states (`PROPOSED`, `ACCEPTED`, `REJECTED`, `COMPLETED`). Ownership only changes on `COMPLETED`, which keeps the operation atomic and auditable — nothing changes hands until both parties have agreed.
- **Condition is separate from market data** — a card's `condition` (Mint, Near Mint, etc.) is set by the owner and is independent of the API's market price, since real-world card value depends on physical state, not just the printed card.
- **DTOs for input, entities for output** — request bodies use dedicated DTOs with validation, and passwords are excluded from every response via `@JsonIgnore`.

## Future Improvements

- Card grading support (PSA-style 1–10 scale) as an additional value multiplier
- Trade restrictions based on physical proximity (geolocation-based local trading)
- Marketplace with fixed-price card sales
- Trade offer negotiation (counter-offers)
- Price history tracking per card
- Frontend client to browse collections and cards visually