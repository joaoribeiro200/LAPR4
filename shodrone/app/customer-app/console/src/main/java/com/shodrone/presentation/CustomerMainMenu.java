package com.shodrone.presentation;

import com.shodrone.customerapp.Application;
import com.shodrone.customerapp.authz.CustomerCredentialHandler;
import com.shodrone.presentation.proposal.AcceptRejectProposalAction;
import com.shodrone.presentation.proposal.CheckShowsDatesAction;
import com.shodrone.presentation.proposal.GetShowInfoAction;
import com.shodrone.presentation.proposal.AnalyzeProposalAction;
import com.shodrone.presentation.proposal.ProposalNotificationService;
import eapli.framework.actions.Actions;
import eapli.framework.actions.menu.Menu;
import eapli.framework.actions.menu.MenuItem;

import eapli.framework.presentation.console.AbstractUI;
import eapli.framework.presentation.console.ExitWithMessageAction;
import eapli.framework.presentation.console.menu.HorizontalMenuRenderer;
import eapli.framework.presentation.console.menu.MenuItemRenderer;
import eapli.framework.presentation.console.menu.MenuRenderer;
import eapli.framework.presentation.console.menu.VerticalMenuRenderer;
import server.TcpServerClient;

public class CustomerMainMenu extends AbstractUI {    // === Constants ===
    private static final String RETURN_LABEL = "↩ Return";
    private static final String SEPARATOR_LABEL = "--------------";
      // Top-level menu options
    private static final int EXIT_OPTION = 0;
    private static final int PROFILE_MENU_OPTION = 1;
    private static final int PROPOSAL_MENU_OPTION = 2;
    private static final int ANALYZE_PROPOSAL_OPTION = 3;
    private static final int SHOW_INFO_OPTION = 4;
    private static final int CHECK_SHOWS_DATES_OPTION = 5;

    // Profile submenu options
    private static final int VIEW_PROFILE_OPTION = 1;

    private final TcpServerClient tcpClient;
    private final ProposalNotificationService notificationService;

    public CustomerMainMenu() {
        this.tcpClient = new TcpServerClient();
        if (!tcpClient.connect()) {
            System.out.println("Error: Could not connect to server. Please try again later.");
            System.exit(1);
        }
        this.notificationService = new ProposalNotificationService(tcpClient);
        this.notificationService.start();
    }

    @Override
    public boolean show() {
        drawFormTitle();
        return doShow();
    }

    @Override
    public boolean doShow() {
        final Menu menu = buildMainMenu();
        final MenuRenderer renderer = Application.settings().isMenuLayoutHorizontal()
                ? new HorizontalMenuRenderer(menu, MenuItemRenderer.DEFAULT)
                : new VerticalMenuRenderer(menu, MenuItemRenderer.DEFAULT);
        boolean result = renderer.render();

        /**if (!result) {
            notificationService.stop();
        }*/

        return result;
    }

    @Override
    public String headline() {
        return "Shodrone Customer";
    }

    private Menu buildMainMenu() {
        final Menu mainMenu = new Menu();

        if (!Application.settings().isMenuLayoutHorizontal()) {
            mainMenu.addItem(MenuItem.separator(SEPARATOR_LABEL));
        }

        mainMenu.addItem(PROPOSAL_MENU_OPTION,
                "📄 Accept/Reject Proposals [🔔 " + notificationService.getPendingCount() + " new]",
                new AcceptRejectProposalAction(tcpClient, notificationService));
        mainMenu.addItem(ANALYZE_PROPOSAL_OPTION, "🔍 Analyze Proposal", new AnalyzeProposalAction(tcpClient));
        mainMenu.addItem(SHOW_INFO_OPTION, "📺 Show Info", new GetShowInfoAction(tcpClient));
        mainMenu.addItem(CHECK_SHOWS_DATES_OPTION, "📅 Check Shows Dates", new CheckShowsDatesAction(tcpClient));
        mainMenu.addItem(EXIT_OPTION, "🚪 Exit", new ExitWithMessageAction("Bye, Bye"));
        return mainMenu;
    }

    @Override
    protected void finalize() throws Throwable {
        if (tcpClient != null) {
            tcpClient.disconnect();
        }
        super.finalize();
    }
}