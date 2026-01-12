package auth;

import com.shodrone.customermanagement.domain.CustomerRepresentative;
import com.shodrone.customermanagement.repositories.CustomerRepresentativeRepository;
import com.shodrone.infrastructure.persistence.PersistenceContext;
import com.shodrone.infrastructure.persistence.RepositoryFactory;
import com.shodrone.usermanagement.domain.ShodroneRoles;
import eapli.framework.infrastructure.authz.application.AuthenticationService;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;
import eapli.framework.infrastructure.authz.application.UserSession;
import eapli.framework.infrastructure.authz.domain.model.SystemUser;

import java.util.Optional;
import java.util.logging.Logger;
import java.util.logging.Level;

public class AuthService {
    private static final Logger LOGGER = Logger.getLogger(AuthService.class.getName());
    private final AuthenticationService authService = AuthzRegistry.authenticationService();
    private final RepositoryFactory repositoryFactory = PersistenceContext.repositories();

    public Optional<AuthPrincipal> login(String username, String password) {
        LOGGER.info("Attempting login for username: " + username);
        
        // First authenticate with the system
        Optional<UserSession> userSessionOpt = authService.authenticate(username, password, ShodroneRoles.REPRESENTATIVE);

        if (userSessionOpt.isPresent()) {
            SystemUser systemUser = userSessionOpt.get().authenticatedUser();
            LOGGER.info("User authenticated successfully. System User ID: " + systemUser.identity() + 
                       ", Username: " + systemUser.username());

            // Then verify if the user is a CustomerRepresentative
            CustomerRepresentativeRepository repRepo = repositoryFactory.customerRepresentative();

            // Check if the user exists as a CustomerRepresentative
            if (repRepo.existsBySystemUser(systemUser)) {
                LOGGER.info("User exists as CustomerRepresentative");
                
                // Get all active representatives and find the one matching our user
                for (CustomerRepresentative rep : repRepo.findAllActive()) {
                    LOGGER.info("Checking representative: " + rep.user().identity() + 
                               " against system user: " + systemUser.identity());
                    
                    if (rep.user().equals(systemUser)) {
                        LOGGER.info("Found matching representative");
                        // Return the authenticated principal with both username and system user ID
                        AuthPrincipal principal = new AuthPrincipal(
                                systemUser.identity().toString(), // Use system user ID
                                systemUser.username().toString()
                        );
                        LOGGER.info("Created AuthPrincipal with userId: " + principal.userId() + 
                                  " and username: " + principal.username());
                        return Optional.of(principal);
                    }
                }
                LOGGER.warning("No matching representative found for system user");
            } else {
                LOGGER.warning("User is not a CustomerRepresentative");
            }
        } else {
            LOGGER.warning("Authentication failed for username: " + username);
        }
        return Optional.empty();
    }
}