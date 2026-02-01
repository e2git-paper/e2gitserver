package se.miun.e2gitserver.commands.account;

import se.miun.e2gitserver.commands.Command;
import se.miun.e2gitserver.commands.database.GetAllUsers;
import se.miun.e2gitserver.commands.database.DeleteUser;
import se.miun.e2gitserver.user.UserCredentials;
import se.miun.e2gitserver.logger.E2GitLogger;
import se.miun.e2gitserver.support.AppConfig;

import java.util.Map;
import java.util.logging.Logger;

/**
 * Command that checks if a user can be deleted based on admin authorization and certain conditions.
 * @author Leif Rogell
 */
public final class CheckUserDeletion extends BaseCommandAccount implements Command {

    private final Logger LOGGER = E2GitLogger.getLogger(this.getClass());
    private GetAllUsers getAllUsers = new GetAllUsers();
    private DeleteUser deleteUser = new DeleteUser();

    /**
     * Executes the command to check if a user can be deleted after verifying the user's admin authorization.
     * @param credentials the user credentials to authenticate the operation
     * @return a map indicating success or failure of the user deletion
     */
    @Override
    public Map<String, String> execute(final UserCredentials credentials) {
        Map<String, String> authorizationMap = checkAdminAuthorization.execute(credentials);
        return authorizationMap.containsValue(AppConfig.AUTHORIZATION_VALID)
            ? performUserDeletion(credentials)
            : Map.of(AppConfig.ERROR_KEY, authorizationMap.get(AppConfig.ERROR_KEY));
    }

    /**
     * Verifies if the user can be deleted based on the current users and their roles (admin or regular user).
     * Deletes the user if valid, or returns an error message if the conditions are not met.
     * @param credentials the user credentials to check for deletion
     * @return a map indicating success or an error message if deletion is not possible
     */
    private Map<String, String> performUserDeletion(final UserCredentials credentials) {
        Map<String, String> userMap = getAllUsers.execute(credentials);

        if (userMap.size() <= 1) {
            return Map.of(AppConfig.ERROR_KEY, "Cannot delete last user");
        }

        long adminCount =
            userMap.values().stream().filter("true"::equals).count();
        if (adminCount > 1 || (adminCount == 1
                               && !credentials.getUsername().equals(credentials.getUserToModify()))) {
            return deleteUser.execute(credentials);
        }

        return Map.of(AppConfig.ERROR_KEY, "Cannot delete last admin");
    }
}
