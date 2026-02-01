package se.miun.e2gitserver.commands.database;

import se.miun.e2gitserver.commands.Command;
import se.miun.e2gitserver.user.UserCredentials;
import se.miun.e2gitserver.logger.E2GitLogger;
import se.miun.e2gitserver.support.AppConfig;

import org.bson.Document;

import java.util.Map;
import java.util.logging.Logger;

/**
 * Command for setting or updating the access token for a user in the database.
 * This class is responsible for inserting or updating a user's access token and timestamp in the database.
 * @author Leif Rogell
 */
public final class SetAccessToken extends BaseCommandDatabase implements Command {

    private final Logger LOGGER = E2GitLogger.getLogger(this.getClass());
    private final String ERROR_MESSAGE = "Could not insert token into database";

    /**
     * Executes the command to update the access token for the user in the database.
     * @param credentials The user's credentials, including the account number, username, and new access token.
     * @return A map indicating success or failure of the update operation.
     */
    @Override
    public Map<String, String> execute(final UserCredentials credentials) {

        LOGGER.info(credentials.getAccessToken());

        Document filter = new Document(AppConfig.CREDENTIAL_ACCOUNT_NR,
                                       credentials.getAccountNumber())
            .append(AppConfig.CREDENTIAL_USERNAME, credentials.getUsername());

        Document update = new Document("$set", new Document("token", credentials.getAccessToken())
                                       .append("timestamp", Long.valueOf(System.currentTimeMillis())));

        return updateDocument(AppConfig.DB_COLLECTION_ACCESSTOKEN,
                              filter, update, ERROR_MESSAGE);
    }
}
