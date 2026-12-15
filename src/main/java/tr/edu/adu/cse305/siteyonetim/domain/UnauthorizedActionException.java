/*
Name(s) Surname(s) : Ayhan Yakan, Mustafa Ege Türker, Nazife Kaya
Student No(s)#     : 241805017, 241805034, 241805082
General Comments   : Unchecked authorization exception raised when active-manager or active-resident rules (BR10-BR12, US01-US02) are violated.
*/
package tr.edu.adu.cse305.siteyonetim.domain;

/**
 * Thrown when an actor lacks the active residency or active management assignment required by BR10–BR12.
 */
public class UnauthorizedActionException extends RuntimeException {
    private final String ruleCode;

    public UnauthorizedActionException(String ruleCode, String message) {
        super("[" + ruleCode + "] " + message);
        this.ruleCode = ruleCode;
    }

    public String getRuleCode() {
        return ruleCode;
    }
}
