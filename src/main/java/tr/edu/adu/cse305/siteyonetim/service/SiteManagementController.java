/*
Name(s) Surname(s) : Ayhan Yakan, Mustafa Ege Türker, Nazife Kaya
Student No(s)#     : 241805017, 241805034, 241805082
General Comments   : Application facade handling all SSD system events with role-based access enforcement (US01-US25). GRASP: Controller & High Cohesion.
*/
package tr.edu.adu.cse305.siteyonetim.service;

import tr.edu.adu.cse305.siteyonetim.domain.Announcement;
import tr.edu.adu.cse305.siteyonetim.domain.Block;
import tr.edu.adu.cse305.siteyonetim.domain.ChargeStatus;
import tr.edu.adu.cse305.siteyonetim.domain.DomainValidationException;
import tr.edu.adu.cse305.siteyonetim.domain.DuesCharge;
import tr.edu.adu.cse305.siteyonetim.domain.MaintenanceRequest;
import tr.edu.adu.cse305.siteyonetim.domain.ManagementAssignment;
import tr.edu.adu.cse305.siteyonetim.domain.Payment;
import tr.edu.adu.cse305.siteyonetim.domain.PaymentMethod;
import tr.edu.adu.cse305.siteyonetim.domain.Person;
import tr.edu.adu.cse305.siteyonetim.domain.RequestStatus;
import tr.edu.adu.cse305.siteyonetim.domain.Residency;
import tr.edu.adu.cse305.siteyonetim.domain.ResidentialSite;
import tr.edu.adu.cse305.siteyonetim.domain.UnauthorizedActionException;
import tr.edu.adu.cse305.siteyonetim.domain.Unit;
import tr.edu.adu.cse305.siteyonetim.repository.SiteRepository;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

/**
 * Use-case coordinator receiving system events from the UI or tests.
 * <p><b>GRASP Controller &amp; High Cohesion:</b> Enforces server-side authorization and delegates domain rules to expert entities.</p>
 */
public class SiteManagementController {

    public record OverdueUnitSummary(Unit unit, BigDecimal totalOverdue, List<DuesCharge> overdueCharges) {
    }

    public record OccupancySummary(
            int totalUnits,
            int occupiedUnits,
            int vacantUnits,
            int openRequestsCount,
            BigDecimal overdueTotal
    ) {
    }

    public record ResidentUnitStatement(
            Unit unit,
            LocalDate residentSince,
            List<DuesCharge> charges,
            BigDecimal totalOutstanding
    ) {
    }

    private final SiteRepository repository;

    public SiteManagementController(SiteRepository repository) {
        this.repository = Objects.requireNonNull(repository, "SiteRepository is required");
    }

    private static void requireActiveManager(Person actor, ResidentialSite site, LocalDate on) {
        if (actor == null || site == null || !actor.manages(site, on)) {
            throw new UnauthorizedActionException(
                    "US01",
                    "Access denied: active site manager role required."
            );
        }
    }

    public ResidentialSite registerSite(String siteName, String address) {
        ResidentialSite site = new ResidentialSite(siteName, address);
        repository.saveSite(site);
        return site;
    }

    public Person registerPerson(String fullName, String telephone, String email) {
        Person person = new Person(fullName, telephone, email);
        repository.savePerson(person);
        return person;
    }

    public ManagementAssignment assignManager(
            ResidentialSite site,
            Person manager,
            LocalDate startDate,
            LocalDate endDate
    ) {
        return site.assignManager(manager, startDate, endDate);
    }

    public void endManagementAssignment(
            Person actor,
            ManagementAssignment assignment,
            LocalDate endDate,
            LocalDate on
    ) {
        if (assignment == null) {
            throw new DomainValidationException("D05", "Management assignment is required.");
        }
        requireActiveManager(actor, assignment.getSite(), on);
        assignment.endOn(endDate);
    }

    public Block addBlock(Person actor, ResidentialSite site, String blockLabel, LocalDate on) {
        requireActiveManager(actor, site, on);
        return site.addBlock(blockLabel);
    }

    public Unit addUnit(Person actor, Block block, int unitNumber, int floorNumber, LocalDate on) {
        if (block == null) {
            throw new DomainValidationException("D02", "Block is required.");
        }
        requireActiveManager(actor, block.getSite(), on);
        return block.addUnit(unitNumber, floorNumber);
    }

    public Residency recordResidency(
            Person actor,
            Unit unit,
            Person resident,
            LocalDate startDate,
            LocalDate endDate,
            LocalDate on
    ) {
        if (unit == null) {
            throw new DomainValidationException("D04", "Unit is required.");
        }
        requireActiveManager(actor, unit.getSite(), on);
        return unit.recordResidency(resident, startDate, endDate);
    }

    public void endResidency(Person actor, Residency residency, LocalDate endDate, LocalDate on) {
        if (residency == null) {
            throw new DomainValidationException("D04", "Residency is required.");
        }
        requireActiveManager(actor, residency.getUnit().getSite(), on);
        residency.endOn(endDate);
    }

    public DuesCharge createDuesCharge(
            Person actor,
            Unit unit,
            YearMonth billingPeriod,
            BigDecimal amount,
            LocalDate dueDate,
            LocalDate on
    ) {
        if (unit == null) {
            throw new DomainValidationException("D06", "Unit is required.");
        }
        requireActiveManager(actor, unit.getSite(), on);
        return unit.createDuesCharge(billingPeriod, amount, dueDate);
    }

    public Payment recordPayment(
            Person actor,
            DuesCharge charge,
            Person payer,
            BigDecimal amount,
            LocalDate paymentDate,
            PaymentMethod method,
            String referenceNumber,
            LocalDate on
    ) {
        if (charge == null) {
            throw new DomainValidationException("BR14", "Target dues charge is required.");
        }
        requireActiveManager(actor, charge.getUnit().getSite(), on);
        return charge.recordPayment(payer, amount, paymentDate, method, referenceNumber);
    }

    public OccupancySummary getOccupancySummary(Person actor, ResidentialSite site, LocalDate on) {
        requireActiveManager(actor, site, on);
        int totalUnits = 0;
        int occupiedUnits = 0;
        int openRequests = 0;
        BigDecimal overdueTotal = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);

        for (Block block : site.getBlocks()) {
            for (Unit unit : block.getUnits()) {
                totalUnits++;
                if (unit.isOccupied(on)) {
                    occupiedUnits++;
                }
                for (MaintenanceRequest req : unit.getMaintenanceRequests()) {
                    if (req.getStatus() != RequestStatus.RESOLVED) {
                        openRequests++;
                    }
                }
                overdueTotal = overdueTotal.add(unit.getOverdueOutstanding(on));
            }
        }
        return new OccupancySummary(totalUnits, occupiedUnits, totalUnits - occupiedUnits, openRequests, overdueTotal);
    }

    public List<OverdueUnitSummary> getOverdueUnitSummaries(
            Person actor,
            ResidentialSite site,
            String blockFilter,
            YearMonth periodFilter,
            LocalDate on
    ) {
        requireActiveManager(actor, site, on);
        String normalizedBlock = blockFilter == null ? "" : blockFilter.trim().toUpperCase(Locale.ROOT);
        List<OverdueUnitSummary> summaries = new ArrayList<>();

        for (Block block : site.getBlocks()) {
            if (!normalizedBlock.isEmpty() && !block.getBlockLabel().equals(normalizedBlock)) {
                continue;
            }
            for (Unit unit : block.getUnits()) {
                List<DuesCharge> overdueCharges = new ArrayList<>();
                BigDecimal unitOverdue = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
                for (DuesCharge charge : unit.getDuesCharges()) {
                    if (periodFilter != null && !charge.getBillingPeriod().equals(periodFilter)) {
                        continue;
                    }
                    if (charge.getStatus(on) == ChargeStatus.OVERDUE) {
                        overdueCharges.add(charge);
                        unitOverdue = unitOverdue.add(charge.getOutstandingAmount());
                    }
                }
                if (!overdueCharges.isEmpty()) {
                    summaries.add(new OverdueUnitSummary(unit, unitOverdue, Collections.unmodifiableList(overdueCharges)));
                }
            }
        }

        summaries.sort(
                Comparator.comparing(OverdueUnitSummary::totalOverdue).reversed()
                        .thenComparing(s -> s.unit().getUnitCode())
        );
        return Collections.unmodifiableList(summaries);
    }

    public List<ResidentUnitStatement> getResidentUnitStatements(Person resident, LocalDate on) {
        if (resident == null) {
            throw new UnauthorizedActionException("US02", "Resident identity is required.");
        }
        List<Residency> activeResidencies = resident.getActiveResidencies(on);
        if (activeResidencies.isEmpty()) {
            throw new UnauthorizedActionException("US02", "Access denied: no active residency found.");
        }
        List<ResidentUnitStatement> statements = new ArrayList<>();
        for (Residency residency : activeResidencies) {
            Unit unit = residency.getUnit();
            statements.add(new ResidentUnitStatement(
                    unit,
                    residency.getStartDate(),
                    unit.getDuesCharges(),
                    unit.getTotalOutstanding()
            ));
        }
        return Collections.unmodifiableList(statements);
    }

    public List<DuesCharge> getUnitChargesForResident(Person actor, Unit unit, LocalDate on) {
        if (actor == null || unit == null || !actor.residesIn(unit, on)) {
            throw new UnauthorizedActionException(
                    "US02",
                    "Access denied: resident may only inspect units with an active residency."
            );
        }
        return unit.getDuesCharges();
    }

    public MaintenanceRequest submitMaintenanceRequest(
            Person resident,
            Unit unit,
            String subject,
            String description,
            LocalDate submissionDate
    ) {
        if (unit == null) {
            throw new DomainValidationException("D08", "Unit is required.");
        }
        return unit.submitMaintenanceRequest(resident, subject, description, submissionDate);
    }

    public void updateMaintenanceRequestStatus(
            Person actor,
            MaintenanceRequest request,
            RequestStatus newStatus,
            LocalDate on
    ) {
        if (request == null) {
            throw new DomainValidationException("D08", "Maintenance request is required.");
        }
        request.updateStatus(actor, newStatus, on);
    }

    public List<MaintenanceRequest> listMaintenanceRequests(
            Person actor,
            ResidentialSite site,
            RequestStatus statusFilter,
            String blockFilter,
            LocalDate on
    ) {
        requireActiveManager(actor, site, on);
        String normalizedBlock = blockFilter == null ? "" : blockFilter.trim().toUpperCase(Locale.ROOT);
        List<MaintenanceRequest> matching = new ArrayList<>();
        for (Block block : site.getBlocks()) {
            if (!normalizedBlock.isEmpty() && !block.getBlockLabel().equals(normalizedBlock)) {
                continue;
            }
            for (Unit unit : block.getUnits()) {
                for (MaintenanceRequest req : unit.getMaintenanceRequests()) {
                    if (statusFilter == null || req.getStatus() == statusFilter) {
                        matching.add(req);
                    }
                }
            }
        }
        matching.sort(Comparator.comparing(MaintenanceRequest::getSubmissionDate).reversed());
        return Collections.unmodifiableList(matching);
    }

    public Announcement publishAnnouncement(
            Person author,
            ResidentialSite site,
            String title,
            String message,
            LocalDate publicationDate
    ) {
        if (site == null) {
            throw new DomainValidationException("D09", "Site is required.");
        }
        return site.publishAnnouncement(author, title, message, publicationDate);
    }

    public List<Announcement> getAnnouncementsNewestFirst(Person actor, ResidentialSite site, LocalDate on) {
        if (actor == null || site == null) {
            throw new UnauthorizedActionException("US25", "Authentication and site are required.");
        }
        boolean isManager = actor.manages(site, on);
        boolean isResidentInSite = actor.getActiveResidencies(on).stream()
                .anyMatch(r -> r.getUnit().getSite().equals(site));
        if (!isManager && !isResidentInSite) {
            throw new UnauthorizedActionException(
                    "US25",
                    "Announcements are available only to current residents and the active manager."
            );
        }
        List<Announcement> reversed = new ArrayList<>(site.getAnnouncements());
        Collections.reverse(reversed);
        reversed.sort(Comparator.comparing(Announcement::getPublicationDate).reversed());
        return Collections.unmodifiableList(reversed);
    }
}
