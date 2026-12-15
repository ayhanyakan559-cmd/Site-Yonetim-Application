/*
Name(s) Surname(s) : Ayhan Yakan, Mustafa Ege Türker, Nazife Kaya
Student No(s)#     : 241805017, 241805034, 241805082
General Comments   : Associative entity linking a Person's dated stay in a Unit (D04, BR05-BR07).
*/
package tr.edu.adu.cse305.siteyonetim.domain;

import java.time.LocalDate;

/**
 * Records a {@link Person}'s residence period in a {@link Unit} without overwriting history (D04, BR07).
 */
public class Residency extends DatedPeriod {
    private final Person person;
    private final Unit unit;

    Residency(Person person, Unit unit, LocalDate startDate, LocalDate endDate) {
        super(startDate, endDate);
        this.person = person;
        this.unit = unit;
    }

    public Person getPerson() {
        return person;
    }

    public Unit getUnit() {
        return unit;
    }

    @Override
    public String toString() {
        return person.getFullName() + " in " + unit.getUnitCode();
    }
}
