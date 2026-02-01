package se.miun.e2gitserver.logger;

import se.miun.e2gitserver.support.AppConfig;

import java.io.IOException;
import java.util.logging.FileHandler;
import java.util.logging.Logger;
import java.util.logging.SimpleFormatter;

/**
 * A utility class for logging in the E2GitServer application.
 * Configures logging to a file with a simple text format.
 * @author Leif Rogell
 */
public final class E2GitLogger {

    private static FileHandler fileHandler;

    /**
     * Private constructor to prevent instantiation of the logger class.
     */
    private E2GitLogger() { }

    // Initialize and configure the root logger
    static {
        try {
            String logFilePath = AppConfig.LOG_DIR + AppConfig.LOG_FILENAME;

            fileHandler = new FileHandler(logFilePath, true);
            fileHandler.setFormatter(new SimpleFormatter());

            Logger rootLogger = Logger.getLogger(E2GitLogger.class.getName());
            rootLogger.addHandler(fileHandler);
            rootLogger.setLevel(AppConfig.LOG_LEVEL);

        } catch (IOException e) {
            System.err.println("Logging initialization failed: " + e.getMessage());
        }
    }

    /**
     * Gets a logger instance for the specified class.
     * @param clazz the class to get the logger for
     * @return a logger configured with the specified class name and log level
     */
    public static Logger getLogger(final Class<?> clazz) {
        Logger logger = Logger.getLogger(clazz.getName());
        logger.setLevel(AppConfig.LOG_LEVEL);

        if (logger.getHandlers().length == 0) {
            logger.addHandler(fileHandler);
        }

        return logger;
    }
}
