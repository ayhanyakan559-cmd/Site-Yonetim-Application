# Site Yönetim Uygulaması — Residential Complex Management

**Course:** CSE 305 Software Engineering — Aydın Adnan Menderes University  
**Group Members:** Ayhan Yakan (`241805017`) · Mustafa Ege Türker (`241805034`) · Nazife Kaya (`241805082`)  
**Methodology:** Agile (Scrum on Trello) + TDD + GitFlow Version Control + Apache Maven  
**Live Links:** [Trello Sprint Board](https://trello.com/b/TJRYcEA2/site-y%C3%B6netim-uygulamas%C4%B1-agile-sprint-board) · [Live Django Demo](https://site-yonetim-demo.onrender.com/)  

---

## Hybrid Architecture (Sprint #1 Deliverable)

This repository implements the 10-entity UML domain model (`ResidentialSite`, `Block`, `Unit`, `Person`, `Residency`, `ManagementAssignment`, `DuesCharge`, `Payment`, `MaintenanceRequest`, `Announcement`) and all 14 business rules (`BR01`–`BR14`) across two synchronized layers:

1. **Java 21 + Apache Maven + JUnit 5 GRASP Core (`src/main/java`, `src/test/java`)**  
   - Built with **Apache Maven (`pom.xml` + `mvnw` / `mvnw.cmd`)**, targeting Java 21 and tested with **26 JUnit 5 (`5.11.3`) tests** written test-first (`test:` before `feat:` across feature branches).  
   - Explicitly applies **GRASP Design Patterns**: `Creator`, `Information Expert`, `Controller`, `Pure Fabrication`, `Indirection`, `Low Coupling`, and `High Cohesion`.
2. **Python 3 + Django Web Increment (`complex/`, `config/`)**  
   - Multi-role web application with server-side `@manager_required` and `@person_required` IDOR boundaries, 18 Django automated tests, and the PDF §6 Aydın demo seeder.

---

## Quick Start — Java / Apache Maven Core (Sprint #1)

```powershell
# Compile, run all 26 JUnit 5 TDD tests, and package the executable JAR
.\mvnw.cmd clean test package

# Run the packaged Aydın §6 Sprint #1 verification CLI
java -jar target\site-yonetim-application-1.0.0-SPRINT1.jar
```

On Linux / macOS:

```bash
./mvnw clean test package
java -jar target/site-yonetim-application-1.0.0-SPRINT1.jar
```

---

## Quick Start — Django Web Portal

```powershell
# 1. Create/activate virtual environment and install dependencies
python -m venv .venv
.\.venv\Scripts\Activate.ps1
pip install -r requirements.txt

# 2. Apply migrations and load the fictional PDF §6 demo data
python manage.py migrate
python manage.py seed_demo --reset

# 3. Run Django checks & automated tests, then start server
python manage.py check
python manage.py test -v 2
python manage.py runserver
```

Open `http://127.0.0.1:8000/` in your browser.

---

## Demo Accounts (Web Portal)

All seeded demo accounts use password **`demo-pass-2026`**:

| Username | Person | Role | Notes |
|---|---|---|---|
| `deniz` | Deniz Aras | **Active Manager** | Manages *Example Residential Complex* from 1 Jan 2026 |
| `ayse` | Ayşe Kaya | **Active Resident** | Lives in **A-12** (floor 3) from 1 Sep 2026 |
| `mehmet` | Mehmet Demir | **Active Resident** | Lives in **B-05** (overdue `TRY 1,000` charge) |
| `selin` | Selin Yılmaz | **Active Resident** | Lives in **C-03** (overdue `TRY 700` balance after `P003`) |
| `kemal` | Kemal Aydın | Former Resident | Resided in A-12 (`2025-01-01` – `2026-08-31`) — history only |
| `canan` | Canan Öztürk | Former Manager | Managed site (`2025-01-01` – `2025-12-31`) — history only |

---

## Branching & CI Workflow

- **`main`**: Verified Sprint releases (`Assignment #2 MVP`, `Sprint #1`).
- **`develop`**: Integration branch receiving `--no-ff` merges from feature branches.
- **`feature/*`**: Story/theme branches following Conventional Commits and test-first TDD (`test(...)` -> `feat(...)`).
- **GitHub Actions CI (`.github/workflows/ci.yml`)**: Runs both `./mvnw -B clean test package` (JDK 21) and `python manage.py check && python manage.py test -v 2` (Python 3.12) on every push and pull request.

---

## Project Documents

- [docs/assignment3_sprint1_report.md](docs/assignment3_sprint1_report.md) — Complete Assignment #3 Sprint #1 Report, GRASP/UML Diagrams, Team Task Assignments, Sprint Review & Retrospective, and TDD / Git / Maven Development Plan
- [docs/CSE305_Assignment3_Sprint1_Report.pdf](docs/CSE305_Assignment3_Sprint1_Report.pdf) — Print-ready academic PDF report with embedded diagrams and Trello screenshots
- [docs/agile_project_documents.md](docs/agile_project_documents.md) — Assignment #2 Themes, Epics, User Stories, Product Backlog & Sprint Baseline
- [docs/trello_board_setup.md](docs/trello_board_setup.md) — Trello sprint board configuration aligned with the instructor's Agile Sprint Board template
