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
 * Retrieves the initialization vector (IV) for a specific repository from the database.
 * Implements the Command interface to execute the process of fetching the repository's IV.
 * @author Leif Rogell
 */
public final class GetRepoIv extends BaseCommandDatabase implements Command {

    private final Logger LOGGER = E2GitLogger.getLogger(this.getClass());
    private final String ERROR_MESSAGE = "Could not retrieve last commit hash";

    /**
     * Executes the command to retrieve the initialization vector (IV) for the repository
     * associated with the provided user's credentials.
     * @param credentials The user's credentials, which include the account number and repository name hash.
     * @return A map containing the IV value associated with the repository or an error message.
     */
    @Override
    public Map<String, String> execute(final UserCredentials credentials) {

        LOGGER.fine("Getting repo iv");

        Document query = new Document(AppConfig.CREDENTIAL_ACCOUNT_NR,
                                      credentials.getAccountNumber())
            .append(AppConfig.DB_REPO_NAME_HASH, currentRepo.getRepoNameHash());

        return findOneDocument(AppConfig.DB_COLLECTION_REPOS, query,
                               List.of(AppConfig.DB_IV), ERROR_MESSAGE);
    }
}
