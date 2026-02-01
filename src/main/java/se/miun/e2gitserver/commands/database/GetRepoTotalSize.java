package se.miun.e2gitserver.commands.database;

import se.miun.e2gitserver.commands.Command;
import se.miun.e2gitserver.logger.E2GitLogger;
import se.miun.e2gitserver.user.UserCredentials;
import se.miun.e2gitserver.support.AppConfig;

import org.bson.Document;

import java.util.Map;
import java.util.logging.Logger;

/**
 * Retrieves the total size of all repositories for a given account.
 * Implements the Command interface to execute the database query and return the result.
 * @author Leif Rogell
 */
public final class GetRepoTotalSize extends BaseCommandDatabase implements Command {

    private final Logger LOGGER = E2GitLogger.getLogger(this.getClass());
    private final String ERROR_MESSAGE = "Cannot get repo total size for account";

    /**
     * Executes the command to retrieve the total size of all repositories for a specific account.
     * The method queries the database and sums up the sizes of
     * the repositories associated with the given account number.
     * @param credentials The user's credentials, which include the account number.
     * @return A map containing the result of the operation or an error message if retrieval fails.
     */
    @Override
    public Map<String, String> execute(final UserCredentials credentials) {
        Document query = new Document(AppConfig.CREDENTIAL_ACCOUNT_NR,
                                      credentials.getAccountNumber());

        return sumByDocument(AppConfig.DB_COLLECTION_REPOS, query,
                             AppConfig.DB_REPO_SIZE,
                             AppConfig.DB_ACCOUNT_TOTAL_SIZE,
                             ERROR_MESSAGE);
    }
}
