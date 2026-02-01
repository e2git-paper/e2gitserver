package se.miun.e2gitserver.commands.database;

import se.miun.e2gitserver.commands.Command;
import se.miun.e2gitserver.user.UserCredentials;
import se.miun.e2gitserver.logger.E2GitLogger;
import se.miun.e2gitserver.support.AppConfig;

import org.bson.Document;

import java.util.Map;
import java.util.logging.Logger;

/**
 * Command to update user privileges in the database.
 * Implements the `Command` interface and modifies the user's admin status.
 * @author Leif Rogell
 */
public final class SetUserPriv extends BaseCommandDatabase implements Command {

    private final Logger LOGGER = E2GitLogger.getLogger(this.getClass());
    private final String ERROR_MESSAGE = "Could not update user privileges";

    /**
     * Executes the command to update the user's admin privileges.
     * @param credentials The user credentials containing the account number and the username of the user to modify.
     * @return A map indicating the success or failure of the operation.
     */
    @Override
    public Map<String, String> execute(final UserCredentials credentials) {

        Document filter = new Document(AppConfig.CREDENTIAL_ACCOUNT_NR,
                                       credentials.getAccountNumber())
            .append(AppConfig.CREDENTIAL_USERNAME, credentials.getUserToModify());

        Document update = new Document("$set", new Document(AppConfig.DB_ADMIN, false));

        return updateDocument(AppConfig.DB_COLLECTION_USERS,
                              filter, update, ERROR_MESSAGE);
    }
}
