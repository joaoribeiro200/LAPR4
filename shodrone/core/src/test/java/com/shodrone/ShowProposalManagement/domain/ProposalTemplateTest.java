package com.shodrone.ShowProposalManagement.domain;

import com.shodrone.showProposalManagement.domain.ProposalTemplate;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ProposalTemplateTest {

    @Test
    void testConstructorAndGetters() {
        ProposalTemplate template = new ProposalTemplate("template1", "conteudo");
        assertEquals("template1", template.getTemplateName());
        assertEquals("conteudo", template.getTemplateContent());
        assertNull(template.getId());
    }

    @Test
    void testEqualsAndHashCode_SameId() {
        ProposalTemplate t1 = new ProposalTemplate("t1", "c1");
        ProposalTemplate t2 = new ProposalTemplate("t2", "c2");

        setId(t1, 1L);
        setId(t2, 1L);

        assertEquals(t1, t2);
        assertEquals(t1.hashCode(), t2.hashCode());
    }

    @Test
    void testEquals_DifferentId() {
        ProposalTemplate t1 = new ProposalTemplate("t1", "c1");
        ProposalTemplate t2 = new ProposalTemplate("t2", "c2");
        setId(t1, 1L);
        setId(t2, 2L);

        assertNotEquals(t1, t2);
    }

    @Test
    void testSameAs_SameId() {
        ProposalTemplate t1 = new ProposalTemplate("t1", "c1");
        ProposalTemplate t2 = new ProposalTemplate("t2", "c2");
        setId(t1, 1L);
        setId(t2, 1L);

        assertTrue(t1.sameAs(t2));
    }

    @Test
    void testSameAs_SameTemplateName() {
        ProposalTemplate t1 = new ProposalTemplate("nome", "c1");
        ProposalTemplate t2 = new ProposalTemplate("nome", "c2");
        setId(t1, 1L);
        setId(t2, 2L);

        assertTrue(t1.sameAs(t2));
    }

    @Test
    void testSameAs_Different() {
        ProposalTemplate t1 = new ProposalTemplate("nome1", "c1");
        ProposalTemplate t2 = new ProposalTemplate("nome2", "c2");
        setId(t1, 1L);
        setId(t2, 2L);

        assertFalse(t1.sameAs(t2));
    }

    @Test
    void testSameAs_NullOrOtherType() {
        ProposalTemplate t1 = new ProposalTemplate("nome", "c1");
        assertFalse(t1.sameAs(null));
        assertFalse(t1.sameAs("string"));
    }

    private void setId(ProposalTemplate template, Long id) {
        try {
            java.lang.reflect.Field field = ProposalTemplate.class.getDeclaredField("id");
            field.setAccessible(true);
            field.set(template, id);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}