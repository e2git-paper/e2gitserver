package se.miun.e2gitserver.commands.login;

import se.miun.e2gitserver.commands.Command;
import se.miun.e2gitserver.commands.database.GetTotpSecret;
import se.miun.e2gitserver.commands.database.GetUsername;
import se.miun.e2gitserver.user.UserCredentials;
import se.miun.e2gitserver.logger.E2GitLogger;
import se.miun.e2gitserver.support.AppConfig;

import java.util.Map;
import java.util.logging.Logger;

/**
 * Command to request a TOTP secret for a user.
 * This class retrieves the TOTP secret and associated username
 * for the user and prepares the next command for validation.
 * @author Leif Rogell
 */
public final class RequestTotp extends BaseCommandLogin implements Command {

    private final Logger LOGGER = E2GitLogger.getLogger(this.getClass());
    private GetTotpSecret getTotpSecret = new GetTotpSecret();
    private GetUsername getUsername = new GetUsername();

    /**
     * Executes the command to retrieve the TOTP secret for a user.
     * If successful, it returns a command to validate the TOTP,
     * along with the username. If the retrieval fails, it returns an error.
     * @param credentials the user's credentials used to retrieve the TOTP secret
     * @return a map containing the result of the TOTP secret request or an error
     */
    @Override
    public Map<String, String> execute(final UserCredentials credentials) {

        Map<String, String> result = getTotpSecret.execute(credentials);
        Map<String, String> usernameMap = getUsername.execute(credentials);

        if (result.containsKey(AppConfig.COMMAND_SUCCESS)) {
            return Map.of(AppConfig.COMMAND_KEY,
                          AppConfig.COMMAND_VALIDATE_TOTP,
                          AppConfig.COMMAND_SUCCESS,
                          AppConfig.NONE,
                          AppConfig.CREDENTIAL_USERNAME,
                          usernameMap.get(AppConfig.DB_USERNAME));
        } else {
            return Map.of(AppConfig.ERROR_KEY,
                          result.get(AppConfig.ERROR_KEY));
        }
    }
}
