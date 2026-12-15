/*
Name(s) Surname(s) : Ayhan Yakan, Mustafa Ege Türker, Nazife Kaya
Student No(s)#     : 241805017, 241805034, 241805082
General Comments   : Confirmed payment ledger record covering exactly one DuesCharge (D07, BR01, BR14).
*/
package tr.edu.adu.cse305.siteyonetim.domain;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

/**
 * Immutable confirmed payment applied to a single {@link DuesCharge} (D07, BR14).
 */
public class Payment {
    private final DuesCharge charge;
    private final Person payer;
    private final LocalDate paymentDate;
    private final BigDecimal amount;
    private final PaymentMethod method;
    private final String referenceNumber;

    Payment(
            DuesCharge charge,
            Person payer,
            LocalDate paymentDate,
            BigDecimal amount,
            PaymentMethod method,
            String referenceNumber
    ) {
        if (charge == null) {
            throw new DomainValidationException("BR14", "A payment must cover exactly one dues charge.");
        }
        if (payer == null) {
            throw new DomainValidationException("D07", "Payer is required.");
        }
        if (paymentDate == null) {
            throw new DomainValidationException("D07", "Payment date is required.");
        }
        if (method == null) {
            throw new DomainValidationException("D07", "Payment method is required.");
        }
        if (referenceNumber == null || referenceNumber.trim().isEmpty()) {
            throw new DomainValidationException("D07", "Payment reference number is required.");
        }
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new DomainValidationException("BR01", "Payment amount must be positive.");
        }
        this.charge = charge;
        this.payer = payer;
        this.paymentDate = paymentDate;
        this.amount = amount.setScale(2, RoundingMode.HALF_UP);
        this.method = method;
        this.referenceNumber = referenceNumber.trim();
    }

    public DuesCharge getCharge() {
        return charge;
    }

    public Person getPayer() {
        return payer;
    }

    public LocalDate getPaymentDate() {
        return paymentDate;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public PaymentMethod getMethod() {
        return method;
    }

    public String getReferenceNumber() {
        return referenceNumber;
    }

    @Override
    public String toString() {
        return referenceNumber + " - TRY " + amount;
    }
}
