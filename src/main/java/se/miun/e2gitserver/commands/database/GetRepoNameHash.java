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
 * Command to retrieve the repository name hash for a specific user account from the database.
 * Implements the `Command` interface and fetches the hash of the repository name.
 * @author Leif Rogell
 */
public final class GetRepoNameHash extends BaseCommandDatabase implements Command {

    private final Logger LOGGER = E2GitLogger.getLogger(this.getClass());
    private final String ERROR_MESSAGE = "Could not retrieve last commit hash";

    /**
     * Executes the command to fetch the repository name hash for a given user by their credentials.
     * @param credentials The user credentials containing account number.
     * @return A map containing the repository name hash or an error message.
     */
    @Override
    public Map<String, String> execute(final UserCredentials credentials) {

        Document query = new Document(AppConfig.CREDENTIAL_ACCOUNT_NR,
                                      credentials.getAccountNumber())
            .append(AppConfig.DB_REPO_NAME_HASH, currentRepo.getRepoNameHash());

        return findOneDocument(AppConfig.DB_COLLECTION_REPOS, query,
                               List.of(AppConfig.DB_REPO_NAME_HASH), ERROR_MESSAGE);
    }
}
