package se.miun.e2gitserver.commands.database;

import se.miun.e2gitserver.commands.Command;
import se.miun.e2gitserver.user.UserCredentials;
import se.miun.e2gitserver.logger.E2GitLogger;
import se.miun.e2gitserver.support.AppConfig;

import org.bson.Document;

import java.util.Map;
import java.util.logging.Logger;

/**
 * Command to update a user's privileges to admin in the database.
 * @author Leif Rogell
 */
public final class SetAdminPriv extends BaseCommandDatabase implements Command {

    private final Logger LOGGER = E2GitLogger.getLogger(this.getClass());
    private final String ERROR_MESSAGE = "Could not update user privileges";

    /**
     * Executes the command to update the specified user's privileges to admin.
     * @param credentials the user credentials, including the account number and user to modify
     * @return a map indicating success or failure of the update operation
     */
    @Override
    public Map<String, String> execute(final UserCredentials credentials) {

        Document filter = new Document(AppConfig.CREDENTIAL_ACCOUNT_NR,
                                       credentials.getAccountNumber())
            .append(AppConfig.CREDENTIAL_USERNAME, credentials.getUserToModify());

        Document update = new Document("$set", new Document(AppConfig.DB_ADMIN, true));

        return updateDocument(AppConfig.DB_COLLECTION_USERS,
                              filter, update, ERROR_MESSAGE);
    }
}
