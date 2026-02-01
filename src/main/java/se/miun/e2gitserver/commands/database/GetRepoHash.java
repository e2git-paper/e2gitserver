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
 * Command to retrieve the last commit hash of a specific repository from the database.
 * This class executes a query to fetch the last commit hash based on the user's credentials
 * and the repository's hash name.
 * @author Leif Rogell
 */
public final class GetRepoHash extends BaseCommandDatabase implements Command {

    private final Logger LOGGER = E2GitLogger.getLogger(this.getClass());
    private final String ERROR_MESSAGE = "Could not retrieve last commit hash";

    /**
     * Executes the command to fetch the last commit hash of a repository based on the user's credentials.
     * @param credentials The user's credentials, including account number and repository hash name.
     * @return A map containing the last commit hash or an error message if the operation fails.
     */
    @Override
    public Map<String, String> execute(final UserCredentials credentials) {

        Document query = new Document(AppConfig.CREDENTIAL_ACCOUNT_NR,
                                      credentials.getAccountNumber())
            .append(AppConfig.DB_REPO_NAME_HASH, currentRepo.getRepoNameHash());

        return findOneDocument(AppConfig.DB_COLLECTION_REPOS, query,
                               List.of(AppConfig.DB_REPO_HASH), ERROR_MESSAGE);
    }
}
