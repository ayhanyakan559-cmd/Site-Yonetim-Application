/*
Name(s) Surname(s) : Ayhan Yakan, Mustafa Ege Türker, Nazife Kaya
Student No(s)#     : 241805017, 241805034, 241805082
General Comments   : JUnit 5 TDD integration tests for GRASP Controller/Repository use cases and the Aydın PDF §6 seed dataset (US01-US26).
*/
package tr.edu.adu.cse305.siteyonetim.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import tr.edu.adu.cse305.siteyonetim.domain.Announcement;
import tr.edu.adu.cse305.siteyonetim.domain.ChargeStatus;
import tr.edu.adu.cse305.siteyonetim.domain.DomainValidationException;
import tr.edu.adu.cse305.siteyonetim.domain.DuesCharge;
import tr.edu.adu.cse305.siteyonetim.domain.MaintenanceRequest;
import tr.edu.adu.cse305.siteyonetim.domain.PaymentMethod;
import tr.edu.adu.cse305.siteyonetim.domain.Person;
import tr.edu.adu.cse305.siteyonetim.domain.RequestStatus;
import tr.edu.adu.cse305.siteyonetim.domain.ResidentialSite;
import tr.edu.adu.cse305.siteyonetim.domain.UnauthorizedActionException;
import tr.edu.adu.cse305.siteyonetim.domain.Unit;
import tr.edu.adu.cse305.siteyonetim.repository.InMemorySiteRepository;
import tr.edu.adu.cse305.siteyonetim.repository.SiteRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SiteManagementControllerSprint1Test {

    private SiteRepository repository;
    private SiteManagementController controller;
    private ResidentialSite site;
    private LocalDate nov20;

    @BeforeEach
    void setUp() {
        repository = new InMemorySiteRepository();
        controller = new SiteManagementController(repository);
        site = new DemoDataSeeder().seedAydinComplex(controller);
        nov20 = DemoDataSeeder.DEMO_REFERENCE_DATE;
    }

    @Test
    void us26_seedMatchesPdfSection6AydinWorkedExample() {
        assertEquals("Example Residential Complex", site.getSiteName());
        assertEquals(3, site.getBlocks().size());

        SiteManagementController.OccupancySummary summary = controller.getOccupancySummary(
                repository.findPersonByFullName("Deniz Aras").orElseThrow(),
                site,
                nov20
        );
        assertEquals(60, summary.totalUnits());
        assertEquals(3, summary.occupiedUnits());
        assertEquals(57, summary.vacantUnits());
        assertEquals(1, summary.openRequestsCount());
        assertEquals(0, new BigDecimal("1700.00").compareTo(summary.overdueTotal()));
    }

    @Test
    void us18_overdueDebtorsSortedLargestFirstAndFilterableByBlockAndPeriod() {
        Person deniz = repository.findPersonByFullName("Deniz Aras").orElseThrow();

        List<SiteManagementController.OverdueUnitSummary> allOverdue = controller.getOverdueUnitSummaries(
                deniz, site, null, null, nov20
        );
        assertEquals(2, allOverdue.size());
        assertEquals("B-05", allOverdue.get(0).unit().getUnitCode());
        assertEquals(0, new BigDecimal("1000.00").compareTo(allOverdue.get(0).totalOverdue()));
        assertEquals("C-03", allOverdue.get(1).unit().getUnitCode());
        assertEquals(0, new BigDecimal("700.00").compareTo(allOverdue.get(1).totalOverdue()));

        List<SiteManagementController.OverdueUnitSummary> blockCOnly = controller.getOverdueUnitSummaries(
                deniz, site, "C", YearMonth.of(2026, 11), nov20
        );
        assertEquals(1, blockCOnly.size());
        assertEquals("C-03", blockCOnly.get(0).unit().getUnitCode());
    }

    @Test
    void us02_us17_residentSeesOnlyOwnActiveUnitStatementAndCannotAccessOtherUnits() {
        Person ayse = repository.findPersonByFullName("Ayşe Kaya").orElseThrow();
        Person kemal = repository.findPersonByFullName("Kemal Aydın").orElseThrow();
        Unit unitB05 = site.findBlock("B").orElseThrow().findUnit(5).orElseThrow();

        List<SiteManagementController.ResidentUnitStatement> statements = controller.getResidentUnitStatements(ayse, nov20);
        assertEquals(1, statements.size());
        assertEquals("A-12", statements.get(0).unit().getUnitCode());
        assertEquals(0, new BigDecimal("1000.00").compareTo(statements.get(0).totalOutstanding()));

        // IDOR check: Ayşe cannot read B-05 unit charges
        assertThrows(
                UnauthorizedActionException.class,
                () -> controller.getUnitChargesForResident(ayse, unitB05, nov20)
        );

        // Former resident Kemal has no active residency on Nov 20
        assertThrows(
                UnauthorizedActionException.class,
                () -> controller.getResidentUnitStatements(kemal, nov20)
        );
    }

    @Test
    void us01_managerOperationsRejectNonManagerActors() {
        Person ayse = repository.findPersonByFullName("Ayşe Kaya").orElseThrow();
        Person deniz = repository.findPersonByFullName("Deniz Aras").orElseThrow();
        Unit unitA12 = site.findBlock("A").orElseThrow().findUnit(12).orElseThrow();

        assertThrows(
                UnauthorizedActionException.class,
                () -> controller.getOccupancySummary(ayse, site, nov20)
        );
        assertThrows(
                UnauthorizedActionException.class,
                () -> controller.createDuesCharge(ayse, unitA12, YearMonth.of(2027, 1), new BigDecimal("1000.00"), LocalDate.of(2027, 1, 10), nov20)
        );
        assertThrows(
                UnauthorizedActionException.class,
                () -> controller.addBlock(ayse, site, "D", nov20)
        );

        // Active manager succeeds
        DuesCharge jan2027 = controller.createDuesCharge(
                deniz, unitA12, YearMonth.of(2027, 1), new BigDecimal("1100.00"), LocalDate.of(2027, 1, 10), nov20
        );
        assertEquals(ChargeStatus.UNPAID, jan2027.getStatus(nov20));
    }

    @Test
    void us16_endToEndPartialPaymentAndOverpaymentWorkflowViaController() {
        Person deniz = repository.findPersonByFullName("Deniz Aras").orElseThrow();
        Person ayse = repository.findPersonByFullName("Ayşe Kaya").orElseThrow();
        Unit unitA12 = site.findBlock("A").orElseThrow().findUnit(12).orElseThrow();

        DuesCharge decCharge = unitA12.getDuesCharges().stream()
                .filter(c -> c.getBillingPeriod().equals(YearMonth.of(2026, 12)))
                .findFirst()
                .orElseThrow();

        controller.recordPayment(deniz, decCharge, ayse, new BigDecimal("400.00"), nov20, PaymentMethod.BANK_TRANSFER, "P004", nov20);
        assertEquals(ChargeStatus.PARTIALLY_PAID, decCharge.getStatus(nov20));
        assertEquals(0, new BigDecimal("600.00").compareTo(decCharge.getOutstandingAmount()));

        assertThrows(
                DomainValidationException.class,
                () -> controller.recordPayment(deniz, decCharge, ayse, new BigDecimal("700.00"), nov20, PaymentMethod.CASH, "P-BAD", nov20)
        );

        controller.recordPayment(deniz, decCharge, ayse, new BigDecimal("600.00"), nov20, PaymentMethod.BANK_TRANSFER, "P005", nov20);
        assertEquals(ChargeStatus.SETTLED, decCharge.getStatus(nov20));
    }

    @Test
    void us21_us22_us24_us25_maintenanceFilteringAndAnnouncementsNewestFirst() {
        Person deniz = repository.findPersonByFullName("Deniz Aras").orElseThrow();
        Person ayse = repository.findPersonByFullName("Ayşe Kaya").orElseThrow();
        Person kemal = repository.findPersonByFullName("Kemal Aydın").orElseThrow();

        List<MaintenanceRequest> openInA = controller.listMaintenanceRequests(deniz, site, RequestStatus.OPEN, "A", nov20);
        assertEquals(1, openInA.size());

        controller.updateMaintenanceRequestStatus(deniz, openInA.get(0), RequestStatus.IN_PROGRESS, nov20);
        assertTrue(controller.listMaintenanceRequests(deniz, site, RequestStatus.OPEN, "A", nov20).isEmpty());
        assertEquals(1, controller.listMaintenanceRequests(deniz, site, RequestStatus.IN_PROGRESS, "A", nov20).size());

        controller.publishAnnouncement(deniz, site, "Elevator Inspection", "Scheduled check on 22 Nov.", nov20);
        List<Announcement> feed = controller.getAnnouncementsNewestFirst(ayse, site, nov20);
        assertEquals(2, feed.size());
        assertEquals("Elevator Inspection", feed.get(0).getTitle());
        assertEquals("Water Maintenance", feed.get(1).getTitle());

        // Former resident cannot read resident-scoped announcements
        assertThrows(
                UnauthorizedActionException.class,
                () -> controller.getAnnouncementsNewestFirst(kemal, site, nov20)
        );
    }

    @Test
    void us11_moveOutViaControllerLeavesUnitVacantWhilePreservingFinancialAndRequestHistory() {
        Person deniz = repository.findPersonByFullName("Deniz Aras").orElseThrow();
        Unit unitA12 = site.findBlock("A").orElseThrow().findUnit(12).orElseThrow();
        var activeResidency = unitA12.getActiveResidencies(nov20).get(0);

        controller.endResidency(deniz, activeResidency, LocalDate.of(2026, 11, 19), nov20);

        assertFalse(unitA12.isOccupied(nov20));
        assertEquals(2, unitA12.getDuesCharges().size());
        assertEquals(1, unitA12.getMaintenanceRequests().size());
        assertEquals(2, unitA12.getResidencies().size());
    }

    @Test
    void us27_repositoryStoresAndQueriesSitesAndPeopleCleanly() {
        assertTrue(repository.findSiteByName("example residential complex").isPresent());
        assertEquals(1, repository.findAllSites().size());
        assertEquals(6, repository.findAllPeople().size());
        assertTrue(repository.findPersonByFullName("selin yılmaz").isPresent());
    }

    @Test
    void us08_controllerEnforcesSingleActiveManagerAndAllowsSequentialTransfer() {
        Person deniz = repository.findPersonByFullName("Deniz Aras").orElseThrow();
        Person ayse = repository.findPersonByFullName("Ayşe Kaya").orElseThrow();
        var active = site.getActiveAssignment(nov20).orElseThrow();

        assertThrows(
                DomainValidationException.class,
                () -> controller.assignManager(site, ayse, LocalDate.of(2026, 12, 1), null)
        );

        controller.endManagementAssignment(deniz, active, LocalDate.of(2026, 11, 30), nov20);
        controller.assignManager(site, ayse, LocalDate.of(2026, 12, 1), null);

        assertEquals(ayse, site.getActiveManager(LocalDate.of(2026, 12, 5)).orElseThrow());
        assertEquals(3, site.getManagementAssignments().size());
    }
}
