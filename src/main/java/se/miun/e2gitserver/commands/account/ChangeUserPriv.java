package se.miun.e2gitserver.commands.account;

import se.miun.e2gitserver.commands.Command;
import se.miun.e2gitserver.commands.database.GetAllUsers;
import se.miun.e2gitserver.commands.database.SetUserPriv;
import se.miun.e2gitserver.commands.database.SetAdminPriv;
import se.miun.e2gitserver.commands.database.GetUserPriv;
import se.miun.e2gitserver.user.UserCredentials;
import se.miun.e2gitserver.logger.E2GitLogger;
import se.miun.e2gitserver.support.AppConfig;

import java.util.Map;
import java.util.HashMap;
import java.util.logging.Logger;

/**
 * Command to change the privileges of a user, either promoting a user to admin or demoting an admin to user.
 * @author Leif Rogell
 */
public final class ChangeUserPriv extends BaseCommandAccount implements Command {

    private final Logger LOGGER = E2GitLogger.getLogger(this.getClass());
    private GetAllUsers getAllUsers = new GetAllUsers();
    private SetUserPriv setUserPriv = new SetUserPriv();
    private SetAdminPriv setAdminPriv = new SetAdminPriv();
    private GetUserPriv getUserPriv = new GetUserPriv();

    /**
     * Executes the privilege change command, checking if the user has admin authorization
     * and then performing the appropriate action based on the user's current privileges.
     * @param credentials the user's credentials
     * @return a map containing the result of the operation (success or error)
     */
    @Override
    public Map<String, String> execute(final UserCredentials credentials) {
        Map<String, String> authorizationMap = checkAdminAuthorization.execute(credentials);
        return authorizationMap.containsValue(AppConfig.AUTHORIZATION_VALID)
            ? performUserPrivChange(credentials)
            : Map.of(AppConfig.ERROR_KEY, authorizationMap.get(AppConfig.ERROR_KEY));
    }

    /**
     * Performs the privilege change for the user, either promoting or demoting based on their current privileges.
     * @param credentials the user's credentials
     * @return a map containing the result of the operation (success or error)
     */
    private Map<String, String> performUserPrivChange(final UserCredentials credentials) {
        Map<String, String> result = new HashMap<>();
        Map<String, String> privMap = getUserPriv.execute(credentials);

        if (!privMap.containsKey(AppConfig.COMMAND_SUCCESS)) {
            result.put(AppConfig.ERROR_KEY, "Could not get priv");
            LOGGER.severe("Could not get priv");
            return result;
        }

        LOGGER.info("After privMap check");

        String privToModify = privMap.get(AppConfig.DB_ADMIN);
        if (privToModify.contains("false")) {
            return performUserToAdmin(credentials);
        }

        Map<String, String> userMap = getAllUsers.execute(credentials);
        long numAdmins = userMap.entrySet().stream()
            .filter(entry -> !entry.getKey().equals(AppConfig.COMMAND_SUCCESS))
            .map(Map.Entry::getValue)
            .filter(value -> value.contains("true"))
            .count();

        if (numAdmins > 1
            || (numAdmins == 1
                && !credentials.getUsername().equals(credentials.getUserToModify()))) {
            return performAdminToUser(credentials);
        } else {
            result.put(AppConfig.ERROR_KEY, "Cannot remove last admin");
            return result;
        }
    }

    /**
     * Demotes a user from admin privileges to regular user privileges.
     * @param credentials the user's credentials
     * @return a map containing the result of the operation (success or error)
     */
    private Map<String, String> performAdminToUser(final UserCredentials credentials) {
        Map<String, String> result = null;
        Map<String, String> userModify = setUserPriv.execute(credentials);
        if (userModify.containsKey(AppConfig.COMMAND_SUCCESS)) {
            result.put(AppConfig.COMMAND_SUCCESS, "User modified");
        } else {
            result.put(AppConfig.ERROR_KEY,
                       userModify.get(AppConfig.ERROR_KEY));
        }
        return result;
    }

    /**
     * Promotes a user to admin privileges.
     * @param credentials the user's credentials
     * @return a map containing the result of the operation (success or error)
     */
    private Map<String, String> performUserToAdmin(final UserCredentials credentials) {
        Map<String, String> result = null;
        Map<String, String> userModify = setAdminPriv.execute(credentials);
        if (userModify.containsKey(AppConfig.COMMAND_SUCCESS)) {
            result.put(AppConfig.COMMAND_SUCCESS, "User modified");
        } else {
            result.put(AppConfig.ERROR_KEY,
                       userModify.get(AppConfig.ERROR_KEY));
        }
        return result;
    }
}
