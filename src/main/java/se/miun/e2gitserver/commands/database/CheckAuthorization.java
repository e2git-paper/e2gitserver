package se.miun.e2gitserver.commands.database;

import se.miun.e2gitserver.commands.Command;
import se.miun.e2gitserver.user.UserCredentials;
import se.miun.e2gitserver.logger.E2GitLogger;
import se.miun.e2gitserver.support.AppConfig;

import org.bson.Document;

import java.util.Map;
import java.util.List;
import java.util.logging.Logger;

/**
 * Command for checking authorization of a user by validating their account number and username.
 * This class interacts with the database to retrieve access token details and validates the user's credentials.
 * @author Leif Rogell
 */
public final class CheckAuthorization extends BaseCommandAuthorization implements Command {

    private final Logger LOGGER = E2GitLogger.getLogger(this.getClass());
    private final String ERROR_MESSAGE = "Unknown AccountNr and/or Username";
    private final GetExpDate getExpDate = new GetExpDate();

    /**
     * Executes the authorization check by verifying the account number and username.
     * @param credentials The user's credentials containing account number and username.
     * @return A map containing either the error message if invalid, or the authorization data from the database.
     */
    @Override
    public Map<String, String> execute(final UserCredentials credentials) {
        return credentials.getAccountNumber().equals("null")
            || credentials.getUsername().equals("null")
            ? Map.of(AppConfig.ERROR_KEY, ERROR_MESSAGE)
            : getAuthorizationFromDatabase(credentials);
    }

    /**
     * Retrieves authorization data from the database by querying the account number and username.
     * Also fetches the expiration date of the credentials.
     * @param credentials The user's credentials containing account number and username.
     * @return A map with the authorization data and the expiration date of the credentials.
     */
    private Map<String, String> getAuthorizationFromDatabase(final UserCredentials credentials) {

        Document query = new Document(AppConfig.CREDENTIAL_ACCOUNT_NR,
                                      credentials.getAccountNumber())
            .append(AppConfig.CREDENTIAL_USERNAME,
                    new Document("$regex", "^" + credentials.getUsername() + "$").append("$options", "i"));

        Document expDateQuery = new Document();

        Map<String, String> result = findOneDocument(AppConfig.DB_COLLECTION_ACCESSTOKEN,
                                                     query,
                                                     List.of(AppConfig.DB_ACCESS_TOKEN,
                                                             AppConfig.DB_TIMESTAMP),
                                                     ERROR_MESSAGE);

        result.putAll(getExpDate.execute(credentials));

        return validateToken(result, credentials);
    }
}
