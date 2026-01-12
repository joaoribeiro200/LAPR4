package com.shodrone.showProposalManagement.application;
import com.shodrone.showProposalManagement.domain.ShowProposal;
import com.shodrone.showProposalManagement.dto.ShowProposalDTO;

public interface CreateShowProposalUseCase {
    ShowProposal createShowProposal(ShowProposalDTO dto);
}