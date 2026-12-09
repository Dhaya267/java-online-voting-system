# Online Voting System (Java + MySQL)

A console-based educational project demonstrating voter registration, login, one-vote-per-account enforcement, and result counting.

> **Important:** This is a classroom demonstration only. It is not suitable for real public elections or legally binding voting. It does not verify real-world voter identity, provide ballot secrecy, or undergo independent security audits.

## Requirements
- JDK 17+
- MySQL 8+
- Maven

## Setup
1. Run `database.sql` in MySQL Workbench.
2. Configure database environment variables if needed:
   - `DB_URL` (default: `jdbc:mysql://localhost:3306/online_voting`)
   - `DB_USER` (default: `root`)
   - `DB_PASSWORD` (default: empty)
3. Import this folder as a Maven project in IntelliJ IDEA or Eclipse.
4. Run `com.codtech.voting.VotingApplication`.

## Features
- Voter registration with unique usernames
- Password hashing with PBKDF2 and random salt
- Login validation
- One vote per registered account, enforced by a database UNIQUE constraint
- Candidate listing
- Vote counting and results display
- Prepared statements for database queries

## GitHub repository name
`java-online-voting-system`

## Future improvements
- Java Swing/JavaFX graphical interface
- Admin dashboard and candidate management
- Election start/end dates
- Unit tests and better validation
