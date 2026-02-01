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
 * Command to retrieve user privileges for modification.
 * Implements the `Command` interface and fetches the user's admin privileges from the database.
 * @author Leif Rogell
 */
public final class GetUserPriv extends BaseCommandDatabase implements Command {

    private final Logger LOGGER = E2GitLogger.getLogger(this.getClass());
    private final String ERROR_MESSAGE = "Could not retrieve user privileges to modify";

    /**
     * Executes the command to retrieve the privileges of a user.
     * @param credentials The user credentials containing the account number and the username of the user to modify.
     * @return A map containing the user's privileges or an error message.
     */
    @Override
    public Map<String, String> execute(final UserCredentials credentials) {

        Document query = new Document(AppConfig.CREDENTIAL_ACCOUNT_NR,
                                      credentials.getAccountNumber())
            .append(AppConfig.CREDENTIAL_USERNAME,
                    new Document("$regex", "^" + credentials.getUserToModify() + "$")
                    .append("$options", "i"));

        return findOneDocument(AppConfig.DB_COLLECTION_USERS, query,
                               List.of(AppConfig.DB_ADMIN),
                               ERROR_MESSAGE);
    }
}
