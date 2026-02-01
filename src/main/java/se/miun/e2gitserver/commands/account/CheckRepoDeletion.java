package se.miun.e2gitserver.commands.account;

import se.miun.e2gitserver.commands.Command;
import se.miun.e2gitserver.commands.database.GetAllRepos;
import se.miun.e2gitserver.commands.database.DeleteRepo;
import se.miun.e2gitserver.user.UserCredentials;
import se.miun.e2gitserver.logger.E2GitLogger;
import se.miun.e2gitserver.support.AppConfig;

import java.util.Map;
import java.util.logging.Logger;

/**
 * Command that handles checking and performing repository deletion.
 * It verifies admin authorization and checks if the repository exists before deleting it.
 * @author Leif Rogell
 */
public final class CheckRepoDeletion extends BaseCommandAccount implements Command {

    private final Logger LOGGER = E2GitLogger.getLogger(this.getClass());
    private final String ERROR_MESSAGE = "Failed to delete repo";
    private GetAllRepos getAllRepos = new GetAllRepos();
    private DeleteRepo deleteRepo = new DeleteRepo();

    /**
     * Executes the command to check and perform repository deletion.
     * It first verifies admin authorization and then checks if the repository can be deleted.
     * @param credentials the user credentials to authenticate the operation
     * @return a map containing the result of the operation, including success or error messages
     */
    @Override
    public Map<String, String> execute(final UserCredentials credentials) {
        Map<String, String> authorizationMap = checkAdminAuthorization.execute(credentials);
        return authorizationMap.containsValue(AppConfig.AUTHORIZATION_VALID)
            ? performUserDeletion(credentials)
            : Map.of(AppConfig.ERROR_KEY, authorizationMap.get(AppConfig.ERROR_KEY));
    }

    /**
     * Performs the repository deletion after checking if the repository exists.
     * If the repository exists, it proceeds with the deletion.
     * Otherwise, it returns an error message.
     * @param credentials the user credentials to check repository access
     * @return a map containing the result of the deletion attempt
     */
    private Map<String, String> performUserDeletion(final UserCredentials credentials) {
        Map<String, String> repoMap = getAllRepos.execute(credentials);

        for (Map.Entry<String, String> entry : repoMap.entrySet()) {
            if (entry.getValue().contains(currentRepo.getEncFileName())) {
                return deleteRepo.execute(credentials);
            }
        }

        return Map.of(AppConfig.ERROR_KEY, ERROR_MESSAGE);
    }
}
