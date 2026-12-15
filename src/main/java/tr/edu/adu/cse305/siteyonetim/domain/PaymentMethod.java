/*
Name(s) Surname(s) : Ayhan Yakan, Mustafa Ege Türker, Nazife Kaya
Student No(s)#     : 241805017, 241805034, 241805082
General Comments   : Supported confirmed payment methods recorded in the ledger (D07, US16).
*/
package tr.edu.adu.cse305.siteyonetim.domain;

/**
 * Payment channels supported when recording a confirmed dues payment (D07).
 */
public enum PaymentMethod {
    BANK_TRANSFER("Bank transfer"),
    CASH("Cash"),
    CREDIT_CARD("Credit card");

    private final String label;

    PaymentMethod(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
