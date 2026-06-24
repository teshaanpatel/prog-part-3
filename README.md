# QuickChat — PROG5121 PoE (Group 4)

A Java console chat application built for the PROG5121 Portfolio of Evidence.
Developed in three integrated parts:

- **Part 1 — Registration & Login:** username, password-complexity and South
  African cell-number validation, plus user authentication.
- **Part 2 — Sending Messages:** numeric menu, message ID generation, message
  hashing, 250-character validation, send/store/disregard, and JSON storage.
- **Part 3 — Store Data & Reporting:** parallel arrays (Sent, Disregarded,
  Stored, Hashes, IDs), longest-message search, search by message ID, search by
  recipient, delete by message hash, full message report, and reading stored
  messages back from the JSON file.

## Tech stack
Java 21 · Maven · JUnit 5 · Gson · GitHub Actions (CI)

## Project structure
```
src/main/java/progassignment/
    Login.java      # Part 1
    Message.java    # Part 2 + Part 3
    Main.java       # Console entry point (Parts 1-3)
src/test/java/
    LoginTest.java      # Part 1 unit tests
    MessageTest.java    # Part 2 unit tests
    Part3Test.java      # Part 3 unit tests
```

## Build & test
```bash
mvn test        # run all unit tests
mvn exec:java   # run the application
```

## Attribution
JSON serialisation uses Google Gson — https://github.com/google/gson
