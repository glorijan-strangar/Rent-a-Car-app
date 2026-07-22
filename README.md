# Rent-a-car Application

A Java Swing desktop application for managing a rent-a-car agency. The project was created for the Object-Oriented Programming course and uses CSV files for data storage.

## Features

- role-based user login
- administrator view for users, vehicles, price list, reports, and charts
- agent workflow for clients, reservations, and rentals
- client view for browsing and creating reservations
- automatic yearly subscription assignment for newly registered clients, using the price from the price list
- data persistence through CSV files
- unit tests for service-layer logic

## Technologies

- Java
- Swing
- JUnit 4
- XChart
- CSV files as simple data storage

## Project Structure

```text
src/
  app/          central data loading and saving
  enums/        enumerations, statuses, and categories
  gui/          Swing windows and panels
  main/         application entry point
  model/        domain classes
  repository/   CSV reading and writing
  service/      business logic
  tests/        JUnit tests

data/           application CSV data
lib/            external libraries
```

## Running from Eclipse

1. Import the project into Eclipse as an existing Java project.
2. Make sure `lib/xchart-3.8.8.jar` is added to the Build Path.
3. Run the following class:

```text
src/main/Main.java
```

## Running from the Terminal

If the classes are already compiled into the `bin` folder, the application can be started with:

```powershell
java -cp "bin;lib\xchart-3.8.8.jar" main.Main
```

The project also contains a helper file:

```text
pokreni_novu_verziju.bat
```

## Data

Application data is stored in the `data` folder using CSV files. The most important files are:

- `users.csv`
- `vehicles.csv`
- `vehicle_models.csv`
- `vehicle_categories.csv`
- `price_items.csv`
- `subscriptions.csv`
- `reservations.csv`
- `rentals.csv`

## Tests

Unit tests are located in the `src/tests` package. They use JUnit 4 and cover parts of the service-layer logic, such as:

- price calculation
- reservation creation
- vehicle rental and return
- client subscription assignment

## Charts

The administrator section uses the XChart library to display charts:

- revenue for the previous 12 months
- agent workload for the previous 30 days
- reservation statuses for the previous 30 days

The library is located at:

```text
lib/xchart-3.8.8.jar
```
