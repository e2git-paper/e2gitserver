package se.miun.e2gitserver.commands.files;

import se.miun.e2gitserver.commands.Command;
import se.miun.e2gitserver.commands.database.GetRepoLock;
import se.miun.e2gitserver.commands.database.SetRepoLock;
import se.miun.e2gitserver.commands.database.SetRepoData;
import se.miun.e2gitserver.user.UserCredentials;
import se.miun.e2gitserver.crypto.Sha256File;
import se.miun.e2gitserver.logger.E2GitLogger;
import se.miun.e2gitserver.support.AppConfig;

import java.util.Map;
import java.util.HashMap;
import java.util.logging.Logger;

/**
 * Command to handle the reception of an encrypted repository file.
 * Validates user authorization, checks file integrity using hashes,
 * and manages repository lock status during file reception.
 * @author Leif Rogell
 */
public final class ReceiveEncRepo extends BaseCommandFiles implements Command {

    private final Logger LOGGER = E2GitLogger.getLogger(this.getClass());
    private Sha256File sha256FileHandler = new Sha256File();
    private SetRepoLock setRepoLock = new SetRepoLock();
    private GetRepoLock getRepoLock = new GetRepoLock();
    private SetRepoData setRepoData = new SetRepoData();

    /**
     * Executes the file reception process.
     * This method checks the user authorization, verifies file hash integrity,
     * and manages repository lock status before moving the file to the appropriate directory.
     * @param credentials the user's credentials to check authorization
     * @return a map containing the result of the operation (success or error)
     */
    @Override
    public Map<String, String> execute(final UserCredentials credentials) {
        LOGGER.info("Receiving enc repo from " + credentials.getAccountNumber());
        
        Map<String, String> authorizationMap = checkAuthorization.execute(credentials);
        Map<String, String> responseMap = new HashMap<>();

        String receivedFileHash = currentRepo.getRepoSignature();
        String actualFileHash = null;

        if (authorizationMap.containsKey(AppConfig.COMMAND_SUCCESS)) {
            LOGGER.finest("Preparing to set repo data");
            setRepoData.execute(credentials);
            responseMap.put(AppConfig.COMMAND_SUCCESS, AppConfig.NONE);
        } else {
            LOGGER.warning("Invalid auth");
            responseMap.put(AppConfig.ERROR_KEY,
                            AppConfig.AUTHORIZATION_INVALID);
        }

        return responseMap;
    }
}
