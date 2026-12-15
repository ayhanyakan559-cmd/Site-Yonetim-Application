/*
Name(s) Surname(s) : Ayhan Yakan, Mustafa Ege Türker, Nazife Kaya
Student No(s)#     : 241805017, 241805034, 241805082
General Comments   : Monthly apartment dues charge managing partial payments, derived outstanding balance, and due-date status (D06, D07, BR01-BR04, BR09, BR14). GRASP: Creator & Information Expert.
*/
package tr.edu.adu.cse305.siteyonetim.domain;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Monthly dues charge owned by a {@link Unit} (D06).
 * <p><b>GRASP Creator &amp; Information Expert:</b> Creates {@link Payment} items, computes derived
 * {@code outstandingAmount} (BR03), prevents overpayment (BR02), and evaluates {@link ChargeStatus} (BR04).</p>
 */
public class DuesCharge {
    private final Unit unit;
    private final YearMonth billingPeriod;
    private final BigDecimal amount;
    private final LocalDate dueDate;
    private final List<Payment> payments = new ArrayList<>();

    DuesCharge(Unit unit, YearMonth billingPeriod, BigDecimal amount, LocalDate dueDate) {
        if (unit == null) {
            throw new DomainValidationException("D06", "Unit is required for a dues charge.");
        }
        if (billingPeriod == null) {
            throw new DomainValidationException("D06", "Billing period is required.");
        }
        if (dueDate == null) {
            throw new DomainValidationException("D06", "Due date is required.");
        }
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new DomainValidationException("BR01", "Charge amount must be positive.");
        }
        this.unit = unit;
        this.billingPeriod = billingPeriod;
        this.amount = amount.setScale(2, RoundingMode.HALF_UP);
        this.dueDate = dueDate;
    }

    public Unit getUnit() {
        return unit;
    }

    public YearMonth getBillingPeriod() {
        return billingPeriod;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public List<Payment> getPayments() {
        return Collections.unmodifiableList(payments);
    }

    public Payment recordPayment(
            Person payer,
            BigDecimal paymentAmount,
            LocalDate paymentDate,
            PaymentMethod method,
            String referenceNumber
    ) {
        if (paymentAmount == null || paymentAmount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new DomainValidationException("BR01", "Payment amount must be positive.");
        }
        BigDecimal normalized = paymentAmount.setScale(2, RoundingMode.HALF_UP);
        BigDecimal remaining = getOutstandingAmount();
        if (normalized.compareTo(remaining) > 0) {
            throw new DomainValidationException(
                    "BR02",
                    "Payment of TRY " + normalized + " exceeds the outstanding amount of TRY " + remaining + "."
            );
        }
        Payment payment = new Payment(this, payer, paymentDate, normalized, method, referenceNumber);
        payments.add(payment);
        return payment;
    }

    public BigDecimal getPaidAmount() {
        return payments.stream()
                .map(Payment::getAmount)
                .reduce(BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP), BigDecimal::add);
    }

    public BigDecimal getOutstandingAmount() {
        return amount.subtract(getPaidAmount());
    }

    public ChargeStatus getStatus(LocalDate on) {
        BigDecimal outstanding = getOutstandingAmount();
        if (outstanding.compareTo(BigDecimal.ZERO) <= 0) {
            return ChargeStatus.SETTLED;
        }
        LocalDate effectiveDate = (on != null) ? on : LocalDate.now();
        if (effectiveDate.isAfter(dueDate)) {
            return ChargeStatus.OVERDUE;
        }
        return outstanding.compareTo(amount) < 0 ? ChargeStatus.PARTIALLY_PAID : ChargeStatus.UNPAID;
    }

    @Override
    public String toString() {
        return unit.getUnitCode() + " " + billingPeriod;
    }
}
