# SportRent – Sports Equipment Rental Management System

## Project Overview

SportRent is a Java-based sports equipment rental management
system developed for an Object-Oriented Programming group project.

The system allows students to browse sports equipment, submit
rental requests, monitor rental history, view rental fees and
manage reward points.

Administrators can manage student accounts, sports equipment,
rental requests, equipment returns, reward transactions,
automated calculations and rental analytics.

## Group Leader

FATIN ATIKAH BINTI MAHMOD

## System Modules

| Module | Member |
|---|---|
| User Management and Login | Aisyah |
| Rental Management | Fatin |
| Sport Analytics | Balqis |
| Sport Equipment Management | Ain |
| Automated Calculations | Zaza |
| Reward Point Management | Raihana |

## Technologies Used

- Java
- Java Swing
- Eclipse IDE
- MySQL / MariaDB
- XAMPP
- JDBC
- JFreeChart
- MVC Architecture

## User Roles

### Administrator

- Manage student accounts
- Manage sports equipment and inventory
- Approve or reject rental requests
- Confirm equipment returns
- Monitor reward transactions
- View automated rental calculations
- View sports rental analytics

### Student

- Register and log in
- Browse available sports equipment
- Submit rental requests
- View rental history
- Monitor rental fees
- Earn and redeem reward points
- View personal profile

## Reward Point Rules

| Return Type | Reward Points |
|---|---:|
| Early Return | 20 |
| On-Time Return | 10 |
| Late Return | 0 |

| Reward Points | Discount |
|---|---:|
| 50 | RM2.00 |
| 100 | RM5.00 |

## Automated Calculations

Rental Fee = Rental Rate x Rental Duration

Late Penalty = Overdue Days x RM2.00

Total Payable = Rental Fee + Late Penalty - Reward Discount

The late penalty rate is a project-defined demonstration rate.

## Database

Database Name: sportrent_db

Database Tables:

- users
- equipment
- rentals
- returns
- reward_transactions

## Required Libraries

- MySQL Connector/J 26.10.0
- JFreeChart 1.5.6

## How to Run

1. Download or clone this repository.
2. Open or create a Java project in Eclipse.
3. Add the provided Java source files.
4. Configure the required JAR libraries in the Java Build Path.
5. Start Apache and MySQL using XAMPP.
6. Set up the sportrent_db database using the project database schema.
7. Configure DatabaseConnection.java for the local database.
8. Run sportrent.user.view.LoginView.java.

The database schema and required external libraries must be
obtained separately if they are not included in the repository.

## Testing Status

The main functional workflows, including registration, login,
equipment management, rental approval, equipment returns,
reward generation and rental analytics, have been tested.

Extended reward redemption and security testing have not
been fully completed.

## Project Purpose

This project was developed for academic and educational
purposes as part of an Object-Oriented Programming course.
