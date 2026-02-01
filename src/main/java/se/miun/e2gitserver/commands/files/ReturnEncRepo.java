package se.miun.e2gitserver.commands.files;

import se.miun.e2gitserver.commands.Command;
import se.miun.e2gitserver.commands.database.GetRepoNameHash;
import se.miun.e2gitserver.user.UserCredentials;
import se.miun.e2gitserver.logger.E2GitLogger;
import se.miun.e2gitserver.support.AppConfig;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Map;
import java.util.HashMap;
import java.util.logging.Logger;

/**
 * Command to return an encrypted repository file based on the repository's hash.
 * It checks user authorization and verifies that the repository hash matches
 * the expected hash before returning the file path.
 * @author Leif Rogell
 */
public final class ReturnEncRepo extends BaseCommandFiles implements Command {

    private final Logger LOGGER = E2GitLogger.getLogger(this.getClass());
    private GetRepoNameHash getRepoNameHash = new GetRepoNameHash();

    /**
     * Executes the retrieval of an encrypted repository file.
     * This method checks user authorization, validates the repository hash,
     * and if valid, returns the file path of the encrypted repository.
     * @param credentials the user's credentials to check authorization
     * @return a map containing the result of the operation (file path or error)
     */
    @Override
    public Map<String, String> execute(final UserCredentials credentials) {
        Map<String, String> result = new HashMap<>();
        Map<String, String> authMap = checkAuthorization.execute(credentials);
        Map<String, String> hashMap = getRepoNameHash.execute(credentials);

        if (authMap.containsKey(AppConfig.COMMAND_SUCCESS)) {
            if (hashMap.containsKey(AppConfig.COMMAND_SUCCESS)
                && !hashMap.get(AppConfig.DB_REPO_NAME_HASH).equals(currentRepo.getRepoSignature())) {
                Path filePath = Paths.get(AppConfig.E2GIT_REPO_DIR,
                                          credentials.getAccountNumber(),
                                          currentRepo.getRepoNameHash());
                result.put(fileUtils.checkIfFileExists(filePath)
                           ? AppConfig.COMMAND_SUCCESS
                           : AppConfig.ERROR_KEY,
                           fileUtils.checkIfFileExists(filePath)
                           ? filePath.toString()
                           : "no file found");
                LOGGER.finest("Setting file path: " + filePath.toString());
            } else {
                LOGGER.warning("Repo not found");
                result.put(AppConfig.ERROR_KEY, "repo not found");
            }
        } else {
            LOGGER.warning(AppConfig.AUTHORIZATION_INVALID);
            result.put(AppConfig.ERROR_KEY, AppConfig.AUTHORIZATION_INVALID);
        }

        return result;
    }
}
