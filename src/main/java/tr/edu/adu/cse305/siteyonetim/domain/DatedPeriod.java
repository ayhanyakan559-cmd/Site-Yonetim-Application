/*
Name(s) Surname(s) : Ayhan Yakan, Mustafa Ege Türker, Nazife Kaya
Student No(s)#     : 241805017, 241805034, 241805082
General Comments   : Abstract base entity encapsulating bounded/open date interval behavior and BR05 validation (D04, D05, BR05). GRASP: Information Expert.
*/
package tr.edu.adu.cse305.siteyonetim.domain;

import java.time.LocalDate;

/**
 * Shared temporal interval logic for {@link Residency} and {@link ManagementAssignment}.
 * <p><b>GRASP Information Expert:</b> Determines its own {@link PeriodState} and interval overlap.</p>
 */
public abstract class DatedPeriod {
    protected final LocalDate startDate;
    protected LocalDate endDate;

    protected DatedPeriod(LocalDate startDate, LocalDate endDate) {
        if (startDate == null) {
            throw new DomainValidationException("BR05", "Start date is required.");
        }
        if (endDate != null && endDate.isBefore(startDate)) {
            throw new DomainValidationException("BR05", "End date cannot precede start date.");
        }
        this.startDate = startDate;
        this.endDate = endDate;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public PeriodState getState(LocalDate on) {
        LocalDate effectiveDate = (on != null) ? on : LocalDate.now();
        if (effectiveDate.isBefore(startDate)) {
            return PeriodState.UPCOMING;
        }
        if (endDate != null && effectiveDate.isAfter(endDate)) {
            return PeriodState.ENDED;
        }
        return PeriodState.ACTIVE;
    }

    public boolean isActiveOn(LocalDate on) {
        return getState(on) == PeriodState.ACTIVE;
    }

    public void endOn(LocalDate endDate) {
        if (endDate == null) {
            throw new DomainValidationException("BR05", "End date cannot be null when closing a period.");
        }
        if (endDate.isBefore(startDate)) {
            throw new DomainValidationException("BR05", "End date cannot precede start date.");
        }
        this.endDate = endDate;
    }

    public boolean overlaps(LocalDate otherStart, LocalDate otherEnd) {
        if (otherStart == null) {
            throw new DomainValidationException("BR05", "Start date is required.");
        }
        if (otherEnd != null && otherEnd.isBefore(otherStart)) {
            throw new DomainValidationException("BR05", "End date cannot precede start date.");
        }
        boolean thisEndsBeforeOtherStarts = this.endDate != null && this.endDate.isBefore(otherStart);
        boolean otherEndsBeforeThisStarts = otherEnd != null && otherEnd.isBefore(this.startDate);
        return !thisEndsBeforeOtherStarts && !otherEndsBeforeThisStarts;
    }
}
