/*
Name(s) Surname(s) : Ayhan Yakan, Mustafa Ege Türker, Nazife Kaya
Student No(s)#     : 241805017, 241805034, 241805082
General Comments   : Executable Sprint #1 verification CLI printing the Aydın worked example state via GRASP Controller.
*/
package tr.edu.adu.cse305.siteyonetim;

import tr.edu.adu.cse305.siteyonetim.domain.DuesCharge;
import tr.edu.adu.cse305.siteyonetim.domain.Person;
import tr.edu.adu.cse305.siteyonetim.domain.ResidentialSite;
import tr.edu.adu.cse305.siteyonetim.domain.Unit;
import tr.edu.adu.cse305.siteyonetim.repository.InMemorySiteRepository;
import tr.edu.adu.cse305.siteyonetim.repository.SiteRepository;
import tr.edu.adu.cse305.siteyonetim.service.DemoDataSeeder;
import tr.edu.adu.cse305.siteyonetim.service.SiteManagementController;

import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;

/**
 * Runnable entry point packaged into the Maven JAR to demonstrate the Sprint #1 working increment.
 */
public class DemoApplication {

    public static void main(String[] args) {
        PrintStream out = new PrintStream(System.out, true, StandardCharsets.UTF_8);
        SiteRepository repository = new InMemorySiteRepository();
        SiteManagementController controller = new SiteManagementController(repository);
        ResidentialSite site = new DemoDataSeeder().seedAydinComplex(controller);
        LocalDate refDate = DemoDataSeeder.DEMO_REFERENCE_DATE;

        Person manager = site.getActiveManager(refDate).orElseThrow();
        SiteManagementController.OccupancySummary summary = controller.getOccupancySummary(manager, site, refDate);
        List<SiteManagementController.OverdueUnitSummary> overdueList =
                controller.getOverdueUnitSummaries(manager, site, null, null, refDate);
        Unit a12 = site.findBlock("A").orElseThrow().findUnit(12).orElseThrow();

        out.println("=== Site Yonetim Application - Sprint #1 Working Increment ===");
        out.println("Site            : " + site.getSiteName() + " (" + site.getAddress() + ")");
        out.println("Active Manager  : " + manager.getFullName());
        out.println("Units           : " + summary.totalUnits() + " total ("
                + summary.occupiedUnits() + " occupied, " + summary.vacantUnits() + " vacant)");
        out.println("Open Requests   : " + summary.openRequestsCount());
        out.println("Overdue Total   : TRY " + summary.overdueTotal());
        out.println("--- Unit A-12 Dues Ledger ---");
        for (DuesCharge charge : a12.getDuesCharges()) {
            out.println("  " + charge.getBillingPeriod() + " | Amount: TRY " + charge.getAmount()
                    + " | Paid: TRY " + charge.getPaidAmount()
                    + " | Outstanding: TRY " + charge.getOutstandingAmount()
                    + " | Status: " + charge.getStatus(refDate).getLabel());
        }
        out.println("--- Overdue Debtors (Sorted Descending) ---");
        for (SiteManagementController.OverdueUnitSummary row : overdueList) {
            out.println("  " + row.unit().getUnitCode() + " | Overdue: TRY " + row.totalOverdue());
        }
    }
}
