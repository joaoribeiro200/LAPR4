package com.shodrone;

import com.shodrone.backoffice.Application;
import eapli.framework.infrastructure.pubsub.EventDispatcher;
import eapli.framework.infrastructure.pubsub.PubSubRegistry;
import eapli.framework.infrastructure.pubsub.impl.inprocess.service.InProcessPubSub;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * A base class for all console applications, providing a template for application setup, execution, and termination.
 * <p>
 * This class uses the Template Method GoF design pattern, which allows for customizable behavior by overriding abstract methods.
 * </p>
 * <p>
 * The main responsibilities of this class include:
 * - Configuring the application (including authentication and event handling)
 * - Running the core application logic via the {@code doMain()} method
 * - Handling event dispatchers
 * - Displaying headers and footers with application details
 * </p>
 * <p>
 * <img src="template-method.svg">
 * </p>
 *
 */
@SuppressWarnings("squid:S106")
public abstract class ShodroneBaseApplication {

	// Separator string for output formatting
	protected static final String SEPARATOR_HR = "============================================";

	// Logger for capturing application logs
	private static final Logger LOGGER = LogManager.getLogger(ShodroneBaseApplication.class);

	/**
	 * Starts the application by configuring, setting up event handlers,
	 * running the core logic, and printing the footer.
	 *
	 * This method also ensures proper shutdown and logging in case of errors.
	 *
	 * @param args Command line arguments for the application
	 */
	public void run(final String[] args) {
		configure();  // Configure the application settings

		printHeader();  // Print the header details

		try {
			setupEventHandlers();  // Setup event handlers for pub/sub

			doMain(args);  // Execute the main application logic

			printFooter();  // Print the footer
		} catch (final Exception e) {
			System.out.println("\n" + SEPARATOR_HR);
			System.out.println("Oops! Something unexpected has happened. The application will terminate.");
			System.out.println("Please check the logs for more details.\n");
			LOGGER.error(e);
		} finally {
			clearEventHandlers();  // Cleanup event handlers and shutdown pub/sub dispatcher
		}

		// Exit the application, closing all threads
		System.exit(0);
	}

	/**
	 * Prints the footer with the goodbye message and a separator line.
	 */
	protected void printFooter() {
		System.out.println("\n" + SEPARATOR_HR);
		System.out.println(appGoodbye());  // Display the application's goodbye message
		System.out.println(SEPARATOR_HR);
		System.out.println("\nThank you for using the application! Have a great day!");
	}

	/**
	 * Prints the header with the application's title, version, and copyright.
	 */
	protected void printHeader() {
		System.out.println(SEPARATOR_HR);
		System.out.println("Welcome to: " + appTitle());  // Display app title
		System.out.println("Version: " + Application.VERSION);  // Display app version
		System.out.println(Application.COPYRIGHT);  // Display app copyright
		System.out.println(SEPARATOR_HR);
	}

	/**
	 * Cleans up event handlers and shuts down the pub/sub dispatcher.
	 */
	private final void clearEventHandlers() {
		try {
			doClearEventHandlers(PubSubRegistry.dispatcher());  // Custom cleanup logic (if any)

			PubSubRegistry.dispatcher().shutdown();  // Shutdown the pub/sub dispatcher
		} catch (final Exception e) {
			LOGGER.error("Unable to cleanup event handlers", e);  // Log any cleanup errors
		}
	}

	/**
	 * Sets up the event handlers for the pub/sub system.
	 */
	private final void setupEventHandlers() {
		doSetupEventHandlers(PubSubRegistry.dispatcher());  // Custom event handler setup logic
	}

	/**
	 * Configures the application, including authentication and pub/sub.
	 * This method is called at the start of the application run.
	 */
	protected void configure() {
		configureAuthz();  // Configure authentication

		configurePubSub();  // Configure pub/sub system
	}

	/**
	 * Configures the pub/sub system, initializing the dispatcher and publisher.
	 */
	protected void configurePubSub() {
		PubSubRegistry.configure(InProcessPubSub.dispatcher(), InProcessPubSub.publisher());  // Configure pub/sub to use in-process dispatcher
	}

	/**
	 * Configures authentication settings. This method should be implemented by subclasses.
	 */
	protected abstract void configureAuthz();

	/**
	 * Executes the core application logic. This method should be implemented by subclasses
	 * to define the main functionality of the application.
	 *
	 * @param args Command line arguments passed to the application
	 */
	protected abstract void doMain(final String[] args);

	/**
	 * Returns the application title. This method should be implemented by subclasses
	 * to provide the title of the application.
	 *
	 * @return the title of the application
	 */
	protected abstract String appTitle();

	/**
	 * Returns the application's goodbye message. This method should be implemented by subclasses
	 * to provide a custom goodbye message.
	 *
	 * @return the goodbye message to be displayed at the end of the application run
	 */
	protected abstract String appGoodbye();

	/**
	 * Cleans up any event handlers. This method can be overridden by subclasses to provide
	 * custom event handler cleanup logic.
	 *
	 * @param dispatcher the event dispatcher
	 */
	protected void doClearEventHandlers(final EventDispatcher dispatcher) {
		// Default implementation does nothing
	}

	/**
	 * Sets up event handlers for the application. This method can be overridden by subclasses
	 * to provide custom event handler setup logic.
	 *
	 * @param dispatcher the event dispatcher
	 */
	protected abstract void doSetupEventHandlers(EventDispatcher dispatcher);
}
