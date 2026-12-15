/*
Name(s) Surname(s) : Ayhan Yakan, Mustafa Ege Türker, Nazife Kaya
Student No(s)#     : 241805017, 241805034, 241805082
General Comments   : Person domain entity with contact validation and independent resident/manager role queries (D03, BR07). GRASP: Information Expert.
*/
package tr.edu.adu.cse305.siteyonetim.domain;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Represents a physical person who may hold independent resident and/or manager assignments (D03, BR07).
 * <p><b>GRASP Information Expert:</b> Knows its active residencies and managed sites on any date.</p>
 */
public class Person {
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

    private final String fullName;
    private String telephone;
    private String email;
    private final List<Residency> residencies = new ArrayList<>();
    private final List<ManagementAssignment> managementAssignments = new ArrayList<>();

    public Person(String fullName, String telephone, String email) {
        if (fullName == null || fullName.trim().isEmpty()) {
            throw new DomainValidationException("D03", "Full name is required.");
        }
        this.fullName = fullName.trim();
        this.telephone = normalizeText(telephone);
        this.email = validateEmail(email);
    }

    private static String normalizeText(String value) {
        return value == null ? "" : value.trim();
    }

    private static String validateEmail(String value) {
        String normalized = normalizeText(value);
        if (!normalized.isEmpty() && !EMAIL_PATTERN.matcher(normalized).matches()) {
            throw new DomainValidationException("D03", "Invalid email format: " + normalized);
        }
        return normalized;
    }

    public String getFullName() {
        return fullName;
    }

    public String getTelephone() {
        return telephone;
    }

    public String getEmail() {
        return email;
    }

    public void updateContactDetails(String telephone, String email) {
        this.telephone = normalizeText(telephone);
        this.email = validateEmail(email);
    }

    void internalAddResidency(Residency residency) {
        residencies.add(residency);
    }

    void internalAddManagementAssignment(ManagementAssignment assignment) {
        managementAssignments.add(assignment);
    }

    public List<Residency> getResidencies() {
        return Collections.unmodifiableList(residencies);
    }

    public List<Residency> getActiveResidencies(LocalDate on) {
        return residencies.stream()
                .filter(r -> r.isActiveOn(on))
                .toList();
    }

    public boolean residesIn(Unit unit, LocalDate on) {
        if (unit == null) {
            return false;
        }
        return residencies.stream()
                .anyMatch(r -> r.getUnit().equals(unit) && r.isActiveOn(on));
    }

    public List<ManagementAssignment> getManagementAssignments() {
        return Collections.unmodifiableList(managementAssignments);
    }

    public boolean manages(ResidentialSite site, LocalDate on) {
        if (site == null) {
            return false;
        }
        return managementAssignments.stream()
                .anyMatch(a -> a.getSite().equals(site) && a.isActiveOn(on));
    }

    @Override
    public String toString() {
        return fullName;
    }
}
