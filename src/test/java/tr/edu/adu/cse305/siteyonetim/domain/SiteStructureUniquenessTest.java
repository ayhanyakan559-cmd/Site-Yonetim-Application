/*
Name(s) Surname(s) : Ayhan Yakan, Mustafa Ege Türker, Nazife Kaya
Student No(s)#     : 241805017, 241805034, 241805082
General Comments   : JUnit 5 TDD tests verifying site, block, and unit uniqueness invariants (US03-US05, D01-D02, BR08).
*/
package tr.edu.adu.cse305.siteyonetim.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SiteStructureUniquenessTest {

    @Test
    void br08_blockLabelMustBeUniqueWithinSameSite_caseInsensitive() {
        ResidentialSite site = new ResidentialSite("Example Residential Complex", "Aydın");
        Block blockA = site.addBlock("a");

        assertEquals("A", blockA.getBlockLabel());
        assertEquals(1, site.getBlocks().size());

        DomainValidationException ex = assertThrows(
                DomainValidationException.class,
                () -> site.addBlock("A")
        );
        assertEquals("BR08", ex.getRuleCode());
    }

    @Test
    void br08_unitNumberMustBeUniqueWithinSameBlock_butAllowedAcrossDifferentBlocks() {
        ResidentialSite site = new ResidentialSite("Example Residential Complex", "Aydın");
        Block blockA = site.addBlock("A");
        Block blockB = site.addBlock("B");

        Unit a12 = blockA.addUnit(12, 3);
        Unit b12 = blockB.addUnit(12, 3);

        assertEquals("A-12", a12.getUnitCode());
        assertEquals("B-12", b12.getUnitCode());
        assertEquals(site, a12.getSite());

        DomainValidationException ex = assertThrows(
                DomainValidationException.class,
                () -> blockA.addUnit(12, 4)
        );
        assertEquals("BR08", ex.getRuleCode());
    }

    @Test
    void d01_d02_rejectsBlankSiteDetailsAndNonPositiveUnitNumbers() {
        assertThrows(DomainValidationException.class, () -> new ResidentialSite(" ", "Aydın"));
        assertThrows(DomainValidationException.class, () -> new ResidentialSite("Site", ""));

        ResidentialSite site = new ResidentialSite("Example Residential Complex", "Aydın");
        assertThrows(DomainValidationException.class, () -> site.addBlock("  "));

        Block blockA = site.addBlock("A");
        assertThrows(DomainValidationException.class, () -> blockA.addUnit(0, 1));
        assertThrows(DomainValidationException.class, () -> blockA.addUnit(-3, 1));
    }
}
