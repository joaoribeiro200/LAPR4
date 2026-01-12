package com.shodrone.presentation;

import com.shodrone.backoffice.Application;
import com.shodrone.MyUserMenu;
import com.shodrone.presentation.ShowProposal.*;
import com.shodrone.presentation.ShowRequest.EditShowRequestAction;
import com.shodrone.presentation.ShowRequest.ListShowRequestsAction;
import com.shodrone.presentation.ShowRequest.RegisterShowRequestAction;
import com.shodrone.presentation.customer.*;
import com.shodrone.presentation.drones.*;
import com.shodrone.presentation.figures.*;
import com.shodrone.presentation.users.AddUserAction;
import com.shodrone.presentation.users.ListUsersAction;
import com.shodrone.presentation.users.ToggleUserStatusAction;
import com.shodrone.usermanagement.domain.ShodroneRoles;

import eapli.framework.actions.Actions;
import eapli.framework.actions.menu.Menu;
import eapli.framework.actions.menu.MenuItem;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;
import eapli.framework.presentation.console.AbstractUI;
import eapli.framework.presentation.console.ExitWithMessageAction;
import eapli.framework.presentation.console.menu.HorizontalMenuRenderer;
import eapli.framework.presentation.console.menu.MenuItemRenderer;
import eapli.framework.presentation.console.menu.MenuRenderer;
import eapli.framework.presentation.console.menu.VerticalMenuRenderer;



/**
 *
 * Main menu UI for the Shodrone console application.
 */
public class MainMenu extends AbstractUI {

    // === Constants ===
    private static final String RETURN_LABEL = "↩ Return";
    private static final String SEPARATOR_LABEL = "--------------";

    // Top-level menu options
    private static final int EXIT_OPTION = 0;
    private static final int USERS_MENU_OPTION = 1;
    private static final int DRONE_MENU_OPTION = 2;
    private static final int FIGURE_MENU_OPTION = 3;
    private static final int CRM_MENU_OPTION = 4;
    private static final int SHOW_MENU_OPTION = 5;
    private static final int PERSONAL_MENU_OPTION = 6;


    // Drone submenu options
    private static final int DRONE_MODEL_CREATION_OPTION = 1;
    private static final int DRONE_MODEL_LISTING_OPTION = 2;
    private static final int DRONE_ADD_TO_INVENTORY_OPTION = 3;
    private static final int DRONE_REMOVE_FROM_INVENTORY_OPTION = 4;
    private static final int DRONE_LISTING_OPTION = 5;
    private static final int RECORD_DRONE_USAGE_OPTION = 6;
    private static final int REGISTER_DRONE_TYPE_OPTION = 7;


    private static final int MAINTENANCE_TYPE_CREATION_OPTION = 1;
    private static final int MAINTENANCE_RECORD_TO_DRONE_OPTION = 2;
    private static final int LIST_MAINTENANCE_HISTORY_OF_DRONE_OPTION = 3;
    private static final int LIST_DRONE_NEEDING_MAINTENANCE_OPTION = 4;
    private static final int LIST_MAINTENANCE_TYPE_OPTION = 5;
    private static final int MAINTENANCE_TYPE_EDIT_OPTION = 6;
    private static final int GENERATE_SHOW_DESCRIPTION_OPTION = 7;
    // Users submenu options
    private static final int USER_ADD_OPTION = 1;
    private static final int USER_LIST_OPTION = 2;
    private static final int USER_TOGGLE_STATUS_OPTION = 3;
    private static final int FIGURE_CATEGORY_OPTION = 2;

    private static final int SHOW_DESIGNER_ADD_FIGURE = 1;
    private static final int FIGURE_CATEGORY_CREATION = 2;
    private static final int FIGURE_CATEGORY_EDIT = 3;
    private static final int FIGURE_CATEGORY_LISTING = 4;
    private static final int FIGURE_CATEGORY_ACTIVATE_DEACTIVATE = 5;

    // CRM submenu options
    private static final int CRM_REGISTER_CUSTOMER_OPTION = 1;
    private static final int CRM_REGISTER_REP_OPTION = 2;
    private static final int CRM_ADD_REP_TO_CUSTOMER_OPTION = 3;
    private static final int CRM_DISABLE_REP_OPTION = 4;
    private static final int CRM_EDIT_REP_OPTION = 5;
    private static final int CRM_LIST_REPS_OF_CUSTOMER_OPTION = 6;
    private static final int CRM_REGISTER_SHOW_REQUEST_OPTION = 7;
    private static final int CRM_LIST_SHOW_REQUEST_OPTION = 8;
    private static final int CRM_EDIT_SHOW_REQUEST_OPTION = 9;
    private static final int CRM_CREATE_SHOW_PROPOSAL_OPTION = 10;
    private static final int CRM_ADD_VIDEO_TO_SHOW_PROPOSAL_OPTION = 11;
    private static final int CRM_LIST_SHOW_PROPOSAL_OPTION = 12;
    private static final int CRM_ADD_FIGURE_TO_SHOW_PROPOSAL_OPTION = 13;
    private static final int CRM_ADD_DRONE_CONFIGURATION_TO_SHOW_PROPOSAL_OPTION = 14;
    private static final int CRM_ACCEPT_SHOW_PROPOSAL = 15;
    private static final int CRM_SEND_SHOW_PROPOSAL_TO_CUSTOMER_OPTION =16 ;
    private static final int CRM_CONFIGURE_TEMPLATE_SHOW_PROPOSAL_OPTION = 17 ;

    private final AuthorizationService authz = AuthzRegistry.authorizationService();

    @Override
    public boolean show() {
        drawFormTitle();
        return doShow();
    }

    /**
     * @return true if the user selected the exit option
     */
    @Override
    public boolean doShow() {
        final Menu menu = buildMainMenu();
        final MenuRenderer renderer = Application.settings().isMenuLayoutHorizontal()
                ? new HorizontalMenuRenderer(menu, MenuItemRenderer.DEFAULT)
                : new VerticalMenuRenderer(menu, MenuItemRenderer.DEFAULT);
        return renderer.render();
    }

    @Override
    public String headline() {
        return authz.session()
                .map(s -> "Shodrone [@" + s.authenticatedUser().identity() + "]")
                .orElse("Shodrone [==Anonymous==]");
    }

    private Menu buildMainMenu() {
        final Menu mainMenu = new Menu();

        if (!Application.settings().isMenuLayoutHorizontal()) {
            mainMenu.addItem(MenuItem.separator(SEPARATOR_LABEL));
        }

        if (authz.isAuthenticatedUserAuthorizedTo(ShodroneRoles.POWER_USER, ShodroneRoles.ADMIN)) {
            mainMenu.addSubMenu(USERS_MENU_OPTION, buildUsersMenu());
        }

        if (authz.isAuthenticatedUserAuthorizedTo(ShodroneRoles.POWER_USER, ShodroneRoles.DRONE_TECH)) {
            final Menu droneMenu = buildDroneModelMenu();
            mainMenu.addSubMenu(DRONE_MENU_OPTION, droneMenu);
        }

        if(authz.isAuthenticatedUserAuthorizedTo(ShodroneRoles.POWER_USER, ShodroneRoles.SHOW_DESIGNER)){
            final Menu figureMenu = buildFigureCategoryMenu();
            mainMenu.addSubMenu(FIGURE_MENU_OPTION, figureMenu);
        }

        if (authz.isAuthenticatedUserAuthorizedTo(ShodroneRoles.POWER_USER, ShodroneRoles.CRM_COLLABORATOR)) {
            mainMenu.addSubMenu(CRM_MENU_OPTION, buildCustomerMenu());
            mainMenu.addSubMenu(SHOW_MENU_OPTION, buildShowMenu());

        }

        mainMenu.addSubMenu(PERSONAL_MENU_OPTION, new MyUserMenu());
        mainMenu.addItem(EXIT_OPTION, "🚪 Exit", new ExitWithMessageAction("Bye, Bye"));
        return mainMenu;
    }

    private Menu buildDroneModelMenu() {
        final Menu droneMenu = new Menu("🚁 Drone Management");
        droneMenu.addSubMenu(1, buildDroneInventoryMenu());
        droneMenu.addSubMenu(2, buildDroneMaintenanceMenu());
        droneMenu.addItem(EXIT_OPTION, RETURN_LABEL, Actions.SUCCESS);
        return droneMenu;
    }

    private Menu buildDroneInventoryMenu() {
        final Menu inventoryMenu = new Menu("📦 Drone Inventory");
        inventoryMenu.addItem(DRONE_MODEL_CREATION_OPTION, "➕ Register new drone model", new RegisterDroneModelAction());
        inventoryMenu.addItem(DRONE_MODEL_LISTING_OPTION, "📑 List drone models", new ListDroneModelsAction());
        inventoryMenu.addItem(DRONE_ADD_TO_INVENTORY_OPTION, "📥 Add drone to inventory", new AddDroneToInventoryAction());
        inventoryMenu.addItem(DRONE_REMOVE_FROM_INVENTORY_OPTION, "📤 Remove drone from inventory", new RemoveDroneFromInventoryAction());
        inventoryMenu.addItem(DRONE_LISTING_OPTION, "📋 List drones", new ListDronesAction());
        inventoryMenu.addItem(RECORD_DRONE_USAGE_OPTION, "📋 Drone Usage Options", new RecordDroneUsageAction());
        inventoryMenu.addItem(REGISTER_DRONE_TYPE_OPTION, "➕ Register Drone Type", new RegisterDroneTypeAction());
        inventoryMenu.addItem(EXIT_OPTION, RETURN_LABEL, Actions.SUCCESS);
        return inventoryMenu;
    }

    private Menu buildDroneMaintenanceMenu() {
        final Menu maintenanceMenu = new Menu("🛠 Maintenance");
        maintenanceMenu.addItem(MAINTENANCE_TYPE_CREATION_OPTION, "➕ Register new maintenance type", new RegisterMaintenanceTypeAction());
        maintenanceMenu.addItem(MAINTENANCE_RECORD_TO_DRONE_OPTION, "➕ Add maintenance record to drone", new AddMaintenanceRecordToDroneAction());
        maintenanceMenu.addItem(LIST_MAINTENANCE_HISTORY_OF_DRONE_OPTION, "📑 List maintenance history of a drone", new ListMaintenanceHistoryAction());
        maintenanceMenu.addItem(LIST_DRONE_NEEDING_MAINTENANCE_OPTION, "📑 List drones needing preventive maintenance", new ListDronesNeedingPreventiveMaintenanceAction());
        maintenanceMenu.addItem(LIST_MAINTENANCE_TYPE_OPTION, "📋 List maintenance types", new ListMaintenanceTypeAction());
        maintenanceMenu.addItem(MAINTENANCE_TYPE_EDIT_OPTION, "✏️ Edit maintenance type", new EditMaintenanceTypeAction());
        maintenanceMenu.addItem(GENERATE_SHOW_DESCRIPTION_OPTION, "📝 Generate Show Description", new GenerateShowDescriptionAction());
        maintenanceMenu.addItem(EXIT_OPTION, RETURN_LABEL, Actions.SUCCESS);
        return maintenanceMenu;
    }

    private Menu buildAdminSettingsMenu() {
        final Menu settingsMenu = new Menu("⚙ Settings");
        settingsMenu.addItem(EXIT_OPTION, RETURN_LABEL, Actions.SUCCESS);
        return settingsMenu;
    }

    private Menu buildUsersMenu() {
        final Menu usersMenu = new Menu("👥 User Management");
        usersMenu.addItem(USER_ADD_OPTION, "➕ Add User", new AddUserAction());
        usersMenu.addItem(USER_LIST_OPTION, "📋 List All Users", new ListUsersAction());
        usersMenu.addItem(USER_TOGGLE_STATUS_OPTION, "🔁 Activate/Deactivate User", new ToggleUserStatusAction());
        usersMenu.addItem(EXIT_OPTION, RETURN_LABEL, Actions.SUCCESS);
        return usersMenu;
    }
    private Menu buildFigureCategoryMenu(){
        final Menu menu = new Menu("📄 Figure Categories >");
        menu.addItem(SHOW_DESIGNER_ADD_FIGURE, "➕ Register new figure", new RegisterFigureAction());
        menu.addItem(FIGURE_CATEGORY_CREATION, "➕ Register new figure category", new RegisterFigureCategoryAction());
        menu.addItem(FIGURE_CATEGORY_EDIT, "✏️ Edit a figure category", new EditFigureCategoryAction());
        menu.addItem(FIGURE_CATEGORY_LISTING, "📋 List figure categories", new ListFigureCategoriesAction());
        menu.addItem(FIGURE_CATEGORY_ACTIVATE_DEACTIVATE, "🔁 Activate/Deactivate a figure category", new ActivateDeactivateFigureCategoryAction());
        menu.addItem(EXIT_OPTION, RETURN_LABEL, Actions.SUCCESS);
        return menu;
    }

    private Menu buildCustomerMenu() {
        final Menu crmMenu = new Menu("👥 Customer Management");
        crmMenu.addItem(CRM_REGISTER_CUSTOMER_OPTION, "➕ Register Customer", new RegisterCustomerAction());
        crmMenu.addItem(CRM_REGISTER_REP_OPTION, "📋 Register Customer Representative", new RegisterCustomerRepresentativeAction());
        crmMenu.addItem(CRM_ADD_REP_TO_CUSTOMER_OPTION, "📋 Add Customer Representative to Customer", new AddCustomerRepresentativeAction());
        crmMenu.addItem(CRM_DISABLE_REP_OPTION, "🔁 Disable Customer Representative", new DisableCustomerRepresentativeAction());
        crmMenu.addItem(CRM_EDIT_REP_OPTION, "✏️ Edit Customer Representative", new EditCustomerRepresentativeAction());
        crmMenu.addItem(CRM_LIST_REPS_OF_CUSTOMER_OPTION, "📄 List Customer Representatives of a Customer", new ListCustomerRepresentativesAction());
        crmMenu.addItem(EXIT_OPTION, RETURN_LABEL, Actions.SUCCESS);
        return crmMenu;
    }

    private Menu buildShowMenu() {
        final Menu showMenu = new Menu("🎆 Show Management");
        showMenu.addItem(CRM_REGISTER_SHOW_REQUEST_OPTION, "➕ Register Show Request", new RegisterShowRequestAction());
        showMenu.addItem(CRM_LIST_SHOW_REQUEST_OPTION, "📋 List Show Requests", new ListShowRequestsAction());
        showMenu.addItem(CRM_EDIT_SHOW_REQUEST_OPTION, "✏️ Edit Show Request", new EditShowRequestAction());
        showMenu.addItem(CRM_CREATE_SHOW_PROPOSAL_OPTION, "➕ Register Proposal", new CreateShowProposalAction());
        showMenu.addItem(CRM_ADD_VIDEO_TO_SHOW_PROPOSAL_OPTION, "🎬 Add Video to Show Proposal", new AddVideoToShowAction());
        showMenu.addItem(CRM_LIST_SHOW_PROPOSAL_OPTION, "📋 List Show Proposals", new ListShowProposalsAction());
        showMenu.addItem(CRM_ADD_FIGURE_TO_SHOW_PROPOSAL_OPTION, "➕ Add Figure to Show Proposal", new AddFigureToShowProposalAction());
        showMenu.addItem(CRM_ADD_DRONE_CONFIGURATION_TO_SHOW_PROPOSAL_OPTION, "➕ Add Drone Configuration to Show Proposal", new ConfigureDronesInProposalAction());
        showMenu.addItem(CRM_ACCEPT_SHOW_PROPOSAL, "✔\uFE0F Accept Show Proposal", new AcceptProposalAsCRMAction());
        showMenu.addItem(CRM_SEND_SHOW_PROPOSAL_TO_CUSTOMER_OPTION, "➡\uFE0F Send Show Proposal to Customer", new SendShowProposalAsCRMCToCustomerAction());
        showMenu.addItem(CRM_CONFIGURE_TEMPLATE_SHOW_PROPOSAL_OPTION, "✏️ Configure Template for Show Proposal Document to Send to Customer", new ConfigureTemplateShowProposalDocumentToCustomerAction());
        showMenu.addItem(EXIT_OPTION, RETURN_LABEL, Actions.SUCCESS);
        return showMenu;
    }


}