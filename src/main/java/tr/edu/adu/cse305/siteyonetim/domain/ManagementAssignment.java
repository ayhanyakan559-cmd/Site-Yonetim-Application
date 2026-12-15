/*
Name(s) Surname(s) : Ayhan Yakan, Mustafa Ege Türker, Nazife Kaya
Student No(s)#     : 241805017, 241805034, 241805082
General Comments   : Associative entity recording a Person's active or historical management term for a ResidentialSite (D05, BR05, BR07, BR13).
*/
package tr.edu.adu.cse305.siteyonetim.domain;

import java.time.LocalDate;

/**
 * Records a {@link Person}'s management period for a {@link ResidentialSite} (D05, BR13).
 */
public class ManagementAssignment extends DatedPeriod {
    private final Person person;
    private final ResidentialSite site;

    ManagementAssignment(Person person, ResidentialSite site, LocalDate startDate, LocalDate endDate) {
        super(startDate, endDate);
        this.person = person;
        this.site = site;
    }

    public Person getPerson() {
        return person;
    }

    public ResidentialSite getSite() {
        return site;
    }

    @Override
    public String toString() {
        return person.getFullName() + " manages " + site.getSiteName();
    }
}
