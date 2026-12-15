/*
Name(s) Surname(s) : Ayhan Yakan, Mustafa Ege Türker, Nazife Kaya
Student No(s)#     : 241805017, 241805034, 241805082
General Comments   : Block entity belonging to a ResidentialSite and enforcing unique unit numbers (D01, D02, BR08). GRASP: Creator.
*/
package tr.edu.adu.cse305.siteyonetim.domain;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * Physical building block within a {@link ResidentialSite} (D01, D02).
 * <p><b>GRASP Creator:</b> Composes {@link Unit} instances and enforces unique unit numbering (BR08).</p>
 */
public class Block {
    private final ResidentialSite site;
    private final String blockLabel;
    private final List<Unit> units = new ArrayList<>();

    Block(ResidentialSite site, String blockLabel) {
        this.site = site;
        this.blockLabel = blockLabel;
    }

    public ResidentialSite getSite() {
        return site;
    }

    public String getBlockLabel() {
        return blockLabel;
    }

    public Unit addUnit(int unitNumber, int floorNumber) {
        if (unitNumber <= 0) {
            throw new DomainValidationException("D02", "Unit number must be positive.");
        }
        boolean duplicate = units.stream()
                .anyMatch(u -> u.getUnitNumber() == unitNumber);
        if (duplicate) {
            throw new DomainValidationException(
                    "BR08",
                    "Unit number " + unitNumber + " already exists in Block " + blockLabel + "."
            );
        }
        Unit unit = new Unit(this, unitNumber, floorNumber);
        units.add(unit);
        return unit;
    }

    public List<Unit> getUnits() {
        return Collections.unmodifiableList(units);
    }

    public Optional<Unit> findUnit(int unitNumber) {
        return units.stream()
                .filter(u -> u.getUnitNumber() == unitNumber)
                .findFirst();
    }

    @Override
    public String toString() {
        return "Block " + blockLabel;
    }
}
