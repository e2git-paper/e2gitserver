package se.miun.e2gitserver.commands.login;

import se.miun.e2gitserver.commands.Command;
import se.miun.e2gitserver.commands.database.DeleteAccessToken;
import se.miun.e2gitserver.user.UserCredentials;
import se.miun.e2gitserver.support.AppConfig;

import java.util.Map;

/**
 * Command that initiates the logout process.
 * @author Leif Rogell
 */
public final class PerformLogout extends BaseCommandLogin implements Command {

    private DeleteAccessToken deleteAccessToken = new DeleteAccessToken();

     /**
     * Executes the process of logging out a user.
     * Deletes the currently valid access token.
     * @param credentials the user's credentials
     * @return a map containing the success message or error information
     */
    @Override public Map<String, String> execute(final UserCredentials credentials) {
        Map<String, String> authorizationMap = checkAuthorization.execute(credentials);
        return authorizationMap.containsValue(AppConfig.AUTHORIZATION_VALID)
            ? deleteAccessToken.execute(credentials)
            : Map.of(AppConfig.ERROR_KEY,
                     authorizationMap.get(AppConfig.ERROR_KEY));
    }
}
