/*
Name(s) Surname(s) : Ayhan Yakan, Mustafa Ege Türker, Nazife Kaya
Student No(s)#     : 241805017, 241805034, 241805082
General Comments   : Derived status values for a monthly unit dues charge (D06, BR03, BR04).
*/
package tr.edu.adu.cse305.siteyonetim.domain;

/**
 * Derived status of a {@code DuesCharge} computed from payments and due date (BR04).
 */
public enum ChargeStatus {
    UNPAID("Unpaid"),
    PARTIALLY_PAID("Partially paid"),
    SETTLED("Settled"),
    OVERDUE("Overdue");

    private final String label;

    ChargeStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
