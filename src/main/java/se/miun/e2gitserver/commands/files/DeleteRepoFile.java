package se.miun.e2gitserver.commands.files;

import se.miun.e2gitserver.commands.Command;
import se.miun.e2gitserver.user.UserCredentials;
import se.miun.e2gitserver.logger.E2GitLogger;
import se.miun.e2gitserver.support.AppConfig;

import java.io.IOException;
import java.nio.file.Paths;
import java.util.Map;
import java.util.HashMap;
import java.util.logging.Logger;

/**
 * Command to delete a repository file from the server.
 * It attempts to delete the specified repository file and overwrite it
 * with a placeholder or empty file if the deletion is successful.
 * @author Leif Rogell
 */
public final class DeleteRepoFile extends BaseCommandFiles implements Command {

    private final Logger LOGGER = E2GitLogger.getLogger(this.getClass());
    private final String ERROR_MESSAGE = "could not delete repo file";

    /**
     * Executes the deletion of a repository file.
     * This method attempts to delete the repository file located in a temporary directory.
     * If successful, it returns a result indicating the file has been deleted.
     * If an error occurs, it returns an error message.
     * @param credentials the user's credentials to access the file
     * @return a map containing the result of the operation (success or error)
     */
    @Override
    public Map<String, String> execute(final UserCredentials credentials) {
        try {
            return fileUtils.deleteAndOverwriteFile(Paths.get(System.getProperty(AppConfig.JAVA_TMP),
                                                              credentials.getAccountNumber(),
                                                              currentRepo.getEncFileName()));
        } catch (IOException e) {
            Map<String, String> errorResult = new HashMap<>();
            errorResult.put(AppConfig.ERROR_KEY,
                            ERROR_MESSAGE);
            return errorResult;
        }
    }
}
