package se.miun.e2gitserver.commands.account;

import se.miun.e2gitserver.commands.BaseCommand;
import se.miun.e2gitserver.commands.database.CheckAuthorization;
import se.miun.e2gitserver.commands.database.CheckAdminAuthorization;
import se.miun.e2gitserver.logger.E2GitLogger;
import se.miun.e2gitserver.support.AppConfig;

import java.util.Map;
import java.util.logging.Logger;

/**
 * Abstract base class for commands related to user account management.
 * It contains common functionality for checking user authorization and handling results.
 * @author Leif Rogell
 */
public abstract class BaseCommandAccount extends BaseCommand {

    private final Logger LOGGER = E2GitLogger.getLogger(this.getClass());
    protected CheckAuthorization checkAuthorization = new CheckAuthorization();
    protected CheckAdminAuthorization checkAdminAuthorization = new CheckAdminAuthorization();

    /**
     * Adds data to the result map based on the given key and data map.
     * If the data map contains a success value, it adds the value for the specified key.
     * Otherwise, it adds an error message.
     * @param result the result map to add data to
     * @param dataMap the map containing data to be added
     * @param key the key to be used for adding data
     */
    protected void addDataToResult(final Map<String, String> result,
                                   final Map<String, String> dataMap,
                                   final String key) {
        if (dataMap.containsKey(AppConfig.COMMAND_SUCCESS)) {
            result.put(key, dataMap.get(key));
        } else {
            result.put(AppConfig.ERROR_KEY, dataMap.get(AppConfig.ERROR_KEY));
        }
    }
}
