import com.shodrone.LoginUI;
import com.shodrone.ShodroneBaseApplication;
import com.shodrone.backoffice.authz.AuthenticationCredentialHandler;
import com.shodrone.infrastructure.persistence.PersistenceContext;
import com.shodrone.presentation.MainMenu;
import com.shodrone.usermanagement.domain.ShodronePasswordPolicy;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;
import eapli.framework.infrastructure.authz.domain.model.PlainTextEncoder;
import eapli.framework.infrastructure.pubsub.EventDispatcher;

@SuppressWarnings("squid:S106")
public final class  BackofficeBaseApplication extends ShodroneBaseApplication {

    /**
     * avoid instantiation of this class.
     */
    private BackofficeBaseApplication() {
    }

    /**
     * @param args
     * the command line arguments
     */
    public static void main(final String[] args) {

        new BackofficeBaseApplication().run(args);
    }

    @Override
    protected void doMain(final String[] args) {
        // login and go to main menu
        final boolean authenticated = new LoginUI(new AuthenticationCredentialHandler()).show();
        if (authenticated) {
            // go to main menu
            final var menu = new MainMenu();
            menu.mainLoop();
        }
    }

    @Override
    protected String appTitle() {
        return "Shodrone Back Office";
    }

    @Override
    protected String appGoodbye() {
        return "Shodrone Back Office";
    }

    @Override
    protected void configureAuthz() {
        AuthzRegistry.configure(PersistenceContext.repositories().users(), new ShodronePasswordPolicy(),
                new PlainTextEncoder());
    }

    @SuppressWarnings("unchecked")
    @Override
    protected void doSetupEventHandlers(final EventDispatcher dispatcher) {

    }
}
