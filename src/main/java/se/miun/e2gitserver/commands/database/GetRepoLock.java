package se.miun.e2gitserver.commands.database;

import se.miun.e2gitserver.commands.Command;
import se.miun.e2gitserver.user.UserCredentials;
import se.miun.e2gitserver.logger.E2GitLogger;
import se.miun.e2gitserver.support.AppConfig;

import java.util.Map;
import java.util.HashMap;
import java.util.logging.Logger;

/**
 * Retrievs if the current repo is locked to prevent simultaneous pushes.
 * Implements the Command interface to execute the process of fetching the repository's IV.
 * @author Leif Rogell
 */
public final class GetRepoLock extends BaseCommandDatabase implements Command {

    private final String SQL_COMMAND = "SELECT locked FROM repos WHERE accountnr = ? AND name = ?";
    private final Logger LOGGER = E2GitLogger.getLogger(this.getClass());
    private final String ERROR_MESSAGE = "Could not retrieve lock information.";

    /**
     * Executes the command to retrieve the lock information.
     * @param credentials The user's credentials, which include the account number and repository name hash.
     * @return A map containing the IV value associated with the repository or an error message.
     */
    @Override public Map<String, String> execute(UserCredentials credentials) {
        /*String[] attributes =
            {credentials.getAccountNumber(),
            currentRepo.getEncFileName()};*/

        return new HashMap<>();
    }
}
