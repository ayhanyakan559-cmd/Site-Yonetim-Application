/*
Name(s) Surname(s) : Ayhan Yakan, Mustafa Ege Türker, Nazife Kaya
Student No(s)#     : 241805017, 241805034, 241805082
General Comments   : JUnit 5 TDD tests verifying maintenance request residency bounds, manager-only status transitions, and announcement publishing authorization (US20-US25, BR10-BR12).
*/
package tr.edu.adu.cse305.siteyonetim.domain;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class MaintenanceAndAnnouncementTddTest {

    private ResidentialSite site;
    private Unit unitA12;
    private Unit unitB05;
    private Person denizManager;
    private Person cananFormerManager;
    private Person ayseResident;
    private Person kemalFormerResident;

    @BeforeEach
    void setUp() {
        site = new ResidentialSite("Example Residential Complex", "Aydın");
        unitA12 = site.addBlock("A").addUnit(12, 3);
        unitB05 = site.addBlock("B").addUnit(5, 2);

        cananFormerManager = new Person("Canan Öztürk", "+90 555 000 0004", "canan@example.com");
        denizManager = new Person("Deniz Aras", "+90 555 000 0000", "deniz@example.com");
        kemalFormerResident = new Person("Kemal Aydın", "+90 555 000 0002", "kemal@example.com");
        ayseResident = new Person("Ayşe Kaya", "+90 555 000 0001", "ayse@example.com");

        site.assignManager(cananFormerManager, LocalDate.of(2025, 1, 1), LocalDate.of(2025, 12, 31));
        site.assignManager(denizManager, LocalDate.of(2026, 1, 1), null);
        unitA12.recordResidency(kemalFormerResident, LocalDate.of(2025, 1, 1), LocalDate.of(2026, 8, 31));
        unitA12.recordResidency(ayseResident, LocalDate.of(2026, 9, 1), null);
    }

    @Test
    void br10_maintenanceRequestRequiresActiveResidencyInTargetUnit() {
        LocalDate nov20 = LocalDate.of(2026, 11, 20);

        // Active resident in A-12 succeeds and starts in OPEN state
        MaintenanceRequest req = unitA12.submitMaintenanceRequest(
                ayseResident,
                "Leaking tap",
                "Kitchen sink tap drips continuously.",
                nov20
        );
        assertEquals(RequestStatus.OPEN, req.getStatus());
        assertEquals(ayseResident, req.getSubmittedBy());

        // Active resident in A-12 cannot submit for B-05 (IDOR / BR10 boundary)
        UnauthorizedActionException wrongUnit = assertThrows(
                UnauthorizedActionException.class,
                () -> unitB05.submitMaintenanceRequest(ayseResident, "Hall light", "Bulb broken.", nov20)
        );
        assertEquals("BR10", wrongUnit.getRuleCode());

        // Former resident cannot submit on Nov 20
        UnauthorizedActionException formerResident = assertThrows(
                UnauthorizedActionException.class,
                () -> unitA12.submitMaintenanceRequest(kemalFormerResident, "Old heater", "Not heating.", nov20)
        );
        assertEquals("BR10", formerResident.getRuleCode());
    }

    @Test
    void br11_onlyActiveSiteManagerCanUpdateMaintenanceRequestStatus() {
        LocalDate nov20 = LocalDate.of(2026, 11, 20);
        MaintenanceRequest req = unitA12.submitMaintenanceRequest(
                ayseResident,
                "Leaking tap",
                "Kitchen sink tap drips continuously.",
                nov20
        );

        // Resident cannot advance request status
        UnauthorizedActionException residentUpdate = assertThrows(
                UnauthorizedActionException.class,
                () -> req.updateStatus(ayseResident, RequestStatus.RESOLVED, nov20)
        );
        assertEquals("BR11", residentUpdate.getRuleCode());

        // Former manager cannot update request status on Nov 20
        UnauthorizedActionException formerManagerUpdate = assertThrows(
                UnauthorizedActionException.class,
                () -> req.updateStatus(cananFormerManager, RequestStatus.IN_PROGRESS, nov20)
        );
        assertEquals("BR11", formerManagerUpdate.getRuleCode());

        // Active manager transitions Open -> In Progress -> Resolved
        req.updateStatus(denizManager, RequestStatus.IN_PROGRESS, nov20);
        assertEquals(RequestStatus.IN_PROGRESS, req.getStatus());

        req.updateStatus(denizManager, RequestStatus.RESOLVED, nov20);
        assertEquals(RequestStatus.RESOLVED, req.getStatus());
    }

    @Test
    void br07_maintenanceRequestsRemainVisibleInUnitRecordsAfterResidentMovesOut() {
        LocalDate nov20 = LocalDate.of(2026, 11, 20);
        MaintenanceRequest req = unitA12.submitMaintenanceRequest(
                ayseResident,
                "Leaking tap",
                "Kitchen sink tap drips continuously.",
                nov20
        );
        unitA12.getActiveResidencies(nov20).forEach(r -> r.endOn(LocalDate.of(2026, 11, 25)));

        assertEquals(1, unitA12.getMaintenanceRequests().size());
        assertEquals(req, unitA12.getMaintenanceRequests().get(0));
    }

    @Test
    void br12_onlyActiveSiteManagerCanPublishAnnouncements() {
        LocalDate nov02 = LocalDate.of(2026, 11, 2);

        Announcement announcement = site.publishAnnouncement(
                denizManager,
                "Water Maintenance",
                "Water supply will be interrupted on 5 Nov between 10:00 and 14:00.",
                nov02
        );
        assertEquals("Water Maintenance", announcement.getTitle());
        assertEquals(1, site.getAnnouncements().size());

        UnauthorizedActionException residentAttempt = assertThrows(
                UnauthorizedActionException.class,
                () -> site.publishAnnouncement(ayseResident, "Party", "Unauthorized.", nov02)
        );
        assertEquals("BR12", residentAttempt.getRuleCode());

        UnauthorizedActionException formerManagerAttempt = assertThrows(
                UnauthorizedActionException.class,
                () -> site.publishAnnouncement(cananFormerManager, "Notice", "Expired role.", nov02)
        );
        assertEquals("BR12", formerManagerAttempt.getRuleCode());
    }

    @Test
    void d08_d09_rejectsBlankMaintenanceOrAnnouncementFields() {
        LocalDate nov20 = LocalDate.of(2026, 11, 20);
        assertThrows(
                DomainValidationException.class,
                () -> unitA12.submitMaintenanceRequest(ayseResident, "  ", "Description", nov20)
        );
        assertThrows(
                DomainValidationException.class,
                () -> site.publishAnnouncement(denizManager, "Title", "   ", nov20)
        );
    }
}
