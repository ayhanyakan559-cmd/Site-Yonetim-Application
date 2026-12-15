/*
Name(s) Surname(s) : Ayhan Yakan, Mustafa Ege Türker, Nazife Kaya
Student No(s)#     : 241805017, 241805034, 241805082
General Comments   : Unchecked domain exception raised when any business rule BR01-BR14 is violated.
*/
package tr.edu.adu.cse305.siteyonetim.domain;

/**
 * Thrown when a domain invariant or business rule (BR01–BR14) is violated.
 */
public class DomainValidationException extends RuntimeException {
    private final String ruleCode;

    public DomainValidationException(String ruleCode, String message) {
        super("[" + ruleCode + "] " + message);
        this.ruleCode = ruleCode;
    }

    public String getRuleCode() {
        return ruleCode;
    }
}
