package com.shodrone.ShowProposalManagement.domain;

import com.shodrone.dronemanagement.domain.DroneModel;
import com.shodrone.showProposalManagement.domain.ProposedDroneConfiguration;
import com.shodrone.showProposalManagement.domain.ShowProposal;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import static org.junit.jupiter.api.Assertions.*;

class ProposedDroneConfigurationTest {

    @Test
    void testConstructorAndGetters() {
        ShowProposal proposal = Mockito.mock(ShowProposal.class);
        DroneModel droneModel = Mockito.mock(DroneModel.class);

        ProposedDroneConfiguration config = new ProposedDroneConfiguration(proposal, droneModel, 5);

        assertEquals(proposal, config.getDroneModel() == null ? null : proposal);
        assertEquals(droneModel, config.getDroneModel());
        assertEquals(5, config.getQuantity());
    }

    @Test
    void testEquals_SameId() throws Exception {
        ShowProposal proposal1 = Mockito.mock(ShowProposal.class);
        DroneModel droneModel1 = Mockito.mock(DroneModel.class);
        ProposedDroneConfiguration c1 = new ProposedDroneConfiguration(proposal1, droneModel1, 3);
        ProposedDroneConfiguration c2 = new ProposedDroneConfiguration(proposal1, droneModel1, 3);

        setId(c1, 10L);
        setId(c2, 10L);

        assertEquals(c1, c2);
        assertEquals(c1.hashCode(), c2.hashCode());
    }

    @Test
    void testEquals_DifferentId() throws Exception {
        ShowProposal proposal1 = Mockito.mock(ShowProposal.class);
        DroneModel droneModel1 = Mockito.mock(DroneModel.class);
        ProposedDroneConfiguration c1 = new ProposedDroneConfiguration(proposal1, droneModel1, 3);
        ProposedDroneConfiguration c2 = new ProposedDroneConfiguration(proposal1, droneModel1, 3);

        setId(c1, 1L);
        setId(c2, 2L);

        assertNotEquals(c1, c2);
    }

    @Test
    void testEquals_SameFields_NoId() {
        ShowProposal proposal = Mockito.mock(ShowProposal.class);
        DroneModel droneModel = Mockito.mock(DroneModel.class);

        ProposedDroneConfiguration c1 = new ProposedDroneConfiguration(proposal, droneModel, 2);
        ProposedDroneConfiguration c2 = new ProposedDroneConfiguration(proposal, droneModel, 2);

        assertEquals(c1, c2);
        assertEquals(c1.hashCode(), c2.hashCode());
    }

    @Test
    void testEquals_DifferentFields() {
        ShowProposal proposal = Mockito.mock(ShowProposal.class);
        DroneModel droneModel = Mockito.mock(DroneModel.class);

        ProposedDroneConfiguration c1 = new ProposedDroneConfiguration(proposal, droneModel, 2);
        ProposedDroneConfiguration c2 = new ProposedDroneConfiguration(proposal, droneModel, 3);

        assertNotEquals(c1, c2);
    }

    @Test
    void testEquals_NullAndOtherType() {
        ShowProposal proposal = Mockito.mock(ShowProposal.class);
        DroneModel droneModel = Mockito.mock(DroneModel.class);

        ProposedDroneConfiguration c1 = new ProposedDroneConfiguration(proposal, droneModel, 2);

        assertNotEquals(c1, null);
        assertNotEquals(c1, "string");
    }

    private void setId(ProposedDroneConfiguration config, Long id) throws Exception {
        java.lang.reflect.Field field = ProposedDroneConfiguration.class.getDeclaredField("id");
        field.setAccessible(true);
        field.set(config, id);
    }
}