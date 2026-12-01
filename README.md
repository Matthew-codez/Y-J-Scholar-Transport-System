# Transport Log

A trip and fuel logging app for small businesses. It records who drove, how far, how much fuel was used, and who was on board, so owners can track fuel spend, separate business kilometres from personal ones, and keep accurate passenger records for scholar transport payments.

> **Status: in progress.** The backend is under active development.

## The problem

Small transport and delivery businesses often track kilometres and fuel on paper or in WhatsApp messages. That makes it hard to:

- see what fuel actually costs per vehicle or per driver
- tell business kilometres apart from personal ones
- prove who was on a trip, which matters when scholar transport payments depend on passenger records

This app replaces that with one structured log and simple reports.

## Features

Planned:

- Log a trip: date, vehicle, driver, start and end odometer, distance, purpose (business or personal)
- Log fuel: litres, cost, date, linked vehicle
- Record passengers per trip, for scholar transport payment records
- Reports: kilometres and fuel cost per vehicle, driver and month
- Roles so owners see everything and drivers see only their own trips

## Tech stack

- Java, Spring Boot (REST API)
- MySQL
- Git and GitHub
- Spring Security

## Status

- [ ] Project setup and database connection
- [ ] Vehicle endpoints
- [ ] Driver endpoints
- [ ] Trip endpoints (create, list, update, delete)
- [ ] Fuel log endpoints
- [ ] Passenger records per trip
- [ ] Reports
- [ ] Authentication and roles
- [ ] Front end

## Getting started

### Prerequisites

- Java 17 or newer
- MySQL
- Maven (or use the included wrapper)

### Setup

1. Clone the repo:
   ```bash
   git clone https://github.com/Matthew-codez/<repo-name>.git
   cd <repo-name>
   ```
2. Create a MySQL database for the app.
3. Set your database settings as environment variables (do not commit passwords):
   ```bash
   DB_URL=jdbc:mysql://localhost:3306/<database-name>
   DB_USERNAME=<your-username>
   DB_PASSWORD=<your-password>
   ```
4. Run the app:
   ```bash
   ./mvnw spring-boot:run
   ```
5. The API starts on `http://localhost:8080`.

## API overview

<!-- Add a small table once endpoints work, for example:

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | /api/trips | Log a new trip |
| GET | /api/trips | List trips |
-->

## What I'm learning

Building this to practice layered Spring Boot design (controllers, services, repositories), relational data modelling, and keeping a clean Git history on a solo project.

## Author

Matthew Ferreira, Applications Development student at CPUT, Cape Town
[LinkedIn](http://linkedin.com/in/matthew-ferreira-375019315)
