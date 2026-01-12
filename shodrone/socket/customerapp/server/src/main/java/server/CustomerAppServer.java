package server;

import auth.AuthService;
import auth.SessionManager;
import commands.*;
import com.shodrone.ShodroneBaseApplication;
import com.shodrone.infrastructure.persistence.PersistenceContext;
import com.shodrone.usermanagement.domain.ShodronePasswordPolicy;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;
import eapli.framework.infrastructure.authz.domain.model.PlainTextEncoder;
import eapli.framework.infrastructure.pubsub.EventDispatcher;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.net.*;

public class CustomerAppServer extends ShodroneBaseApplication {
    private static final int PORT = 9999;
    private static final Logger logger = LoggerFactory.getLogger(CustomerAppServer.class);

    private ServerSocket serverSocket;
    private volatile boolean running = false;
    private SessionManager sessionManager;
    private CommandFactory commandFactory;

    public static void main(String[] args) {
        new CustomerAppServer().run(args);
    }

    @Override
    protected void doMain(String[] args) {
        try {
            // Initialize services after framework setup
            AuthService authService = new AuthService();
            this.sessionManager = new SessionManager(authService);
            this.commandFactory = new CommandFactory(sessionManager);

            startServer();
        } catch (Exception e) {
            logger.error("Failed to start server", e);
            System.exit(1);
        }
    }

    private void startServer() throws IOException {
        serverSocket = new ServerSocket(PORT);
        running = true;

        logger.info("Customer App Server is listening on port {}", PORT);

        // Add shutdown hook
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            try {
                logger.info("Shutting down server...");
                stop();
            } catch (IOException e) {
                logger.error("Error shutting down server", e);
            }
        }));

        while (running) {
            try {
                Socket clientSocket = serverSocket.accept();
                logger.info("New client connected: {}", clientSocket.getInetAddress().getHostAddress());

                ClientHandler handler = new ClientHandler(clientSocket, commandFactory, sessionManager);
                new Thread(handler).start();

            } catch (IOException e) {
                if (running) {
                    logger.error("Error accepting client connection", e);
                }
            }
        }
    }

    public void stop() throws IOException {
        running = false;
        if (serverSocket != null && !serverSocket.isClosed()) {
            serverSocket.close();
        }
    }

    @Override
    protected String appTitle() {
        return "Shodrone Customer App Server";
    }

    @Override
    protected String appGoodbye() {
        return "Shodrone Customer App Server";
    }

    @Override
    protected void configureAuthz() {
        AuthzRegistry.configure(PersistenceContext.repositories().users(),
                new ShodronePasswordPolicy(),
                new PlainTextEncoder());
    }

    @Override
    protected void doSetupEventHandlers(EventDispatcher dispatcher) {
        // No event handlers needed for now
    }
}