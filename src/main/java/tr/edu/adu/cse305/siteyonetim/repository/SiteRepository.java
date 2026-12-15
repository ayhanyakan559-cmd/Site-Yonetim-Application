/*
Name(s) Surname(s) : Ayhan Yakan, Mustafa Ege Türker, Nazife Kaya
Student No(s)#     : 241805017, 241805034, 241805082
General Comments   : Repository interface decoupling application controller from storage implementation. GRASP: Indirection & Low Coupling.
*/
package tr.edu.adu.cse305.siteyonetim.repository;

import tr.edu.adu.cse305.siteyonetim.domain.Person;
import tr.edu.adu.cse305.siteyonetim.domain.ResidentialSite;

import java.util.List;
import java.util.Optional;

/**
 * Persistence abstraction for residential sites and people.
 * <p><b>GRASP Indirection &amp; Low Coupling:</b> Isolates {@code SiteManagementController} from storage details.</p>
 */
public interface SiteRepository {
    void saveSite(ResidentialSite site);

    Optional<ResidentialSite> findSiteByName(String siteName);

    List<ResidentialSite> findAllSites();

    void savePerson(Person person);

    Optional<Person> findPersonByFullName(String fullName);

    List<Person> findAllPeople();
}
