/*
Name(s) Surname(s) : Ayhan Yakan, Mustafa Ege Türker, Nazife Kaya
Student No(s)#     : 241805017, 241805034, 241805082
General Comments   : Site-wide announcement entity authored strictly by the active site manager (D09, BR12).
*/
package tr.edu.adu.cse305.siteyonetim.domain;

import java.time.LocalDate;

/**
 * Broadcast communication published to all current residents of a {@link ResidentialSite} (D09, BR12).
 */
public class Announcement {
    private final ResidentialSite site;
    private final Person author;
    private final String title;
    private final String message;
    private final LocalDate publicationDate;

    Announcement(ResidentialSite site, Person author, String title, String message, LocalDate publicationDate) {
        if (site == null) {
            throw new DomainValidationException("D09", "Site is required for an announcement.");
        }
        if (author == null || publicationDate == null || !author.manages(site, publicationDate)) {
            throw new UnauthorizedActionException(
                    "BR12",
                    "Only the site's active manager can publish announcements."
            );
        }
        if (title == null || title.trim().isEmpty()) {
            throw new DomainValidationException("D09", "Announcement title is required.");
        }
        if (message == null || message.trim().isEmpty()) {
            throw new DomainValidationException("D09", "Announcement message is required.");
        }
        this.site = site;
        this.author = author;
        this.title = title.trim();
        this.message = message.trim();
        this.publicationDate = publicationDate;
    }

    public ResidentialSite getSite() {
        return site;
    }

    public Person getAuthor() {
        return author;
    }

    public String getTitle() {
        return title;
    }

    public String getMessage() {
        return message;
    }

    public LocalDate getPublicationDate() {
        return publicationDate;
    }

    @Override
    public String toString() {
        return "[" + publicationDate + "] " + title;
    }
}
