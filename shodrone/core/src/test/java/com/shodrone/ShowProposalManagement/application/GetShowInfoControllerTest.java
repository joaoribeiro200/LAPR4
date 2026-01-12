package com.shodrone.ShowProposalManagement.application;

import com.shodrone.ShowRequestMangement.domain.ShowRequest;
import com.shodrone.customermanagement.domain.Customer;
import com.shodrone.customermanagement.domain.CustomerRepresentative;
import com.shodrone.customermanagement.domain.valueobjects.VATNumber;
import com.shodrone.customermanagement.repositories.CustomerRepository;
import com.shodrone.showProposalManagement.application.GetShowInfoController;
import com.shodrone.showProposalManagement.domain.ShowProposal;
import com.shodrone.showProposalManagement.repository.ShowProposalRepository;
import com.shodrone.usermanagement.domain.ShodroneRoles;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import eapli.framework.infrastructure.authz.application.UserSession;
import eapli.framework.infrastructure.authz.domain.model.SystemUser;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class GetShowInfoControllerTest {

    private AuthorizationService authz;
    private ShowProposalRepository showProposalRepo;
    private CustomerRepository customerRepo;
    private GetShowInfoController controller;
    private SystemUser user;

    @BeforeEach
    void setUp() throws Exception {
        authz = mock(AuthorizationService.class);
        showProposalRepo = mock(ShowProposalRepository.class);
        customerRepo = mock(CustomerRepository.class);
        controller = new GetShowInfoController(authz, showProposalRepo, customerRepo);
        user = mock(SystemUser.class);
        UserSession session = mock(UserSession.class);
        when(authz.session()).thenReturn(Optional.of(session));
        when(session.authenticatedUser()).thenReturn(user);
    }

    private void injectField(Object target, String fieldName, Object value) throws Exception {
        Field field = target.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(target, value);
    }

    @Test
    void testGetShowInfo_ReturnsProposalsForRepresentative() {
        CustomerRepresentative rep = mock(CustomerRepresentative.class);
        when(rep.user()).thenReturn(user);

        Customer customer = mock(Customer.class);
        when(customer.representatives()).thenReturn(List.of(rep));
        when(customer.vatNumber()).thenReturn(VATNumber.valueOf("VAT123"));
        when(customerRepo.findAll()).thenReturn(List.of(customer));

        ShowRequest showRequest = mock(ShowRequest.class);
        when(showRequest.getVatCostumer()).thenReturn(VATNumber.valueOf("VAT123"));

        ShowProposal proposal = mock(ShowProposal.class);
        when(proposal.originatingShowRequest()).thenReturn(showRequest);
        when(showProposalRepo.findAll()).thenReturn(List.of(proposal));

        Iterable<ShowProposal> result = controller.GetShowInfo();

        List<ShowProposal> resultList = new ArrayList<>();
        result.forEach(resultList::add);
        assertEquals(1, resultList.size());
        assertEquals(proposal, resultList.get(0));
        verify(authz).ensureAuthenticatedUserHasAnyOf(ShodroneRoles.REPRESENTATIVE);
    }

    @Test
    void testGetShowInfo_ReturnsEmptyIfNoCustomerFound() {
        when(customerRepo.findAll()).thenReturn(Collections.emptyList());
        Iterable<ShowProposal> result = controller.GetShowInfo();
        assertFalse(result.iterator().hasNext());
    }

    @Test
    void testGetShowInfo_ReturnsEmptyIfNoProposalsMatch() {
        CustomerRepresentative rep = mock(CustomerRepresentative.class);
        when(rep.user()).thenReturn(user);

        Customer customer = mock(Customer.class);
        when(customer.representatives()).thenReturn(List.of(rep));
        when(customer.vatNumber()).thenReturn(VATNumber.valueOf("VAT123"));
        when(customerRepo.findAll()).thenReturn(List.of(customer));

        ShowProposal proposal = mock(ShowProposal.class);
        ShowRequest showRequest = mock(ShowRequest.class);
        when(showRequest.getVatCostumer()).thenReturn(VATNumber.valueOf("OTHER_VAT"));
        when(proposal.originatingShowRequest()).thenReturn(showRequest);
        when(showProposalRepo.findAll()).thenReturn(List.of(proposal));

        Iterable<ShowProposal> result = controller.GetShowInfo();
        assertFalse(result.iterator().hasNext());
    }
}