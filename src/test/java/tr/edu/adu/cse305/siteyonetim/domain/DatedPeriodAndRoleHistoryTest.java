/*
Name(s) Surname(s) : Ayhan Yakan, Mustafa Ege Türker, Nazife Kaya
Student No(s)#     : 241805017, 241805034, 241805082
General Comments   : JUnit 5 TDD tests verifying DatedPeriod boundaries, residency overlap, history retention, and single active manager (US06-US12, BR05-BR07, BR13).
*/
package tr.edu.adu.cse305.siteyonetim.domain;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DatedPeriodAndRoleHistoryTest {

    @Test
    void br05_endDateCannotPrecedeStartDate_andBoundaryStatesAreEvaluatedAccurately() {
        ResidentialSite site = new ResidentialSite("Example Residential Complex", "Aydın");
        Unit unitA12 = site.addBlock("A").addUnit(12, 3);
        Person ayse = new Person("Ayşe Kaya", "+90 555 000 0001", "ayse@example.com");

        DomainValidationException ex = assertThrows(
                DomainValidationException.class,
                () -> unitA12.recordResidency(ayse, LocalDate.of(2026, 9, 10), LocalDate.of(2026, 9, 9))
        );
        assertEquals("BR05", ex.getRuleCode());

        Residency bounded = unitA12.recordResidency(ayse, LocalDate.of(2026, 9, 1), LocalDate.of(2026, 9, 30));
        assertEquals(PeriodState.UPCOMING, bounded.getState(LocalDate.of(2026, 8, 31)));
        assertEquals(PeriodState.ACTIVE, bounded.getState(LocalDate.of(2026, 9, 1)));
        assertEquals(PeriodState.ACTIVE, bounded.getState(LocalDate.of(2026, 9, 30)));
        assertEquals(PeriodState.ENDED, bounded.getState(LocalDate.of(2026, 10, 1)));
    }

    @Test
    void br06_overlappingResidencyForSamePersonAndUnitRejected_whileCoResidentsAndSequentialAllowed() {
        ResidentialSite site = new ResidentialSite("Example Residential Complex", "Aydın");
        Unit unitA12 = site.addBlock("A").addUnit(12, 3);
        Person kemal = new Person("Kemal Aydın", "+90 555 000 0002", "kemal@example.com");
        Person ayse = new Person("Ayşe Kaya", "+90 555 000 0001", "ayse@example.com");

        unitA12.recordResidency(kemal, LocalDate.of(2025, 1, 1), LocalDate.of(2026, 8, 31));
        Residency ayseResidency = unitA12.recordResidency(ayse, LocalDate.of(2026, 9, 1), null);

        // Same person overlapping in the same unit must fail under BR06
        DomainValidationException overlapEx = assertThrows(
                DomainValidationException.class,
                () -> unitA12.recordResidency(ayse, LocalDate.of(2026, 11, 1), LocalDate.of(2026, 12, 31))
        );
        assertEquals("BR06", overlapEx.getRuleCode());

        // A co-resident living in A-12 concurrently is permitted
        Person coResident = new Person("Zeynep Kaya", "+90 555 000 0003", "zeynep@example.com");
        unitA12.recordResidency(coResident, LocalDate.of(2026, 10, 1), null);

        assertEquals(2, unitA12.getActiveResidencies(LocalDate.of(2026, 11, 20)).size());
        assertTrue(ayseResidency.isActiveOn(LocalDate.of(2026, 11, 20)));
    }

    @Test
    void br07_endingResidencyMarksUnitVacantWithoutDeletingHistory_andSupportsDualRoles() {
        ResidentialSite site = new ResidentialSite("Example Residential Complex", "Aydın");
        Unit unitA12 = site.addBlock("A").addUnit(12, 3);
        Person deniz = new Person("Deniz Aras", "+90 555 000 0000", "deniz@example.com");

        site.assignManager(deniz, LocalDate.of(2026, 1, 1), null);
        Residency residency = unitA12.recordResidency(deniz, LocalDate.of(2026, 9, 1), null);

        LocalDate nov20 = LocalDate.of(2026, 11, 20);
        assertTrue(deniz.manages(site, nov20));
        assertTrue(deniz.residesIn(unitA12, nov20));
        assertTrue(unitA12.isOccupied(nov20));

        // End residency yesterday -> vacant today, history preserved, manager role unaffected
        residency.endOn(LocalDate.of(2026, 11, 19));
        assertFalse(unitA12.isOccupied(nov20));
        assertFalse(deniz.residesIn(unitA12, nov20));
        assertTrue(deniz.manages(site, nov20));
        assertEquals(1, unitA12.getResidencies().size());
    }

    @Test
    void br13_onlyOneActiveManagementAssignmentAtATime_sequentialAllowedAndHistoryKept() {
        ResidentialSite site = new ResidentialSite("Example Residential Complex", "Aydın");
        Person canan = new Person("Canan Öztürk", "+90 555 000 0004", "canan@example.com");
        Person deniz = new Person("Deniz Aras", "+90 555 000 0000", "deniz@example.com");

        ManagementAssignment cananTerm = site.assignManager(canan, LocalDate.of(2025, 1, 1), null);

        DomainValidationException clash = assertThrows(
                DomainValidationException.class,
                () -> site.assignManager(deniz, LocalDate.of(2026, 1, 1), null)
        );
        assertEquals("BR13", clash.getRuleCode());

        // End Canan's term before assigning Deniz
        cananTerm.endOn(LocalDate.of(2025, 12, 31));
        site.assignManager(deniz, LocalDate.of(2026, 1, 1), null);

        assertEquals(canan, site.getActiveManager(LocalDate.of(2025, 6, 15)).orElseThrow());
        assertEquals(deniz, site.getActiveManager(LocalDate.of(2026, 11, 20)).orElseThrow());
        assertEquals(2, site.getManagementAssignments().size());
    }
}
