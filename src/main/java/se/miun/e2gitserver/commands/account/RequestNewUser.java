package se.miun.e2gitserver.commands.account;

import se.miun.e2gitserver.commands.Command;
import se.miun.e2gitserver.commands.database.SetNewUser;
import se.miun.e2gitserver.commands.database.GetMaxNumUsers;
import se.miun.e2gitserver.commands.database.GetTotalNumUsers;
import se.miun.e2gitserver.user.UserCredentials;
import se.miun.e2gitserver.user.NewUserCredentials;
import se.miun.e2gitserver.logger.E2GitLogger;
import se.miun.e2gitserver.support.AppConfig;

import java.util.Map;
import java.util.HashMap;
import java.util.logging.Logger;

/**
 * Command to request the creation of a new user.
 * It checks if the admin authorization is valid and ensures there is space for a new user.
 * If authorized, a new user is created.
 * @author Leif Rogell
 */
public final class RequestNewUser extends BaseCommandAccount implements Command {

    private final Logger LOGGER = E2GitLogger.getLogger(this.getClass());
    private NewUserCredentials newCredentials = NewUserCredentials.getInstance();
    private SetNewUser setNewUser = new SetNewUser();
    private GetMaxNumUsers getMaxNumUsers = new GetMaxNumUsers();
    private GetTotalNumUsers getTotalNumUsers = new GetTotalNumUsers();

    /**
     * Executes the request to create a new user, checking for admin authorization and available slots.
     * @param credentials the admin user's credentials
     * @return a map containing the result of the operation (success or error)
     */
    @Override
    public Map<String, String> execute(final UserCredentials credentials) {
        Map<String, String> authorizationMap = checkAdminAuthorization.execute(credentials);
        return authorizationMap.containsValue(AppConfig.AUTHORIZATION_VALID)
            ? performSetNewUser(credentials)
            : Map.of(AppConfig.ERROR_KEY, authorizationMap.get(AppConfig.ERROR_KEY));
    }

    /**
     * Performs the creation of a new user if the total number of users is within the allowed limit.
     * @param credentials the admin user's credentials
     * @return a map containing the result of the operation (success or error)
     */
    private Map<String, String> performSetNewUser(final UserCredentials credentials) {

        Map<String, String> result = new HashMap<>();
        String numUsers = getTotalNumUsers.execute(credentials).get(AppConfig.DB_ACCOUNT_TOTAL_USERS);
        String maxUsers = getMaxNumUsers.execute(credentials).get(AppConfig.DB_ACCOUNT_MAX_USERS);


        if (Integer.parseInt(numUsers) >= Integer.parseInt(maxUsers)) {
            result.put(AppConfig.ERROR_KEY, "No free user slots");
            LOGGER.warning("No free user slots");
            return result;
        }

        Map<String, String> newUser = setNewUser.execute(credentials);
        if (newUser.containsValue(AppConfig.ERROR_KEY)) {
            result.put(AppConfig.ERROR_KEY, newUser.get(AppConfig.ERROR_KEY));
            LOGGER.severe("Error creating new user");
        } else {
            result.put(AppConfig.COMMAND_SUCCESS, AppConfig.NONE);
            result.put(AppConfig.CREDENTIAL_NEW_USERNAME, newUser.get(AppConfig.DB_USERNAME));
            result.put(AppConfig.CREDENTIAL_NEW_TOTP_SECRET, newCredentials.getTotpSecret());
            LOGGER.info("Successfully created user");
        }

        return result;
    }
}
