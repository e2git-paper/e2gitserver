package se.miun.e2gitserver.commands.database;

import se.miun.e2gitserver.commands.Command;
import se.miun.e2gitserver.user.UserCredentials;
import se.miun.e2gitserver.logger.E2GitLogger;
import se.miun.e2gitserver.support.AppConfig;

import java.util.Map;
import java.util.HashMap;
import java.util.logging.Logger;

/**
 * Retrieves the usename of the last user to commit.
 * Implements the Command interface to execute the database query and return the result.
 * @author Leif Rogell
 */
public final class GetRepoUsername extends BaseCommandDatabase implements Command {

    private final Logger LOGGER = E2GitLogger.getLogger(this.getClass());
    private final String SQL_COMMAND = "SELECT username FROM repos WHERE accountnr = ? AND name = ?";
    private final String ERROR_MESSAGE = "Could not retrieve username of the last commit.";

    /**
     * Executes the command to retrieve the username of the last user to commit.
     * The method queries the database and sums up the sizes of
     * the repositories associated with the given account number.
     * @param credentials The user's credentials, which include the account number.
     * @return A map containing the result of the operation or an error message if retrieval fails.
     */
    @Override public Map<String, String> execute(UserCredentials credentials) {

        /*String[] attributes =
            {credentials.getAccountNumber(),
            currentRepo.getEncFileName()};*/
        
        return new HashMap<>();
    }
}
