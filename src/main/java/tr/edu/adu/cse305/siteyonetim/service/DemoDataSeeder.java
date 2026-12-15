/*
Name(s) Surname(s) : Ayhan Yakan, Mustafa Ege Türker, Nazife Kaya
Student No(s)#     : 241805017, 241805034, 241805082
General Comments   : Deterministic demo seeder replicating the Assignment #1 Section 6 Aydın worked example (US26).
*/
package tr.edu.adu.cse305.siteyonetim.service;

import tr.edu.adu.cse305.siteyonetim.domain.Block;
import tr.edu.adu.cse305.siteyonetim.domain.DuesCharge;
import tr.edu.adu.cse305.siteyonetim.domain.PaymentMethod;
import tr.edu.adu.cse305.siteyonetim.domain.Person;
import tr.edu.adu.cse305.siteyonetim.domain.ResidentialSite;
import tr.edu.adu.cse305.siteyonetim.domain.Unit;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;

/**
 * Seeds the exact 60-unit Aydın worked example from Assignment #1 Section 6 (US26).
 */
public class DemoDataSeeder {
    public static final LocalDate DEMO_REFERENCE_DATE = LocalDate.of(2026, 11, 20);

    public ResidentialSite seedAydinComplex(SiteManagementController controller) {
        ResidentialSite site = controller.registerSite("Example Residential Complex", "Aydın");

        Person canan = controller.registerPerson("Canan Öztürk", "+90 555 100 0001", "canan@example.com");
        Person deniz = controller.registerPerson("Deniz Aras", "+90 555 100 0002", "deniz@example.com");
        Person kemal = controller.registerPerson("Kemal Aydın", "+90 555 100 0003", "kemal@example.com");
        Person ayse = controller.registerPerson("Ayşe Kaya", "+90 555 100 0004", "ayse@example.com");
        Person mehmet = controller.registerPerson("Mehmet Demir", "+90 555 100 0005", "mehmet@example.com");
        Person selin = controller.registerPerson("Selin Yılmaz", "+90 555 100 0006", "selin@example.com");

        controller.assignManager(site, canan, LocalDate.of(2025, 1, 1), LocalDate.of(2025, 12, 31));
        controller.assignManager(site, deniz, LocalDate.of(2026, 1, 1), null);

        LocalDate setupDate = LocalDate.of(2026, 1, 2);
        for (String label : new String[]{"A", "B", "C"}) {
            Block block = controller.addBlock(deniz, site, label, setupDate);
            for (int num = 1; num <= 20; num++) {
                int floor = ((num - 1) / 4) + 1;
                controller.addUnit(deniz, block, num, floor, setupDate);
            }
        }

        Unit a12 = site.findBlock("A").orElseThrow().findUnit(12).orElseThrow();
        Unit b05 = site.findBlock("B").orElseThrow().findUnit(5).orElseThrow();
        Unit c03 = site.findBlock("C").orElseThrow().findUnit(3).orElseThrow();

        controller.recordResidency(deniz, a12, kemal, LocalDate.of(2025, 1, 1), LocalDate.of(2026, 8, 31), setupDate);
        controller.recordResidency(deniz, a12, ayse, LocalDate.of(2026, 9, 1), null, LocalDate.of(2026, 9, 1));
        controller.recordResidency(deniz, b05, mehmet, LocalDate.of(2026, 1, 1), null, setupDate);
        controller.recordResidency(deniz, c03, selin, LocalDate.of(2026, 1, 1), null, setupDate);

        DuesCharge a12Nov = controller.createDuesCharge(
                deniz, a12, YearMonth.of(2026, 11), new BigDecimal("1000.00"), LocalDate.of(2026, 11, 10), LocalDate.of(2026, 11, 1)
        );
        controller.recordPayment(deniz, a12Nov, ayse, new BigDecimal("400.00"), LocalDate.of(2026, 11, 3), PaymentMethod.BANK_TRANSFER, "P001", LocalDate.of(2026, 11, 3));
        controller.recordPayment(deniz, a12Nov, ayse, new BigDecimal("600.00"), LocalDate.of(2026, 11, 8), PaymentMethod.BANK_TRANSFER, "P002", LocalDate.of(2026, 11, 8));

        controller.createDuesCharge(
                deniz, a12, YearMonth.of(2026, 12), new BigDecimal("1000.00"), LocalDate.of(2026, 12, 10), LocalDate.of(2026, 11, 18)
        );
        controller.createDuesCharge(
                deniz, b05, YearMonth.of(2026, 11), new BigDecimal("1000.00"), LocalDate.of(2026, 11, 10), LocalDate.of(2026, 11, 1)
        );
        DuesCharge c03Nov = controller.createDuesCharge(
                deniz, c03, YearMonth.of(2026, 11), new BigDecimal("1000.00"), LocalDate.of(2026, 11, 10), LocalDate.of(2026, 11, 1)
        );
        controller.recordPayment(deniz, c03Nov, selin, new BigDecimal("300.00"), LocalDate.of(2026, 11, 6), PaymentMethod.CASH, "P003", LocalDate.of(2026, 11, 6));

        controller.submitMaintenanceRequest(
                ayse, a12, "Leaking tap", "Kitchen sink tap drips continuously.", LocalDate.of(2026, 11, 12)
        );
        controller.publishAnnouncement(
                deniz,
                site,
                "Water Maintenance",
                "Water supply will be interrupted on 5 Nov between 10:00 and 14:00.",
                LocalDate.of(2026, 11, 2)
        );

        return site;
    }
}
