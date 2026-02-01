package se.miun.e2gitserver.commands.database;

import se.miun.e2gitserver.commands.Command;
import se.miun.e2gitserver.user.UserCredentials;
import se.miun.e2gitserver.logger.E2GitLogger;
import se.miun.e2gitserver.support.AppConfig;

import org.bson.Document;

import java.util.Map;
import java.util.logging.Logger;

/**
 * Deletes the access token associated with a user's account from the database.
 * Implements the Command interface to perform the deletion operation.
 * @author Leif Rogell
 */
public final class DeleteAccessToken extends BaseCommandDatabase implements Command {

    private final Logger LOGGER = E2GitLogger.getLogger(this.getClass());
    private final String ERROR_MESSAGE = "Could not delete access token from database";

    /**
     * Executes the command to delete the access token for a given user.
     * The method queries the database using the user's account number and username,
     * then deletes the associated access token.
     * @param credentials The user's credentials, including account number and username.
     * @return A map containing the result of the deletion operation, or an error message if it fails.
     */
    @Override
    public Map<String, String> execute(final UserCredentials credentials) {

        Document query = new Document(AppConfig.CREDENTIAL_ACCOUNT_NR,
                                      credentials.getAccountNumber())
            .append(AppConfig.CREDENTIAL_USERNAME,
                    new Document("$regex", "^" + credentials.getUsername() + "$")
                    .append("$options", "i"));

        return deleteDocument(AppConfig.DB_COLLECTION_ACCESSTOKEN,
                              query, ERROR_MESSAGE);
    }
}
