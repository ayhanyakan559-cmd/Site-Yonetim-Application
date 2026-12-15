/*
Name(s) Surname(s) : Ayhan Yakan, Mustafa Ege Türker, Nazife Kaya
Student No(s)#     : 241805017, 241805034, 241805082
General Comments   : Apartment unit entity tracking occupancy and residency history (D02, D04, BR06, BR07). GRASP: Creator & Information Expert.
*/
package tr.edu.adu.cse305.siteyonetim.domain;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * Independent apartment unit inside a {@link Block} (D02).
 * <p><b>GRASP Creator &amp; Information Expert:</b> Records {@link Residency} instances and evaluates occupancy.</p>
 */
public class Unit {
    private final Block block;
    private final int unitNumber;
    private final int floorNumber;
    private final List<Residency> residencies = new ArrayList<>();

    Unit(Block block, int unitNumber, int floorNumber) {
        this.block = block;
        this.unitNumber = unitNumber;
        this.floorNumber = floorNumber;
    }

    public Block getBlock() {
        return block;
    }

    public ResidentialSite getSite() {
        return block.getSite();
    }

    public int getUnitNumber() {
        return unitNumber;
    }

    public int getFloorNumber() {
        return floorNumber;
    }

    public String getUnitCode() {
        return String.format(Locale.ROOT, "%s-%02d", block.getBlockLabel(), unitNumber);
    }

    public Residency recordResidency(Person person, LocalDate startDate, LocalDate endDate) {
        if (person == null) {
            throw new DomainValidationException("D04", "Resident person is required.");
        }
        Residency candidate = new Residency(person, this, startDate, endDate);
        boolean overlappingSamePerson = residencies.stream()
                .anyMatch(existing -> existing.getPerson().equals(person) && existing.overlaps(startDate, endDate));
        if (overlappingSamePerson) {
            throw new DomainValidationException(
                    "BR06",
                    person.getFullName() + " already has an overlapping residency in " + getUnitCode() + "."
            );
        }
        residencies.add(candidate);
        person.internalAddResidency(candidate);
        return candidate;
    }

    public List<Residency> getResidencies() {
        return Collections.unmodifiableList(residencies);
    }

    public List<Residency> getActiveResidencies(LocalDate on) {
        return residencies.stream()
                .filter(r -> r.isActiveOn(on))
                .toList();
    }

    public boolean isOccupied(LocalDate on) {
        return residencies.stream().anyMatch(r -> r.isActiveOn(on));
    }

    @Override
    public String toString() {
        return getUnitCode();
    }
}
