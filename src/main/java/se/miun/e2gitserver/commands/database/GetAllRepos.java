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
 * Command to retrieve all repositories for a specific user account from the database.
 * Implements the `Command` interface and fetches relevant information for each repository.
 * @author Leif Rogell
 */
public final class GetAllRepos extends BaseCommandDatabase implements Command {

    private final Logger LOGGER = E2GitLogger.getLogger(this.getClass());
    private final String ERROR_MESSAGE = "Could not retrieve repo list";

    /**
     * Executes the command to fetch all repositories for a given user by their credentials.
     * It retrieves repository details like name, size, owner, committer, and initialization vector (IV).
     * @param credentials The user credentials containing account number.
     * @return A map containing the results of the repository query or an error message.
     */
    @Override
    public Map<String, String> execute(final UserCredentials credentials) {

        Document query = new Document(AppConfig.CREDENTIAL_ACCOUNT_NR,
                                      credentials.getAccountNumber());

        return findMatchingDocuments(AppConfig.DB_COLLECTION_REPOS,
                                     query,
                                     List.of(AppConfig.DB_REPO_NAME,  // Timestamp?
                                             AppConfig.DB_REPO_SIZE,
                                             AppConfig.DB_REPO_OWNER,
                                             AppConfig.DB_REPO_COMMITTER,
                                             AppConfig.DB_IV),
                                     ERROR_MESSAGE);
    }
}
