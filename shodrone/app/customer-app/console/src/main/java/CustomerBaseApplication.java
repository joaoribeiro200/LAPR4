import com.shodrone.LoginUI;
import com.shodrone.ShodroneBaseApplication;
import com.shodrone.customerapp.authz.CustomerCredentialHandler;
import com.shodrone.presentation.CustomerMainMenu;
import com.shodrone.usermanagement.domain.CustomerRoles;
import eapli.framework.infrastructure.pubsub.EventDispatcher;

public class CustomerBaseApplication extends ShodroneBaseApplication {
    private static final String APP_TITLE = "Shodrone Customer Application";
    private static final String APP_GOODBYE = "Thank you for using Shodrone Customer Application!";

    @Override
    protected void configureAuthz() {
        // No special authorization configuration needed for TCP client
    }

    @Override
    protected void doMain(String[] args) {
        try {
            final LoginUI loginUI = new LoginUI(new CustomerCredentialHandler(), CustomerRoles.REPRESENTATIVE);
            if (loginUI.show()) {
                final var menu = new CustomerMainMenu();
                menu.mainLoop();
            }
        } catch (Exception e) {
            e.printStackTrace(); // Shows full error in console
            throw e;
        } finally {
            // Cleanup TCP connection when application exits
            CustomerCredentialHandler.cleanup();
        }
    }

    @Override
    protected String appTitle() {
        return APP_TITLE;
    }

    @Override
    protected String appGoodbye() {
        return APP_GOODBYE;
    }

    @Override
    protected void doSetupEventHandlers(EventDispatcher dispatcher) {
        // Setup any event handlers if needed

        // Add shutdown hook to ensure TCP connection is closed properly
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            CustomerCredentialHandler.cleanup();
        }));
    }

    public static void main(String[] args) {
        new CustomerBaseApplication().run(args);
    }
}