/*
Name(s) Surname(s) : Ayhan Yakan, Mustafa Ege Türker, Nazife Kaya
Student No(s)#     : 241805017, 241805034, 241805082
General Comments   : Enumeration representing the lifecycle state of a dated residency or management period (D04, D05, BR05).
*/
package tr.edu.adu.cse305.siteyonetim.domain;

/**
 * Lifecycle state of a {@link DatedPeriod} relative to a reference date.
 */
public enum PeriodState {
    UPCOMING("Upcoming"),
    ACTIVE("Active"),
    ENDED("Ended");

    private final String label;

    PeriodState(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
