package se.miun.e2gitserver.commands.database;

import se.miun.e2gitserver.commands.Command;
import se.miun.e2gitserver.user.UserCredentials;
import se.miun.e2gitserver.logger.E2GitLogger;
import se.miun.e2gitserver.support.AppConfig;

import org.bson.Document;

import java.util.Map;
import java.util.HashMap;
import java.util.List;
import java.util.logging.Logger;

/**
 * Command to check if a user has administrative authorization based on their credentials.
 * Implements the `Command` interface and validates the user's admin status.
 * @author Leif Rogell
 */
public final class CheckAdminAuthorization extends BaseCommandAuthorization implements Command {

    private final Logger LOGGER = E2GitLogger.getLogger(this.getClass());
    private final CheckAuthorization checkAuth = new CheckAuthorization();
    private final String ERROR_MESSAGE = "Unknown AccountNr and/or Username";

    /**
     * Executes the command to check if a user is authorized as an admin.
     * @param credentials The user credentials containing account number and username.
     * @return A map containing the result of the admin authorization check or an error message.
     */
    @Override
    public Map<String, String> execute(final UserCredentials credentials) {
        return credentials.getAccountNumber().equals("null")
            || credentials.getUsername().equals("null")
            ? Map.of(AppConfig.ERROR_KEY, ERROR_MESSAGE)
            : getAdminAuthorizationFromDatabase(credentials);
    }

    /**
     * Retrieves admin authorization from the database for the given credentials.
     * @param credentials The user credentials containing account number and username.
     * @return A map containing the result of the admin authorization check.
     */
    private Map<String, String> getAdminAuthorizationFromDatabase(final UserCredentials credentials) {

        Map<String, String> tokenValidation = checkAuth.execute(credentials);
        Map<String, String> result = new HashMap<>();

        if (tokenValidation.containsKey(AppConfig.COMMAND_SUCCESS)) {
            Document query = new Document(AppConfig.CREDENTIAL_ACCOUNT_NR,
                                          credentials.getAccountNumber())
                .append(AppConfig.CREDENTIAL_USERNAME,
                        new Document("$regex", "^" + credentials.getUsername() + "$").append("$options", "i"));

            Map<String, String> response = findOneDocument(AppConfig.DB_COLLECTION_USERS,
                                                           query,
                                                           List.of(AppConfig.DB_PRIVILEGES),
                                                           ERROR_MESSAGE);

            if (response.get(AppConfig.DB_PRIVILEGES).equals("true")) {
                result.put(AppConfig.COMMAND_SUCCESS, AppConfig.AUTHORIZATION_VALID);
            } else {
                LOGGER.warning("Admin auth failed");
            }

        } else {
            LOGGER.warning("Admin auth failed");
        }

        return result;
    }
}
