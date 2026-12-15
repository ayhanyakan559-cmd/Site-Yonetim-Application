/*
Name(s) Surname(s) : Ayhan Yakan, Mustafa Ege Türker, Nazife Kaya
Student No(s)#     : 241805017, 241805034, 241805082
General Comments   : JUnit 5 TDD tests verifying dues charge uniqueness, positive amounts, derived balances, partial payments, overpayment guards, and status transitions (US13-US18, BR01-BR04, BR07, BR09, BR14).
*/
package tr.edu.adu.cse305.siteyonetim.domain;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class DuesAndPaymentTddTest {

    private Unit unitA12;
    private Unit unitC03;
    private Person ayse;
    private Person selin;

    @BeforeEach
    void setUp() {
        ResidentialSite site = new ResidentialSite("Example Residential Complex", "Aydın");
        Block blockA = site.addBlock("A");
        Block blockC = site.addBlock("C");
        unitA12 = blockA.addUnit(12, 3);
        unitC03 = blockC.addUnit(3, 1);
        ayse = new Person("Ayşe Kaya", "+90 555 000 0001", "ayse@example.com");
        selin = new Person("Selin Yılmaz", "+90 555 000 0006", "selin@example.com");
        unitA12.recordResidency(ayse, LocalDate.of(2026, 9, 1), null);
        unitC03.recordResidency(selin, LocalDate.of(2026, 1, 1), null);
    }

    @Test
    void br01_chargeAndPaymentAmountsMustBeStrictlyPositive() {
        DomainValidationException zeroCharge = assertThrows(
                DomainValidationException.class,
                () -> unitA12.createDuesCharge(YearMonth.of(2026, 11), BigDecimal.ZERO, LocalDate.of(2026, 11, 10))
        );
        assertEquals("BR01", zeroCharge.getRuleCode());

        assertThrows(
                DomainValidationException.class,
                () -> unitA12.createDuesCharge(YearMonth.of(2026, 11), new BigDecimal("-50.00"), LocalDate.of(2026, 11, 10))
        );

        DuesCharge charge = unitA12.createDuesCharge(YearMonth.of(2026, 11), new BigDecimal("1000.00"), LocalDate.of(2026, 11, 10));

        DomainValidationException zeroPay = assertThrows(
                DomainValidationException.class,
                () -> charge.recordPayment(ayse, BigDecimal.ZERO, LocalDate.of(2026, 11, 5), PaymentMethod.CASH, "P000")
        );
        assertEquals("BR01", zeroPay.getRuleCode());
    }

    @Test
    void br09_atMostOneChargePerUnitPerBillingPeriod() {
        unitA12.createDuesCharge(YearMonth.of(2026, 11), new BigDecimal("1000.00"), LocalDate.of(2026, 11, 10));

        DomainValidationException duplicate = assertThrows(
                DomainValidationException.class,
                () -> unitA12.createDuesCharge(YearMonth.of(2026, 11), new BigDecimal("1200.00"), LocalDate.of(2026, 11, 15))
        );
        assertEquals("BR09", duplicate.getRuleCode());

        // Different unit for same period and same unit for next period are permitted
        unitC03.createDuesCharge(YearMonth.of(2026, 11), new BigDecimal("1000.00"), LocalDate.of(2026, 11, 10));
        unitA12.createDuesCharge(YearMonth.of(2026, 12), new BigDecimal("1000.00"), LocalDate.of(2026, 12, 10));
        assertEquals(2, unitA12.getDuesCharges().size());
    }

    @Test
    void br02_br03_br14_partialPaymentsDeriveOutstandingAndPreventOverpayment() {
        DuesCharge novCharge = unitA12.createDuesCharge(
                YearMonth.of(2026, 11),
                new BigDecimal("1000.00"),
                LocalDate.of(2026, 11, 10)
        );
        assertEquals(0, new BigDecimal("1000.00").compareTo(novCharge.getOutstandingAmount()));

        Payment p001 = novCharge.recordPayment(ayse, new BigDecimal("400.00"), LocalDate.of(2026, 11, 4), PaymentMethod.BANK_TRANSFER, "P001");
        assertEquals(novCharge, p001.getCharge());
        assertEquals(0, new BigDecimal("400.00").compareTo(novCharge.getPaidAmount()));
        assertEquals(0, new BigDecimal("600.00").compareTo(novCharge.getOutstandingAmount()));
        assertEquals(ChargeStatus.PARTIALLY_PAID, novCharge.getStatus(LocalDate.of(2026, 11, 5)));

        // Overpayment attempt (700 > 600 remaining) must be rejected by BR02
        DomainValidationException overpay = assertThrows(
                DomainValidationException.class,
                () -> novCharge.recordPayment(ayse, new BigDecimal("700.00"), LocalDate.of(2026, 11, 6), PaymentMethod.BANK_TRANSFER, "P-BAD")
        );
        assertEquals("BR02", overpay.getRuleCode());
        assertEquals(0, new BigDecimal("600.00").compareTo(novCharge.getOutstandingAmount()));

        // Completing payment settles the charge
        novCharge.recordPayment(ayse, new BigDecimal("600.00"), LocalDate.of(2026, 11, 8), PaymentMethod.BANK_TRANSFER, "P002");
        assertEquals(0, BigDecimal.ZERO.compareTo(novCharge.getOutstandingAmount()));
        assertEquals(ChargeStatus.SETTLED, novCharge.getStatus(LocalDate.of(2026, 11, 8)));

        // Any further payment on settled charge is rejected
        assertThrows(
                DomainValidationException.class,
                () -> novCharge.recordPayment(ayse, new BigDecimal("1.00"), LocalDate.of(2026, 11, 9), PaymentMethod.CASH, "P-EXTRA")
        );
    }

    @Test
    void br04_statusTransitionsAcrossUnpaidPartialOverdueAndSettled() {
        LocalDate dueNov10 = LocalDate.of(2026, 11, 10);
        DuesCharge c03Charge = unitC03.createDuesCharge(YearMonth.of(2026, 11), new BigDecimal("1000.00"), dueNov10);

        assertEquals(ChargeStatus.UNPAID, c03Charge.getStatus(LocalDate.of(2026, 11, 10)));

        // Partial payment P003 = 300 on Nov 5 -> partially paid before due date, overdue after due date
        c03Charge.recordPayment(selin, new BigDecimal("300.00"), LocalDate.of(2026, 11, 5), PaymentMethod.CASH, "P003");
        assertEquals(ChargeStatus.PARTIALLY_PAID, c03Charge.getStatus(LocalDate.of(2026, 11, 10)));
        assertEquals(ChargeStatus.OVERDUE, c03Charge.getStatus(LocalDate.of(2026, 11, 11)));
        assertEquals(0, new BigDecimal("700.00").compareTo(unitC03.getTotalOutstanding()));

        // Settling remaining 700 transitions from OVERDUE to SETTLED
        c03Charge.recordPayment(selin, new BigDecimal("700.00"), LocalDate.of(2026, 11, 15), PaymentMethod.BANK_TRANSFER, "P004");
        assertEquals(ChargeStatus.SETTLED, c03Charge.getStatus(LocalDate.of(2026, 11, 20)));
        assertEquals(0, BigDecimal.ZERO.compareTo(unitC03.getTotalOutstanding()));
    }

    @Test
    void br07_duesChargesAndPaymentsRemainAttachedToUnitAfterResidentMoveOut() {
        DuesCharge decCharge = unitA12.createDuesCharge(YearMonth.of(2026, 12), new BigDecimal("1000.00"), LocalDate.of(2026, 12, 10));
        decCharge.recordPayment(ayse, new BigDecimal("400.00"), LocalDate.of(2026, 12, 1), PaymentMethod.BANK_TRANSFER, "P005");

        unitA12.getActiveResidencies(LocalDate.of(2026, 12, 5)).forEach(r -> r.endOn(LocalDate.of(2026, 12, 4)));

        assertEquals(1, unitA12.getDuesCharges().size());
        assertEquals(0, new BigDecimal("600.00").compareTo(unitA12.getTotalOutstanding()));
    }
}
