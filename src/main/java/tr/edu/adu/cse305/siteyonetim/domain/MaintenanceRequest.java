/*
Name(s) Surname(s) : Ayhan Yakan, Mustafa Ege Türker, Nazife Kaya
Student No(s)#     : 241805017, 241805034, 241805082
General Comments   : In-unit maintenance request entity enforcing active residency on submission and active-manager status transitions (D08, BR10, BR11). GRASP: Information Expert.
*/
package tr.edu.adu.cse305.siteyonetim.domain;

import java.time.LocalDate;

/**
 * Tracks an in-unit maintenance issue submitted by an active resident (D08).
 * <p><b>GRASP Information Expert:</b> Validates submission residency (BR10) and manager transitions (BR11).</p>
 */
public class MaintenanceRequest {
    private final Unit unit;
    private final Person submittedBy;
    private final String subject;
    private final String description;
    private final LocalDate submissionDate;
    private RequestStatus status;

    MaintenanceRequest(Unit unit, Person submittedBy, String subject, String description, LocalDate submissionDate) {
        if (unit == null) {
            throw new DomainValidationException("D08", "Unit is required for a maintenance request.");
        }
        if (submittedBy == null) {
            throw new DomainValidationException("D08", "Submitting resident is required.");
        }
        if (subject == null || subject.trim().isEmpty()) {
            throw new DomainValidationException("D08", "Request subject is required.");
        }
        if (description == null || description.trim().isEmpty()) {
            throw new DomainValidationException("D08", "Request description is required.");
        }
        if (submissionDate == null) {
            throw new DomainValidationException("D08", "Submission date is required.");
        }
        if (!submittedBy.residesIn(unit, submissionDate)) {
            throw new UnauthorizedActionException(
                    "BR10",
                    "Only a person with an active residency in " + unit.getUnitCode() + " can submit a request."
            );
        }
        this.unit = unit;
        this.submittedBy = submittedBy;
        this.subject = subject.trim();
        this.description = description.trim();
        this.submissionDate = submissionDate;
        this.status = RequestStatus.OPEN;
    }

    public Unit getUnit() {
        return unit;
    }

    public Person getSubmittedBy() {
        return submittedBy;
    }

    public String getSubject() {
        return subject;
    }

    public String getDescription() {
        return description;
    }

    public LocalDate getSubmissionDate() {
        return submissionDate;
    }

    public RequestStatus getStatus() {
        return status;
    }

    public void updateStatus(Person actor, RequestStatus newStatus, LocalDate on) {
        if (actor == null || !actor.manages(unit.getSite(), on)) {
            throw new UnauthorizedActionException(
                    "BR11",
                    "Only the site's active manager can update maintenance request status."
            );
        }
        if (newStatus == null) {
            throw new DomainValidationException("BR11", "New status must be Open, In Progress, or Resolved.");
        }
        this.status = newStatus;
    }

    @Override
    public String toString() {
        return subject + " (" + unit.getUnitCode() + " - " + status.getLabel() + ")";
    }
}
