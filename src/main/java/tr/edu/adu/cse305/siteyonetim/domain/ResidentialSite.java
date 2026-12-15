/*
Name(s) Surname(s) : Ayhan Yakan, Mustafa Ege Türker, Nazife Kaya
Student No(s)#     : 241805017, 241805034, 241805082
General Comments   : Aggregate root for a residential complex managing blocks and single-active-manager history (D01, D05, BR08, BR13). GRASP: Creator & Information Expert.
*/
package tr.edu.adu.cse305.siteyonetim.domain;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * Aggregate root representing a managed residential complex (D01).
 * <p><b>GRASP Creator:</b> Creates and composes {@link Block} and {@link ManagementAssignment} instances.</p>
 */
public class ResidentialSite {
    private String siteName;
    private String address;
    private final List<Block> blocks = new ArrayList<>();
    private final List<ManagementAssignment> managementAssignments = new ArrayList<>();
    private final List<Announcement> announcements = new ArrayList<>();

    public ResidentialSite(String siteName, String address) {
        updateDetails(siteName, address);
    }

    public void updateDetails(String siteName, String address) {
        if (siteName == null || siteName.trim().isEmpty()) {
            throw new DomainValidationException("D01", "Site name is required.");
        }
        if (address == null || address.trim().isEmpty()) {
            throw new DomainValidationException("D01", "Site address is required.");
        }
        this.siteName = siteName.trim();
        this.address = address.trim();
    }

    public String getSiteName() {
        return siteName;
    }

    public String getAddress() {
        return address;
    }

    public Block addBlock(String blockLabel) {
        if (blockLabel == null || blockLabel.trim().isEmpty()) {
            throw new DomainValidationException("BR08", "Block label is required.");
        }
        String normalized = blockLabel.trim().toUpperCase(Locale.ROOT);
        boolean duplicate = blocks.stream()
                .anyMatch(b -> b.getBlockLabel().equals(normalized));
        if (duplicate) {
            throw new DomainValidationException(
                    "BR08",
                    "Block label '" + normalized + "' already exists in site '" + siteName + "'."
            );
        }
        Block block = new Block(this, normalized);
        blocks.add(block);
        return block;
    }

    public List<Block> getBlocks() {
        return Collections.unmodifiableList(blocks);
    }

    public Optional<Block> findBlock(String blockLabel) {
        if (blockLabel == null) {
            return Optional.empty();
        }
        String normalized = blockLabel.trim().toUpperCase(Locale.ROOT);
        return blocks.stream()
                .filter(b -> b.getBlockLabel().equals(normalized))
                .findFirst();
    }

    public ManagementAssignment assignManager(Person person, LocalDate startDate, LocalDate endDate) {
        if (person == null) {
            throw new DomainValidationException("D05", "Manager person is required.");
        }
        ManagementAssignment candidate = new ManagementAssignment(person, this, startDate, endDate);
        boolean overlapsExisting = managementAssignments.stream()
                .anyMatch(existing -> existing.overlaps(startDate, endDate));
        if (overlapsExisting) {
            throw new DomainValidationException(
                    "BR13",
                    "Another management assignment overlaps this period. End the current assignment first."
            );
        }
        managementAssignments.add(candidate);
        person.internalAddManagementAssignment(candidate);
        return candidate;
    }

    public List<ManagementAssignment> getManagementAssignments() {
        return Collections.unmodifiableList(managementAssignments);
    }

    public Optional<ManagementAssignment> getActiveAssignment(LocalDate on) {
        return managementAssignments.stream()
                .filter(a -> a.isActiveOn(on))
                .findFirst();
    }

    public Optional<Person> getActiveManager(LocalDate on) {
        return getActiveAssignment(on).map(ManagementAssignment::getPerson);
    }

    public Announcement publishAnnouncement(
            Person author,
            String title,
            String message,
            LocalDate publicationDate
    ) {
        Announcement announcement = new Announcement(this, author, title, message, publicationDate);
        announcements.add(announcement);
        return announcement;
    }

    public List<Announcement> getAnnouncements() {
        return Collections.unmodifiableList(announcements);
    }

    @Override
    public String toString() {
        return siteName;
    }
}
