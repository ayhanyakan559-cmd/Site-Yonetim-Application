/*
Name(s) Surname(s) : Ayhan Yakan, Mustafa Ege Türker, Nazife Kaya
Student No(s)#     : 241805017, 241805034, 241805082
General Comments   : Permitted lifecycle statuses for a maintenance request (D08, BR11).
*/
package tr.edu.adu.cse305.siteyonetim.domain;

/**
 * Permitted statuses for a {@code MaintenanceRequest} under BR11.
 */
public enum RequestStatus {
    OPEN("Open"),
    IN_PROGRESS("In Progress"),
    RESOLVED("Resolved");

    private final String label;

    RequestStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
