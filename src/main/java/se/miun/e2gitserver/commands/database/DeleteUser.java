package se.miun.e2gitserver.commands.database;

import se.miun.e2gitserver.commands.Command;
import se.miun.e2gitserver.user.UserCredentials;
import se.miun.e2gitserver.logger.E2GitLogger;
import se.miun.e2gitserver.support.AppConfig;

import org.bson.Document;

import java.util.Map;
import java.util.logging.Logger;

/**
 * Deletes a user and their associated access token from the database.
 * Implements the Command interface to perform the deletion operation.
 * @author Leif Rogell
 */
public final class DeleteUser extends BaseCommandDatabase implements Command {

    private final Logger LOGGER = E2GitLogger.getLogger(this.getClass());
    private final String ERROR_MESSAGE = "Failed to delete user";

    /**
     * Executes the command to delete a user and their associated access token.
     * The method queries the database using the user's account number and username,
     * then deletes the user and their access token from the respective collections.
     * @param credentials The user's credentials, including account number and the username of the user to delete.
     * @return A map containing the result of the user deletion operation or an error message if it fails.
     */
    @Override
    public Map<String, String> execute(final UserCredentials credentials) {

        Document query = new Document(AppConfig.CREDENTIAL_ACCOUNT_NR,
                                      credentials.getAccountNumber())
            .append(AppConfig.CREDENTIAL_USERNAME,
                    new Document("$regex", "^" + credentials.getUserToModify() + "$")
                    .append("$options", "i"));

        Map<String, String> authResult = deleteDocument(AppConfig.DB_COLLECTION_ACCESSTOKEN,
                                                        query, null);

        return deleteDocument(AppConfig.DB_COLLECTION_USERS,
                              query, ERROR_MESSAGE);
    }
}
