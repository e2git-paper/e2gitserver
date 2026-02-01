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
 * Command to retrieve all users' information from the database for a specific account.
 * @author Leif Rogell
 */
public final class GetAllUsers extends BaseCommandDatabase implements Command {

    private final Logger LOGGER = E2GitLogger.getLogger(this.getClass());
    private final String ERROR_MESSAGE = "Could not retrieve user list";

    /**
     * Executes the command to fetch a list of all users and their privileges for the given account.
     * @param credentials the user credentials to authenticate the operation
     * @return a map containing the usernames and privileges of all users, or an error message
     */
    @Override
    public Map<String, String> execute(final UserCredentials credentials) {

        Document query = new Document(AppConfig.CREDENTIAL_ACCOUNT_NR,
                                      credentials.getAccountNumber());

        return findMatchingDocuments(AppConfig.DB_COLLECTION_USERS, query,
                                     List.of(AppConfig.DB_USERNAME,
                                             AppConfig.DB_PRIVILEGES), ERROR_MESSAGE);
    }
}
