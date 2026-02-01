package se.miun.e2gitserver.commands.database;

import se.miun.e2gitserver.commands.Command;
import se.miun.e2gitserver.user.UserCredentials;
import se.miun.e2gitserver.logger.E2GitLogger;
import se.miun.e2gitserver.support.AppConfig;

import org.bson.Document;

import java.util.Map;
import java.util.logging.Logger;

/**
 * Deletes a repository from the database based on the user's credentials.
 * Implements the Command interface to perform the deletion operation.
 * @author Leif Rogell
 */
public final class DeleteRepo extends BaseCommandDatabase implements Command {

    private final Logger LOGGER = E2GitLogger.getLogger(this.getClass());
    private final String ERROR_MESSAGE = "Failed to delete repo";

    /**
     * Executes the command to delete a repository from the database.
     * The method queries the database using the user's account number and the repository's name,
     * then deletes the repository from the repository collection.
     * @param credentials The user's credentials, including account number and the repository to delete.
     * @return A map containing the result of the repository deletion operation or an error message if it fails.
     */
    @Override
    public Map<String, String> execute(final UserCredentials credentials) {

        Document query = new Document(AppConfig.CREDENTIAL_ACCOUNT_NR,
                                      credentials.getAccountNumber())
            .append(AppConfig.DB_REPO_NAME, currentRepo.getEncFileName());

        return deleteDocument(AppConfig.DB_COLLECTION_REPOS,
                              query, ERROR_MESSAGE);
    }
}
