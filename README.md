# Course Registration System (Java Collection Framework PBL)

A complete Swing desktop application where students register for / drop courses and an
administrator manages students, courses and reports. Data is kept in Java Collections and
saved to plain text files in `data/` - **no database required**.

![Dashboard](docs/screenshots/06_admin_dashboard.png)

## Requirements
* JDK 17 or later (`javac -version`)
* Works with VS Code, IntelliJ IDEA, Eclipse or the terminal. No external libraries.

## Run
| OS | Command |
|----|---------|
| Windows | double-click `scripts\run.bat` |
| Linux / macOS | `./scripts/run.sh` |
| Manual | `javac -d out $(find src/crs -name "*.java")` then `java -cp out crs.main.Main` |

**IntelliJ / VS Code:** open the folder, mark `src` as the source root, run `crs.main.Main`.

On first start the app creates `data/` with 10 students, 10 courses and sample registrations.
Delete the `data/` folder to reset to the sample data.

## Logins
| Role | ID / user | Password |
|------|-----------|----------|
| Student | `1001` ... `1010` | `student123` |
| Admin | `admin` | `admin123` |

## Tests
`./scripts/test.sh` (or `scripts\test.bat`) runs 22 automated test cases with a built-in runner (no JUnit needed).

## Project structure
```
src/crs/
  model/        Person (abstract), Student, Admin, Course, RegistrationRecord
  repository/   StudentRepository, CourseRepository, RegistrationRepository, FileDataStore  <- collections live here
  service/      StudentService, CourseService, RegistrationService, ReportService, AuthService
  controller/   AppController (only class the UI talks to; saves files after every change)
  ui/           LoginFrame/Panel, MainFrame/Panel, Dashboard, Catalogue, Register, MyCourses,
                CourseManagement, StudentManagement, Reports, Theme, UiKit
  utility/      Validator, CourseComparators, SampleData
  exception/    AppException + 7 specific exceptions
  main/         Main
src/test/crs/test/  TestRunner, ScreenshotGenerator
docs/               PBL_Documentation.md, VIVA_QA.md, screenshots/
```

## Features
Students: login, dashboard, catalogue (search/sort/filter), register, drop, credits, history.
Admin: everything above for any student + add/update/delete/search students and courses + reports + export.
Validation everywhere (empty fields, duplicates, full courses, bad IDs) - errors appear as dialogs, the app never crashes.

## Push to GitHub
```
git init
git add .
git commit -m "Course Registration System - Java Collection Framework PBL"
git branch -M main
git remote add origin https://github.com/<your-username>/CourseRegistrationSystem.git
git push -u origin main
```
