# SmartBank: Smart Banking System

React (Vite) + Spring Boot 3 (Java 17) + MySQL 8.

## Features
- **Account management**: register, open savings/current accounts, demo cash deposit
- **Money transfers**: row-locked, atomic transfers between accounts
- **Transaction history**: search and filter by money in/out
- **Fraud detection**: rule-based risk score on every transfer (see below)
- **Admin dashboard**: stats, fraud alerts, all transactions, disable customers, freeze/unfreeze accounts

## Run it
1. **MySQL**: have MySQL running. The `smartbank` database is created automatically.
2. **Backend**
   ```bash
   cd backend
   export DB_USER=root DB_PASSWORD=yourpassword
   mvn spring-boot:run          # http://localhost:8080
   ```
3. **Frontend**
   ```bash
   cd frontend
   npm install
   npm run dev                  # http://localhost:5173
   ```
4. **Admin login** (seeded on first start): `admin@smartbank.com` / `Admin@123`. Change it before any real use.

## Fraud rules (`FraudService.java`)
| Rule | Points |
|---|---|
| Amount >= 1,00,000 / >= 25,000 | 40 / 20 |
| More than 5x the account's average transfer | 25 |
| 3+ transfers in the last 10 minutes | 30 |
| New recipient and amount >= 10,000 | 15 |
| Transfer between 00:00 and 05:00 | 10 |
| Drains over 90% of the balance | 15 |

Score >= 40: transfer completes but is **FLAGGED** for admin review.
Score >= 70: transfer is **BLOCKED** and no money moves.
Thresholds live in `application.properties`.

## API
| Method | Path | Who |
|---|---|---|
| POST | `/api/auth/register`, `/api/auth/login` | public |
| GET/POST | `/api/accounts` | user |
| POST | `/api/accounts/{id}/deposit` | user |
| POST | `/api/transfers` | user |
| GET | `/api/transactions` | user |
| GET | `/api/admin/stats`, `/users`, `/accounts`, `/transactions?riskOnly=true` | admin |
| POST | `/api/admin/users/{id}/toggle`, `/accounts/{id}/status`, `/transactions/{id}/review` | admin |

## Before production
Set `JWT_SECRET` (32+ chars) and DB credentials via environment variables, serve over HTTPS, remove the demo deposit endpoint, and add rate limiting on `/api/auth/**`.
