package se.miun.e2gitserver.commands.account;

import se.miun.e2gitserver.commands.Command;
import se.miun.e2gitserver.commands.database.GetAllUsers;
import se.miun.e2gitserver.user.UserCredentials;
import se.miun.e2gitserver.logger.E2GitLogger;
import se.miun.e2gitserver.support.AppConfig;

import java.util.Map;
import java.util.logging.Logger;

/**
 * Command that returns a list of all registered users.
 * @author Leif Rogell
 */
public final class GetUserList extends BaseCommandAccount implements Command {

    private final Logger LOGGER = E2GitLogger.getLogger(this.getClass());
    private GetAllUsers getAllUsers = new GetAllUsers();

    /**
     * Executes the command using the provided user credentials.
     * @param credentials the credentials of the requesting user
     * @return a map containing either the user list or an error message
     */
    @Override public Map<String, String> execute(final UserCredentials credentials) {
        Map<String, String> authorizationMap = checkAdminAuthorization.execute(credentials);
        return authorizationMap.containsValue(AppConfig.AUTHORIZATION_VALID)
            ? getAllUsers.execute(credentials)
            : Map.of(AppConfig.ERROR_KEY,
                     authorizationMap.get(AppConfig.ERROR_KEY));
    }
}
