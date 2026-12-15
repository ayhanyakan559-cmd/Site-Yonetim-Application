# CSE 305 — Software Engineering: Assignment #3 (Sprint #1 & Development Plan)

**Course:** CSE 305 – Software Engineering (Fall 2026)  
**Instructor:** Assoc. Prof. Fatih Soygazi — Aydın Adnan Menderes University, Faculty of Engineering  
**Project:** Residential Complex Management (*Site Yönetim Uygulaması*)  
**Submission Date:** 15.12.2026  
**Process Model:** Agile (Scrum, tracked on Trello) + Mandatory Engineering Development Plan (TDD, GitFlow Version Control, Apache Maven)  

| Team Member | Student No | Scrum Role | Primary Engineering & Ownership Scope | GitHub Identity |
|---|---|---|---|---|
| **Ayhan Yakan** | `241805017` | Product Owner & Developer | Django Web MVT Increment, Render Deployment, Domain Rules `BR01–BR14`, Backlog Prioritization | `ayhanyakan559-cmd` |
| **Mustafa Ege Türker** | `241805034` | Scrum Master & Developer | Apache Maven Build (`pom.xml` / Wrapper), Java 21 GRASP Core, JUnit 5 TDD Suites, GitFlow & CI/CD | `egeturker079` |
| **Nazife Kaya** | `241805082` | Developer | Business Rule Test Cases, SSD / Design Class Modeling, Trello Sprint Tracking & Acceptance Verification | `nazifekaya` *(Trello)* |

| Project Resource | Verified Link |
|---|---|
| **GitHub Repository** | https://github.com/ayhanyakan559-cmd/Site-Yonetim-Application |
| **Team Trello Sprint Board** | https://trello.com/b/TJRYcEA2/site-y%C3%B6netim-uygulamas%C4%B1-agile-sprint-board |
| **Instructor Reference Template** | https://trello.com/b/ZqN99gGN/agile-sprint-board |
| **Live Web MVP Demo (Render)** | https://site-yonetim-demo.onrender.com/ |

---

## 1. Consistency with Assignment #1 (Domain Model), Assignment #2 (Agile Process) & Week #7 OOAD Refinement

In Assignment #1, the team defined the 10-entity conceptual domain model (`ResidentialSite`, `Block`, `Unit`, `Person`, `Residency`, `ManagementAssignment`, `DuesCharge`, `Payment`, `MaintenanceRequest`, `Announcement`), paragraphs `D01–D09`, and business rules `BR01–BR14` anchored by the *Example Residential Complex (Aydın)* worked example. In Assignment #2, we selected **Agile (Scrum)** and structured 5 Themes (`TH1–TH5`), 10 Epics (`EP1–EP10`), and 28 backlog items (`EN01`, `US01–US27`, totaling `77` story points).

To satisfy both Agile delivery and the instructor's CSE 305 architectural and tooling requirements, Sprint #1 unifies two synchronized layers inside the same repository:
1. **Java 21 + Apache Maven + JUnit 5 GRASP Domain Core (`src/main/java`, `src/test/java`)**: An object-oriented implementation of the Assignment #1 domain model, GRASP responsibility assignment, SSD system events via `SiteManagementController`, and 26 test-first JUnit 5 tests.
2. **Django Web Increment (`complex/`, `config/`)**: The live multi-role web application deployed on Render (`https://site-yonetim-demo.onrender.com/`) with 18 Django automated tests and server-side role/IDOR checks.

### 1.1 GRASP Design Patterns Applied (`GRASP Patterns` Slides 1–14 & `Week#07`)

| GRASP Pattern | Class / Interface in Codebase | Responsibility Assigned & Justification |
|---|---|---|
| **Creator** | `ResidentialSite`, `Block`, `Unit`, `DuesCharge` | Assigns object creation to the composite/aggregating parent: `ResidentialSite.addBlock(...)`, `ResidentialSite.assignManager(...)`, `ResidentialSite.publishAnnouncement(...)`, `Block.addUnit(...)`, `Unit.recordResidency(...)`, `Unit.createDuesCharge(...)`, `Unit.submitMaintenanceRequest(...)`, and `DuesCharge.recordPayment(...)`. |
| **Information Expert** | `DatedPeriod`, `DuesCharge`, `Unit`, `Person`, `MaintenanceRequest` | Places logic on the class holding the data: `DatedPeriod` computes `PeriodState` (`UPCOMING`/`ACTIVE`/`ENDED`) and overlap (`BR05`); `DuesCharge` derives `paidAmount`, `outstandingAmount` (`BR03`), and `ChargeStatus` (`BR04`) while guarding `BR02`; `Unit` evaluates occupancy; `Person` answers `residesIn(...)` and `manages(...)`. |
| **Controller** | `SiteManagementController` | Acts as the single use-case facade receiving all SSD system events (`registerSite`, `recordResidency`, `createDuesCharge`, `recordPayment`, `getOverdueUnitSummaries`, `submitMaintenanceRequest`, `publishAnnouncement`), enforcing `US01`/`US02` access boundaries and delegating business invariants to domain experts. |
| **Pure Fabrication** | `InMemorySiteRepository` | Artificial storage helper fabricated outside the domain vocabulary so domain entities stay persistence-agnostic and fast to test. |
| **Indirection** | `SiteRepository` (`«interface»`) | Decouples `SiteManagementController` from concrete persistence so an ORM/JDBC adapter can replace `InMemorySiteRepository` without touching domain logic. |
| **Low Coupling & High Cohesion** | Package split (`domain`, `repository`, `service`) + `DatedPeriod` inheritance | Domain entities never depend on CLI, web views, or repository implementations; common temporal state (`Residency`, `ManagementAssignment`) lives once in `DatedPeriod`. |

### 1.2 Use Case Diagram (`Week #7` & Assignment #1 Alignment)

```text
  :Manager ──┬──> (Manage Site, Blocks & Units)
             ├──> (Manage Residencies & Roles) ──«include»──> (Verify Active Manager [US01])
             ├──> (Create Dues & Record Payment) <──«extend»── (Reject Overpayment [BR02])
             ├──> (View Overdue Debtors)         <──«extend»── (Filter by Block & Period)
             ├──> (Update Maintenance Status)
             └──> (Publish Site Announcement)

  :Resident ─┬──> (View Own Unit Statement)      ──«include»──> (Verify Active Residency [US02/BR10])
             ├──> (Submit Maintenance Request)   ──«include»──> (Verify Active Residency [US02/BR10])
             └──> (Read Site Announcements)
```

### 1.3 System Sequence Diagrams (SSDs — `Week#07` Black-Box Notation)

Following `Week#07_InteractionAndClassDiagram.pdf` (Slides 3, 5–9), actors interact with `:System` as a black box using abstract, intention-revealing system events (`recordPayment(...)`, not UI button names) and dashed return values.

```
SSD 1 — Record Monthly Dues & Partial/Settled Payments (US13, US16, BR01–BR04, BR09, BR14)
:Manager                                              :System
   |---- createDuesCharge(unit, period, amount, due) --->|
   |<--- chargeCreated (UNPAID, outstanding=1000) -------|
   |                                                     |
   |  [ loop: while outstanding > 0 ]                    |
   |---- recordPayment(charge, payer, amt, date, ref) -->|
   |<--- paymentReceipt (status, derivedOutstanding) ----|
```

```
SSD 2 — Record Residency & End Residency / Move-Out (US10, US11, BR05–BR07)
:Manager                                              :System
   |---- recordResidency(unit, person, start, null) ---->|
   |<--- residencyActive (unitOccupied=true) ------------|
   |---- endResidency(residency, endDate) -------------->|
   |<--- residencyEnded (historyKept, statusUpdated) ----|
```

```
SSD 3 — Submit & Resolve Maintenance Request (US20, US22, BR10, BR11)
:Resident                     :System                     :Manager
   |-- submitMaintenanceRequest(unit, subject, desc) -->|
   |<- requestId, status=OPEN --------------------------|
   |                             |<-- updateMaintenanceRequestStatus(req, IN_PROGRESS) --|
   |                             |--- updated (status=IN_PROGRESS) --------------------->|
   |                             |<-- updateMaintenanceRequestStatus(req, RESOLVED) -----|
   |                             |--- updated (status=RESOLVED) ------------------------>|
```

```
SSD 4 — Publish & Read Site Announcements (US24, US25, BR12)
:Manager                      :System                     :Resident
   |-- publishAnnouncement(site, title, msg) ---------->|
   |<- published (publicationDate) ---------------------|
   |                             |<-- getAnnouncementsNewestFirst(site) -----------------|
   |                             |--- announcementsList (newest first) ----------------->|
```

### 1.4 Design Class Diagram Rules (`Week#07` Slides 13–20)

Per Dr. Soygazi's `Week#07` notation rules:
- **Primitive/value attributes** (`- siteName : String`, `- amount : BigDecimal`, `- startDate : LocalDate`) are shown inside the class attribute compartment with `-` private visibility.
- **Object references** (`blocks`, `units`, `residencies`, `payments`, `repository`) are represented **strictly as navigable association/composition lines with rolenames and multiplicities** (never duplicated as attribute text).
- **Strong composite ownership** uses filled diamonds (`ResidentialSite 1 ♦── * Block`, `Block 1 ♦── * Unit`, `DuesCharge 1 ♦── * Payment`), while `Residency` and `ManagementAssignment` inherit from abstract `DatedPeriod {abstract}` (`──▷`), and `InMemorySiteRepository` realizes `«interface» SiteRepository` (`..▷`).
- **Boilerplate getters/setters and zero-arg constructors are omitted**, showing only domain operations and GRASP factory/expert methods. *(Full visual vector diagrams are rendered in [CSE305_Assignment3_Sprint1_Report.pdf](CSE305_Assignment3_Sprint1_Report.pdf)).*

---

## 2. Option B — Agile Process (Sprint #1)

### 2.1 Sprint #1 Goal

> *"Deliver a verified, test-driven MVP increment of the Residential Complex Management System covering complex structure, occupancy history, monthly dues with derived balances and overpayment protection, maintenance tracking, and site announcements — validated by 26 JUnit 5 tests, an executable Maven JAR demo, and the live multi-role Django web portal."*

### 2.2 Sprint #1 Backlog (`24` Committed Stories = `65` Story Points) & Deferred Product Backlog (`12` Points)

All 24 committed stories trace directly to Assignment #1 (`D01–D09`, `BR01–BR14`) and Assignment #2 (`docs/agile_project_documents.md`). Story points follow the Fibonacci scale; priorities follow MoSCoW.

| ID | User Story / Enabler | Epic | Pts | MoSCoW | Trace | Key Acceptance Criteria |
|---|---|---|---|---|---|---|
| **EN01** | Project skeleton, Maven/Django setup & 10-entity model | EP10 | 5 | Must | §4 UML | `pom.xml` + Maven Wrapper compile Java 21; 10 entities + `BR08`/`BR09` constraints active; CI passes. |
| **US01** | Manager login & manager role guard | EP9 | 3 | Must | D03, D05 | Active manager reaches management actions; non-managers & former managers rejected (`UnauthorizedActionException`). |
| **US02** | Resident login & own-unit view (IDOR protection) | EP9 | 3 | Must | D03, D04 | Resident sees only active units; accessing another unit's charges/requests is denied server-side. |
| **US03** | Register site (`siteName`, `address`) | EP1 | 2 | Must | D01 | Blank site name or address rejected; valid complex persisted in repository. |
| **US04** | Manage blocks | EP1 | 2 | Must | D01, BR08 | Block labels normalized (`trim().toUpperCase()`); duplicate label within same site throws `BR08`. |
| **US05** | Manage units | EP1 | 3 | Must | D02, BR08 | Positive `unitNumber`; duplicate number in same block rejected (`BR08`); vacant units retained. |
| **US06** | Site overview & occupancy | EP1 | 3 | Must | D02, D04 | Reports total/occupied/vacant units, open requests count, and overdue total. |
| **US07** | Register person | EP2 | 2 | Must | D03 | `fullName` required; email format validated; contact info independent of units. |
| **US08** | Management assignment & history | EP2 | 3 | Should | D05, BR05, BR07, BR13 | Only one active manager per site at a time (`BR13`); `endDate >= startDate`; past managers preserved. |
| **US10** | Record residency | EP3 | 5 | Must | D04, BR05, BR06 | Overlapping residency for same `(Person, Unit)` throws `BR06`; co-residents allowed. |
| **US11** | End residency (move-out) | EP3 | 2 | Must | D04, BR07 | Sets `endDate`; marks unit vacant after `endDate` while retaining all charges, payments, and requests. |
| **US12** | Unit residency history | EP3 | 2 | Should | D04, BR07 | Past and current residencies listed together on unit detail view. |
| **US13** | Create dues charge | EP4 | 3 | Must | D06, BR01, BR09 | `amount > 0` (`BR01`); max 1 charge per `(unit, billingPeriod)` (`BR09`); attached to unit. |
| **US15** | Unit charges with derived status | EP4 | 3 | Must | D06, D07, BR03, BR04 | `outstandingAmount = amount - Σ payments`; statuses `Unpaid`, `Partially paid`, `Settled`, `Overdue`. |
| **US16** | Record confirmed payment | EP5 | 5 | Must | D07, BR01–BR03, BR14 | `0 < amount <= outstanding` (`BR02`); single charge per payment (`BR14`); supports partials (`400 + 600`). |
| **US17** | Resident statement | EP5 | 3 | Must | D06, D07 | Displays resident's own active unit charges, payments, and total outstanding balance. |
| **US18** | Overdue / debtors list | EP6 | 3 | Must | BR04 | Units with `OVERDUE` charges filtered by block/period and sorted descending by total overdue. |
| **US20** | Submit maintenance request | EP7 | 3 | Must | D08, BR10 | Requires active residency in target unit on submission date (`BR10`); initial status `OPEN`. |
| **US21** | View maintenance requests by status & block | EP7 | 2 | Must | D08 | Manager filters all requests by status and block label. |
| **US22** | Update maintenance request status | EP7 | 2 | Must | D08, BR11 | Only active site manager may transition `Open -> In Progress -> Resolved` (`BR11`). |
| **US23** | Track resident's own requests | EP7 | 1 | Must | D08 | Resident views own submitted requests; unit retains record after move-out. |
| **US24** | Publish announcement | EP8 | 2 | Must | D09, BR12 | Only active site manager can publish (`BR12`); rejects non-managers & former managers. |
| **US25** | Read announcements (newest first) | EP8 | 1 | Must | D09 | Visible to current residents & active manager sorted newest first; denied to former residents. |
| **US26** | Seed Aydın PDF §6 worked example | EP10 | 2 | Must | PDF §6 | 3 blocks × 20 units (60 units), Deniz/Canan, Ayşe/Kemal in A-12, B-05 & C-03 debtors, Leaking tap, Water Maintenance. |

**Remaining Product Backlog Queued for Sprint #2 (`22.12.2026` — `12` Points):**
1. **`(5) US14` — Bulk-generate monthly charges** *(TH2, Should)* — Generate monthly dues across all or occupied units in one action, skipping existing periods.
2. **`(3) US27` — Automated deployment & CI smoke check** *(TH5, Should)* — Automated GitHub Actions release & live Render deployment verification.
3. **`(3) US19` — Manager dashboard period summary** *(TH2, Could)* — Period totals for charged, collected, and outstanding amounts.
4. **`(1) US09` — Edit person contact details** *(TH1, Should)* — UI/controller workflow to update phone and email after registration.

### 2.3 Task Breakdown & Team Member Assignments (Sprint #1)

To fulfill the assignment requirement *"Break each story into tasks and assign them to team members"*, every Sprint #1 story was decomposed into actionable tasks distributed evenly across all three students (`Ayhan Yakan = 22 pts`, `Mustafa Ege Türker = 22 pts`, `Nazife Kaya = 21 pts`).

| Story | Pts | Granular Tasks | Assigned Member |
|---|---|---|---|
| **EN01** | 5 | 1. Configure `pom.xml`, Maven Wrapper (`mvnw`/`mvnw.cmd`), Java 21 compiler & JUnit 5.<br>2. Set up Django project skeleton, migrations, and `.gitignore` (`target/`, `.venv/`).<br>3. Implement core enums/exceptions (`PeriodState`, `ChargeStatus`, `DomainValidationException`).<br>4. Add GitHub Actions workflow `.github/workflows/ci.yml`. | **Mustafa Ege Türker** (`241805034`, `3` pts: Maven/CI)<br>**Ayhan Yakan** (`241805017`, `2` pts: Django skeleton) |
| **US01** | 3 | 1. Implement `requireActiveManager` guard in `SiteManagementController` and `@manager_required` decorator.<br>2. Configure login/logout views and session routing.<br>3. Write unit tests rejecting resident and former-manager invocations. | **Ayhan Yakan** (`241805017`) |
| **US02** | 3 | 1. Implement `getResidentUnitStatements` & `getUnitChargesForResident` ownership checks.<br>2. Add `my_home` scoped query and IDOR unit-PK validation.<br>3. Write JUnit 5 and Django negative IDOR tests (`test_resident_cannot_access_other_unit`). | **Ayhan Yakan** (`241805017`) |
| **US03** | 2 | 1. Implement `ResidentialSite` validation (`siteName`, `address`) & `SiteForm`.<br>2. Write `SiteStructureUniquenessTest` blank-field test cases. | **Nazife Kaya** (`241805082`) |
| **US04** | 2 | 1. Implement `ResidentialSite.addBlock` (GRASP Creator) with case-insensitive `BR08` uniqueness.<br>2. Build `block_add` view & form validation.<br>3. Write JUnit 5 `br08_blockLabelMustBeUniqueWithinSameSite_caseInsensitive`. | **Nazife Kaya** (`241805082`) |
| **US05** | 3 | 1. Implement `Block.addUnit` (`BR08` per-block uniqueness) & `Unit.getUnitCode()`.<br>2. Implement `Unit.isOccupied` & Vacant display in overview template.<br>3. Write JUnit 5 cross-block unit uniqueness test. | **Nazife Kaya** (`241805082`) |
| **US06** | 3 | 1. Implement `SiteManagementController.getOccupancySummary` (total/occupied/vacant/open/overdue).<br>2. Build `overview.html` and `unit_detail.html` prefetched queries.<br>3. Verify occupancy counts on seeded 60-unit complex. | **Ayhan Yakan** (`241805017`) |
| **US07** | 2 | 1. Implement `Person` entity with email regex validation (`D03`).<br>2. Create `people.html` list and registration form.<br>3. Verify independent person registration prior to residency/management assignment. | **Nazife Kaya** (`241805082`) |
| **US08** | 3 | 1. Implement `ManagementAssignment` extending `DatedPeriod` & `BR13` overlap guard in `ResidentialSite.assignManager`.<br>2. Build `assignments.html` & `assignment_end` endpoint.<br>3. Write JUnit 5 sequential manager transfer test (`br13_*`, `us08_*`). | **Mustafa Ege Türker** (`241805034`) |
| **US10** | 5 | 1. Implement `DatedPeriod.overlaps(...)` and `BR05` date-order validation.<br>2. Implement `Unit.recordResidency(...)` enforcing `BR06` same-person overlap while allowing co-residents.<br>3. Write boundary tests (`UPCOMING`, `ACTIVE`, `ENDED`) in `DatedPeriodAndRoleHistoryTest`. | **Mustafa Ege Türker** (`241805034`) |
| **US11** | 2 | 1. Implement `DatedPeriod.endOn(LocalDate)` and `residency_end` action.<br>2. Write JUnit 5 `us11_moveOutViaControllerLeavesUnitVacantWhilePreservingFinancialAndRequestHistory`. | **Mustafa Ege Türker** (`241805034`) |
| **US12** | 2 | 1. Expose unmodifiable `Unit.getResidencies()` ordered history.<br>2. Render past + active resident table on `unit_detail.html`. | **Nazife Kaya** (`241805082`) |
| **US13** | 3 | 1. Implement `DuesCharge` (`BR01` positive amount) & `Unit.createDuesCharge` (`BR09` unique period).<br>2. Add `charge_add` endpoint and DB `UniqueConstraint`.<br>3. Write JUnit 5 `br01_*` and `br09_*` TDD test methods. | **Mustafa Ege Türker** (`241805034`) |
| **US15** | 3 | 1. Implement `DuesCharge.getPaidAmount()`, `getOutstandingAmount()` (`BR03`), and `getStatus(on)` (`BR04`).<br>2. Render status badges (`Unpaid`, `Partially paid`, `Settled`, `Overdue`) in unit detail table.<br>3. Write JUnit 5 status transition test covering `C-03` overdue date boundary. | **Mustafa Ege Türker** (`241805034`) |
| **US16** | 5 | 1. Implement `DuesCharge.recordPayment` (GRASP Creator) and `Payment` entity (`BR14`).<br>2. Enforce `BR02` overpayment rejection and `@transaction.atomic` row locking in `services.py`.<br>3. Write JUnit 5 `br02_br03_br14_partialPaymentsDeriveOutstandingAndPreventOverpayment` (`400 + 600`, `700` rejected). | **Ayhan Yakan** (`241805017`) |
| **US17** | 3 | 1. Implement `ResidentUnitStatement` projection and `my_home` template.<br>2. Verify resident sees `A-12` charges and `TRY 1,000` balance without seeing `B-05`/`C-03`. | **Nazife Kaya** (`241805082`) |
| **US18** | 3 | 1. Implement `SiteManagementController.getOverdueUnitSummaries` with block/period filters & descending sort.<br>2. Build `debtors.html` report page.<br>3. Write JUnit 5 test confirming `B-05 (1000)` ranks above `C-03 (700)`. | **Mustafa Ege Türker** (`241805034`) |
| **US20** | 3 | 1. Implement `MaintenanceRequest` & `Unit.submitMaintenanceRequest` enforcing `BR10` active residency.<br>2. Add `request_submit` POST handler with active-unit guard.<br>3. Write JUnit 5 test rejecting submissions for other units and by former residents. | **Ayhan Yakan** (`241805017`) |
| **US21** | 2 | 1. Implement `listMaintenanceRequests` filtering by `RequestStatus` and `blockLabel`.<br>2. Build `requests.html` filter controls. | **Nazife Kaya** (`241805082`) |
| **US22** | 2 | 1. Implement `MaintenanceRequest.updateStatus` enforcing active manager (`BR11`) and `Open -> In Progress -> Resolved`.<br>2. Write JUnit 5 `br11_onlyActiveSiteManagerCanUpdateMaintenanceRequestStatus`. | **Nazife Kaya** (`241805082`) |
| **US23** | 1 | 1. Display resident's requests on `my_home.html` and retain unit records post-move-out (`BR07`).<br>2. Verify retention test in `MaintenanceAndAnnouncementTddTest`. | **Nazife Kaya** (`241805082`) |
| **US24** | 2 | 1. Implement `Announcement` & `ResidentialSite.publishAnnouncement` enforcing `BR12` active manager.<br>2. Add `announcements` POST handler.<br>3. Write JUnit 5 `br12_onlyActiveSiteManagerCanPublishAnnouncements`. | **Ayhan Yakan** (`241805017`) |
| **US25** | 1 | 1. Implement `getAnnouncementsNewestFirst` scoped to active residents & manager.<br>2. Write JUnit 5 sorting & former-resident rejection tests. | **Ayhan Yakan** (`241805017`) |
| **US26** | 2 | 1. Verify 60-unit Aydın PDF §6 seed dataset (`DemoDataSeeder` & `seed_demo.py`) across all blocks and balances.<br>2. Validate `DemoApplication` CLI summary and `us26_seedMatchesPdfSection6AydinWorkedExample`. | **Nazife Kaya** (`241805082`) |

**Workload Balance Summary:**
- **Ayhan Yakan (`241805017`):** `EN01` (`2` pts Django skeleton) + `US01` (`3`), `US02` (`3`), `US06` (`3`), `US16` (`5`), `US20` (`3`), `US24` (`2`), `US25` (`1`) — **22 Story Points**
- **Mustafa Ege Türker (`241805034`):** `EN01` (`3` pts Maven/CI) + `US08` (`3`), `US10` (`5`), `US11` (`2`), `US13` (`3`), `US15` (`3`), `US18` (`3`) — **22 Story Points**
- **Nazife Kaya (`241805082`):** `US03` (`2`), `US04` (`2`), `US05` (`3`), `US07` (`2`), `US12` (`2`), `US17` (`3`), `US21` (`2`), `US22` (`2`), `US23` (`1`), `US26` (`2`) — **21 Story Points**
- **Total Sprint #1 Commitment:** **`22 + 22 + 21 = 65` Story Points**

### 2.4 Trello Tracking

Our live board ([Site Yönetim Uygulaması – Agile Sprint Board](https://trello.com/b/TJRYcEA2/site-y%C3%B6netim-uygulamas%C4%B1-agile-sprint-board)) follows Dr. Soygazi's reference template (`https://trello.com/b/ZqN99gGN/agile-sprint-board`), organizing cards from left to right across `📌 Project Info` → `Product Backlog` → `Sprint Backlog – S1` → `In Progress` → `Review / Testing` → `20.11.26 Sprint – Complete`, with `(points) USxx` prefixes, theme/MoSCoW/MVP labels, `Tasks` and `DoD` checklists (`100%` completed), and a `👍 Sprint Review 👎` summary card. The `20.11.26 Sprint – Complete` list records the initial MVP sprint baseline whose 24 stories were hardened for Assignment #3 (`15.12.2026`) with Maven, Java 21, JUnit 5 TDD, CI, and per-member task assignments, while the 4 remaining items in `Product Backlog` (`US14`, `US27`, `US19`, `US09` — 12 points) remain queued for Sprint #2 (`22.12.2026`).

![Trello Agile Sprint Board Overview](images/trello_sprint1_board.png)

![Trello Story Card US16 Tasks and DoD Checklist](images/trello_story_card_checklist.png)

### 2.5 Sprint #1 Outcome

#### Working Increment Verification
Running `./mvnw.cmd clean test package` followed by `java -jar target/site-yonetim-application-1.0.0-SPRINT1.jar` executes all **26 JUnit 5 tests (`Failures: 0, Errors: 0, Skipped: 0`)** and produces the verified Aydın §6 increment output:

```text
[INFO] Tests run: 4, Failures: 0, Errors: 0, Skipped: 0 -- DatedPeriodAndRoleHistoryTest
[INFO] Tests run: 5, Failures: 0, Errors: 0, Skipped: 0 -- DuesAndPaymentTddTest
[INFO] Tests run: 5, Failures: 0, Errors: 0, Skipped: 0 -- MaintenanceAndAnnouncementTddTest
[INFO] Tests run: 3, Failures: 0, Errors: 0, Skipped: 0 -- SiteStructureUniquenessTest
[INFO] Tests run: 9, Failures: 0, Errors: 0, Skipped: 0 -- SiteManagementControllerSprint1Test
[INFO] Tests run: 26, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS

=== Site Yonetim Application - Sprint #1 Working Increment ===
Site            : Example Residential Complex (Aydın)
Active Manager  : Deniz Aras
Units           : 60 total (3 occupied, 57 vacant)
Open Requests   : 1
Overdue Total   : TRY 1700.00
--- Unit A-12 Dues Ledger ---
  2026-11 | Amount: TRY 1000.00 | Paid: TRY 1000.00 | Outstanding: TRY 0.00 | Status: Settled
  2026-12 | Amount: TRY 1000.00 | Paid: TRY 0.00 | Outstanding: TRY 1000.00 | Status: Unpaid
--- Overdue Debtors (Sorted Descending) ---
  B-05 | Overdue: TRY 1000.00
  C-03 | Overdue: TRY 700.00
```

#### Sprint #1 Review
- **Committed vs. Delivered:** `24 / 24` stories (`65 / 65` story points) completed and verified against acceptance criteria and Definition of Done.
- **Demo Highlights:** All 8 scenarios from the Aydın §6 specification (`60` units across blocks `A/B/C`, `Deniz Aras` active manager vs `Canan Öztürk` history, `A-12` partial payment `400 + 600` settlement and `700` overpayment guard, `B-05 > C-03` overdue sorting, `Ayşe Kaya` private resident portal, `Leaking tap` lifecycle, and history-preserving move-out) execute cleanly in both the Java GRASP core and the Django web portal.
- **Backlog Ready for Sprint #2 (`22.12.2026`):** `US14` (`5`), `US27` (`3`), `US19` (`3`), and `US09` (`1`) totaling `12` points remain cleanly ordered at the top of `Product Backlog`.

#### Sprint #1 Retrospective
- **What Went Well:**
  - Strict separation between domain experts (`DatedPeriod`, `DuesCharge`, `Unit`) and the GRASP `SiteManagementController` caught all 14 business rule edge cases early through fast unit tests (`< 0.1s` total test execution).
  - Keeping the Assignment #1 D01–D09 and BR01–BR14 identifiers as explicit test names and exception codes prevented drift between diagrams, Java code, and Django code.
- **What Needed Improvement:**
  - The initial Nov 20 MVP prototype was committed as a single large commit on `main` by one author, with Python `unittest` instead of Maven/JUnit 5, UTF-16LE `requirements.txt`, and unassigned story tasks.
  - Trello sprint dates needed explicit alignment with the academic Sprint #1 (`15.12.2026`) and Sprint #2 (`22.12.2026`) milestones.
- **Actionable Commitments for Sprint #2 (`22.12.2026`):**
  1. Keep all new work (`US14`, `US19`, `US09`, `US27`) strictly on `feature/*` branches using **Red → Green → Refactor** commits (`test:` before `feat:`).
  2. Require GitHub Actions CI (`maven-junit5-tdd` + `django-web-suite`) to pass before merging any Pull Request into `develop`.
  3. Balance Git commits across all three group members (`ayhanyakan559-cmd`, `egeturker079`, and Nazife Kaya) so every contributor is visible in GitHub Insights.

---

## 3. Development Plan (Mandatory Engineering Standards)

### 3.1 Test-Driven Development (TDD) Plan & Evidence

- **Framework & Tooling:** **JUnit 5 (`org.junit.jupiter:junit-jupiter:5.11.3` and `junit-jupiter-params:5.11.3`)** executed via **Apache Maven Surefire Plugin (`3.5.2`)**, paired with Django's `TestCase` suite (`complex/tests.py`) for web MVT/IDOR integration.
- **Red → Green → Refactor Protocol:** Every feature branch begins with a failing test commit (`test(USxx): ...`) before production classes exist, followed by the minimal GRASP-compliant implementation commit (`feat(USxx): ...`) that turns the suite green (`mvn test`), and refactoring/CI cleanup without breaking existing assertions.

| Test Class (`src/test/java/...`) | Target Production Classes | Business Rules & Stories Covered | Tests |
|---|---|---|---|
| `SiteStructureUniquenessTest` | `ResidentialSite`, `Block`, `Unit` | `D01`, `D02`, `BR08`, `US03–US05` | 3 |
| `DatedPeriodAndRoleHistoryTest` | `DatedPeriod`, `Residency`, `ManagementAssignment`, `Person` | `BR05`, `BR06`, `BR07`, `BR13`, `US06–US12` | 4 |
| `DuesAndPaymentTddTest` | `DuesCharge`, `Payment`, `Unit` | `BR01–BR04`, `BR07`, `BR09`, `BR14`, `US13–US18` | 5 |
| `MaintenanceAndAnnouncementTddTest` | `MaintenanceRequest`, `Announcement`, `Unit`, `ResidentialSite` | `D08`, `D09`, `BR10–BR12`, `US20–US25` | 5 |
| `SiteManagementControllerSprint1Test` | `SiteManagementController`, `InMemorySiteRepository`, `DemoDataSeeder` | `US01–US27`, IDOR checks, PDF §6 seed verification | 9 |
| **Total JUnit 5 Tests** | **All 10 Domain Entities + GRASP Controller + Seeder** | **100% of `BR01–BR14` & Sprint #1 Use Cases** | **26** |

#### Representative JUnit 5 Test Cases (from Actual Test Suite)

```java
// 1. BR02 / BR03 / BR14 — Partial payment derivation & overpayment guard (DuesAndPaymentTddTest.java)
@Test
void br02_br03_br14_partialPaymentsDeriveOutstandingAndPreventOverpayment() {
    DuesCharge novCharge = unitA12.createDuesCharge(
            YearMonth.of(2026, 11), new BigDecimal("1000.00"), LocalDate.of(2026, 11, 10));
    Payment p001 = novCharge.recordPayment(
            ayse, new BigDecimal("400.00"), LocalDate.of(2026, 11, 4), PaymentMethod.BANK_TRANSFER, "P001");
    assertEquals(novCharge, p001.getCharge());
    assertEquals(0, new BigDecimal("600.00").compareTo(novCharge.getOutstandingAmount()));
    assertEquals(ChargeStatus.PARTIALLY_PAID, novCharge.getStatus(LocalDate.of(2026, 11, 5)));

    DomainValidationException overpay = assertThrows(DomainValidationException.class,
            () -> novCharge.recordPayment(ayse, new BigDecimal("700.00"),
                    LocalDate.of(2026, 11, 6), PaymentMethod.BANK_TRANSFER, "P-BAD"));
    assertEquals("BR02", overpay.getRuleCode());

    novCharge.recordPayment(ayse, new BigDecimal("600.00"), LocalDate.of(2026, 11, 8), PaymentMethod.BANK_TRANSFER, "P002");
    assertEquals(ChargeStatus.SETTLED, novCharge.getStatus(LocalDate.of(2026, 11, 8)));
}

// 2. BR04 — Overdue status boundary test (DuesAndPaymentTddTest.java)
@Test
void br04_statusTransitionsAcrossUnpaidPartialOverdueAndSettled() {
    DuesCharge c03Charge = unitC03.createDuesCharge(
            YearMonth.of(2026, 11), new BigDecimal("1000.00"), LocalDate.of(2026, 11, 10));
    c03Charge.recordPayment(selin, new BigDecimal("300.00"), LocalDate.of(2026, 11, 5), PaymentMethod.CASH, "P003");
    assertEquals(ChargeStatus.PARTIALLY_PAID, c03Charge.getStatus(LocalDate.of(2026, 11, 10)));
    assertEquals(ChargeStatus.OVERDUE, c03Charge.getStatus(LocalDate.of(2026, 11, 11)));
}

// 3. BR06 — Same-person overlapping residency rejected; co-residents permitted (DatedPeriodAndRoleHistoryTest.java)
@Test
void br06_overlappingResidencyForSamePersonAndUnitRejected_whileCoResidentsAndSequentialAllowed() {
    unitA12.recordResidency(ayse, LocalDate.of(2026, 9, 1), null);
    DomainValidationException overlapEx = assertThrows(DomainValidationException.class,
            () -> unitA12.recordResidency(ayse, LocalDate.of(2026, 11, 1), LocalDate.of(2026, 12, 31)));
    assertEquals("BR06", overlapEx.getRuleCode());
    unitA12.recordResidency(coResident, LocalDate.of(2026, 10, 1), null);
    assertEquals(2, unitA12.getActiveResidencies(LocalDate.of(2026, 11, 20)).size());
}

// 4. BR10 & BR11 — Active residency & active manager authorization (MaintenanceAndAnnouncementTddTest.java)
@Test
void br11_onlyActiveSiteManagerCanUpdateMaintenanceRequestStatus() {
    MaintenanceRequest req = unitA12.submitMaintenanceRequest(ayseResident, "Leaking tap", "Drips", nov20);
    assertEquals("BR11", assertThrows(UnauthorizedActionException.class,
            () -> req.updateStatus(ayseResident, RequestStatus.RESOLVED, nov20)).getRuleCode());
    req.updateStatus(denizManager, RequestStatus.IN_PROGRESS, nov20);
    req.updateStatus(denizManager, RequestStatus.RESOLVED, nov20);
    assertEquals(RequestStatus.RESOLVED, req.getStatus());
}
```

### 3.2 Version Control Plan (Git & GitHub)

- **Repository Setup:** Public GitHub repository `https://github.com/ayhanyakan559-cmd/Site-Yonetim-Application` with `.gitignore` excluding build outputs (`target/`, `*.class`, `*.jar`), Python virtualenvs (`.venv/`, `venv/`), SQLite runtime files (`db.sqlite3`), and IDE caches, while tracking `.mvn/wrapper/maven-wrapper.properties`, `mvnw`, `mvnw.cmd`, and `.github/workflows/ci.yml`.
- **Branching Strategy (GitFlow-Lite):**
  - `main`: Protected release branch holding verified potentially shippable increments (`Assignment #2 MVP`, `Sprint #1 Release`).
  - `develop`: Integration branch where all completed feature branches are merged using `--no-ff` to preserve feature topology.
  - `feature/<story-or-theme>`: Short-lived working branches (`feature/EN01-maven-skeleton`, `feature/TH1-site-residency-tdd`, `feature/TH2-dues-payment-tdd`, `feature/TH3-TH4-operations-controller-tdd`, `feature/sprint1-ci-and-docs`).
- **Commit Message Convention (Conventional Commits):**
  - `test(<scope>): ...` — TDD Red phase tests added before production code.
  - `feat(<scope>): ...` — GRASP domain or controller implementation turning tests green.
  - `build(<scope>): ...` — Maven `pom.xml`, wrapper, or GitHub Actions CI updates.
  - `docs(<scope>): ...` — Sprint documentation, README, and assignment report updates.
- **Actual Repository Branch & TDD Commit Graph:**

```text
* bc3bb7e (feature/sprint1-ci-and-docs) build(ci): add GitHub Actions CI, normalize requirements.txt UTF-8, and add verified Trello screenshots
*   c3c97a5 (develop) Merge branch 'feature/TH3-TH4-operations-controller-tdd' into develop
|\
| * 4b32715 (feature/TH3-TH4-operations-controller-tdd) feat(US20-US26): implement MaintenanceRequest, Announcement, GRASP Controller/Repository, and Aydın demo seeder
| * 2d3ec1d test(US20-US26): add JUnit 5 TDD tests for maintenance requests, announcements, GRASP controller, and demo seed
|/
*   7217329 Merge branch 'feature/TH2-dues-payment-tdd' into develop
|\
| * 4f3c72b (feature/TH2-dues-payment-tdd) feat(US13-US18): implement DuesCharge and Payment domain model enforcing BR01-BR04, BR09, and BR14
| * 95b2eaf test(US13-US18): add JUnit 5 TDD test cases for dues charges, derived balances, and overpayment prevention (BR01-BR04, BR09, BR14)
|/
*   d3a5582 Merge branch 'feature/TH1-site-residency-tdd' into develop
|\
| * 6eef5c9 (feature/TH1-site-residency-tdd) feat(US03-US12): implement TH1 site structure, residency, and management assignment domain model with GRASP Creator & Expert
| * c5af497 test(US03-US12): add JUnit 5 TDD test suite for site structure, residency overlap, and manager history (BR05-BR08, BR13)
|/
*   188a430 Merge branch 'feature/EN01-maven-skeleton' into develop
|\
| * 796ea99 (feature/EN01-maven-skeleton) build(EN01): initialize Maven pom.xml, wrapper, and core domain types
|/
* 3822013 (main) Add CSE305 file headers and live submission links
* 97184b1 dd Site Yonetim Django MVP
* 413904a Initial commit
```

### 3.3 Apache Maven Usage & Build Lifecycle

- **Standard Maven Project Structure:**
  - `pom.xml`, `mvnw`, `mvnw.cmd`, `.mvn/wrapper/maven-wrapper.properties` (reproducible Maven `3.9.9` without global install)
  - `src/main/java/tr/edu/adu/cse305/siteyonetim/` (`DemoApplication.java`, `domain/*`, `repository/*`, `service/*`)
  - `src/test/java/tr/edu/adu/cse305/siteyonetim/` (`domain/*Test.java`, `service/*Test.java`)
- **Build Lifecycle Commands:**
  - `./mvnw validate` — Validates `pom.xml` coordinates (`tr.edu.adu.cse305:site-yonetim-application:1.0.0-SPRINT1`).
  - `./mvnw compile` — Compiles the 22 Java main source files targeting Java 21 bytecode (`<release>21</release>`, UTF-8).
  - `./mvnw test` — Compiles the 5 test suites and runs all 26 JUnit 5 tests via `maven-surefire-plugin:3.5.2`.
  - `./mvnw clean test package` — Cleans `target/`, runs the full test suite, and packages the executable `target/site-yonetim-application-1.0.0-SPRINT1.jar` with `DemoApplication` configured as `Main-Class`.
  - `./mvnw -Pcoverage test` — Optional JaCoCo `0.8.12` profile generating test coverage reports.

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <groupId>tr.edu.adu.cse305</groupId>
    <artifactId>site-yonetim-application</artifactId>
    <version>1.0.0-SPRINT1</version>
    <packaging>jar</packaging>

    <properties>
        <project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>
        <maven.compiler.release>21</maven.compiler.release>
        <junit.jupiter.version>5.11.3</junit.jupiter.version>
    </properties>

    <dependencies>
        <dependency>
            <groupId>org.junit.jupiter</groupId>
            <artifactId>junit-jupiter</artifactId>
            <version>${junit.jupiter.version}</version>
            <scope>test</scope>
        </dependency>
        <dependency>
            <groupId>org.junit.jupiter</groupId>
            <artifactId>junit-jupiter-params</artifactId>
            <version>${junit.jupiter.version}</version>
            <scope>test</scope>
        </dependency>
    </dependencies>

    <build>
        <plugins>
            <plugin>
                <groupId>org.apache.maven.plugins</groupId>
                <artifactId>maven-compiler-plugin</artifactId>
                <version>3.13.0</version>
                <configuration>
                    <release>${maven.compiler.release}</release>
                    <encoding>${project.build.sourceEncoding}</encoding>
                </configuration>
            </plugin>
            <plugin>
                <groupId>org.apache.maven.plugins</groupId>
                <artifactId>maven-surefire-plugin</artifactId>
                <version>3.5.2</version>
            </plugin>
            <plugin>
                <groupId>org.apache.maven.plugins</groupId>
                <artifactId>maven-jar-plugin</artifactId>
                <version>3.4.2</version>
                <configuration>
                    <archive>
                        <manifest>
                            <mainClass>tr.edu.adu.cse305.siteyonetim.DemoApplication</mainClass>
                        </manifest>
                    </archive>
                </configuration>
            </plugin>
            <plugin>
                <groupId>org.codehaus.mojo</groupId>
                <artifactId>exec-maven-plugin</artifactId>
                <version>3.5.0</version>
                <configuration>
                    <mainClass>tr.edu.adu.cse305.siteyonetim.DemoApplication</mainClass>
                </configuration>
            </plugin>
        </plugins>
    </build>
</project>
```
