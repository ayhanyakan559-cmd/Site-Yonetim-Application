/*
Name(s) Surname(s) : Ayhan Yakan, Mustafa Ege Türker, Nazife Kaya
Student No(s)#     : 241805017, 241805034, 241805082
General Comments   : In-memory implementation of SiteRepository supporting deterministic Sprint #1 tests and CLI runs. GRASP: Pure Fabrication.
*/
package tr.edu.adu.cse305.siteyonetim.repository;

import tr.edu.adu.cse305.siteyonetim.domain.Person;
import tr.edu.adu.cse305.siteyonetim.domain.ResidentialSite;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

/**
 * Thread-safe in-memory storage implementing {@link SiteRepository}.
 * <p><b>GRASP Pure Fabrication:</b> Artificial persistence object created to keep domain entities focused and testable.</p>
 */
public class InMemorySiteRepository implements SiteRepository {
    private final Map<String, ResidentialSite> sitesByName = new LinkedHashMap<>();
    private final Map<String, Person> peopleByName = new LinkedHashMap<>();

    private static String normalizeKey(String name) {
        return name == null ? "" : name.trim().toLowerCase(Locale.ROOT);
    }

    @Override
    public synchronized void saveSite(ResidentialSite site) {
        if (site != null) {
            sitesByName.put(normalizeKey(site.getSiteName()), site);
        }
    }

    @Override
    public synchronized Optional<ResidentialSite> findSiteByName(String siteName) {
        return Optional.ofNullable(sitesByName.get(normalizeKey(siteName)));
    }

    @Override
    public synchronized List<ResidentialSite> findAllSites() {
        return List.copyOf(sitesByName.values());
    }

    @Override
    public synchronized void savePerson(Person person) {
        if (person != null) {
            peopleByName.put(normalizeKey(person.getFullName()), person);
        }
    }

    @Override
    public synchronized Optional<Person> findPersonByFullName(String fullName) {
        return Optional.ofNullable(peopleByName.get(normalizeKey(fullName)));
    }

    @Override
    public synchronized List<Person> findAllPeople() {
        return new ArrayList<>(peopleByName.values());
    }
}
