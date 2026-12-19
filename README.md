# CodeAlpha Student Grade Tracker Website

A beginner-friendly Student Grade Tracker website built for the CodeAlpha Java Programming Internship.

## Features
- Add students with roll number, name and three subject marks
- Validate marks between 0 and 100
- Prevent duplicate roll numbers
- Calculate each student's average, highest and lowest mark
- Dashboard with total students, class average, highest and lowest marks
- Search student records
- Delete student records
- Save records in `data/students.csv` so they persist after restarting

## Technologies
- Java 11 (built-in `HttpServer`)
- HTML
- CSS
- JavaScript
- CSV file storage

## Requirements
- JDK 11 or later
- VS Code (optional)

## How to run on Windows
1. Extract the project ZIP.
2. Open the `CodeAlpha_StudentGradeTracker_Website` folder in VS Code.
3. Open Terminal in that folder.
4. Compile the Java backend:

   ```bash
   javac StudentGradeTrackerServer.java
   ```

5. Start the server:

   ```bash
   java StudentGradeTrackerServer
   ```

6. Open this address in your browser:

   `http://localhost:8080`

7. Keep the terminal running while using the website. Press `Ctrl+C` to stop the server.

## Data storage
Student records are stored in `data/students.csv`. The file is created automatically when the server starts. Do not delete it if you want to keep your records.

## Project structure
```text
CodeAlpha_StudentGradeTracker_Website/
├── StudentGradeTrackerServer.java
├── public/
│   ├── index.html
│   ├── style.css
│   └── script.js
├── data/
│   └── students.csv (created automatically)
└── README.md
```

## Internship
CodeAlpha Java Programming Internship — Task 1: Student Grade Tracker.
