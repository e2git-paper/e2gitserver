package se.miun.e2gitserver.commands.login;

import se.miun.e2gitserver.commands.BaseCommand;
import se.miun.e2gitserver.commands.database.CheckAuthorization;
import se.miun.e2gitserver.user.UserCredentials;
import se.miun.e2gitserver.logger.E2GitLogger;
import se.miun.e2gitserver.support.AppConfig;

import java.util.Map;
import java.util.function.Function;
import java.util.logging.Logger;

/**
 * Abstract base class for handling login-related commands.
 * This class provides common functionality for processing login commands,
 * including checking authorization and processing results.
 * @author Leif Rogell
 */
public abstract class BaseCommandLogin extends BaseCommand {

    private final Logger LOGGER = E2GitLogger.getLogger(this.getClass());
    protected CheckAuthorization checkAuthorization = new CheckAuthorization();

    /**
     * Adds a value to the result map based on a successful command execution.
     * If the provided map contains a success command, it processes the value
     * using the provided value processor and adds it to the result map.
     * @param result the result map to add the processed value to
     * @param map the map containing command results
     * @param key the key to be added to the result map
     * @param valueProcessor a function to process the value based on user credentials
     * @param credentials the user's credentials used for processing the value
     */
    protected void addToResult(final Map<String, String> result,
                               final Map<String, String> map,
                               final String key,
                               final Function<String, String> valueProcessor,
                               final UserCredentials credentials) {
        if (map.containsKey(AppConfig.COMMAND_SUCCESS)) {
            result.put(key, valueProcessor.apply(credentials.getEncPrivRsaJson()));
        }
    }
}
