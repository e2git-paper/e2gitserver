package se.miun.e2gitserver.commands.files;

import se.miun.e2gitserver.commands.Command;
import se.miun.e2gitserver.commands.database.GetRepoHash;
import se.miun.e2gitserver.commands.database.GetRepoIv;
import se.miun.e2gitserver.commands.database.GetRepoEncAes;
import se.miun.e2gitserver.user.UserCredentials;
import se.miun.e2gitserver.logger.E2GitLogger;
import se.miun.e2gitserver.support.AppConfig;

import java.util.Map;
import java.util.HashMap;
import java.util.logging.Logger;

/**
 * Command that retrieves repository information including hash and IV.
 * @author Leif Rogell
 */
public final class GetRepoInfo extends BaseCommandFiles implements Command {

    private final Logger LOGGER = E2GitLogger.getLogger(this.getClass());
    private final String MESSAGE = "newRepo";
    private GetRepoHash getRepoHash = new GetRepoHash();
    private GetRepoIv getRepoIv = new GetRepoIv();
    private GetRepoEncAes getRepoEncAes = new GetRepoEncAes();

    /**
     * Executes the command to retrieve repository information.
     * This includes checking authorization, and retrieving the repository hash and IV.
     * @param credentials the user's credentials
     * @return a map containing the repository info (hash, IV) or error message if failed
     */
    @Override
    public Map<String, String> execute(final UserCredentials credentials) {
        Map<String, String> result = new HashMap<>();
        Map<String, String> authMap = checkAuthorization.execute(credentials);
        Map<String, String> hashMap = getRepoHash.execute(credentials);
        Map<String, String> ivMap = getRepoIv.execute(credentials);
        Map<String, String> encAesMap = getRepoEncAes.execute(credentials);

        LOGGER.fine("Getting repo info");

        if (authMap.containsKey(AppConfig.COMMAND_SUCCESS)) {
            LOGGER.finest("auth valid, ivmap: " + ivMap.toString()
                          + ", hashmap: " + hashMap.toString());
            if (hashMap.containsKey(AppConfig.COMMAND_SUCCESS)
                && ivMap.containsKey(AppConfig.COMMAND_SUCCESS)
                && encAesMap.containsKey(AppConfig.COMMAND_SUCCESS)) {
                result.put(AppConfig.COMMAND_SUCCESS, AppConfig.NONE);
                result.put(AppConfig.DB_REPO_HASH, hashMap.get(AppConfig.DB_REPO_HASH));
                result.put(AppConfig.DB_IV, ivMap.get(AppConfig.DB_IV).replace(",", ";"));
                result.put(AppConfig.DB_ENC_AES_JSON, encAesMap.get(AppConfig.DB_ENC_AES_JSON));
            } else {
                LOGGER.warning("Invalid hash or iv");
                result.put(AppConfig.COMMAND_SUCCESS, MESSAGE);
            }
        } else {
            result.put(AppConfig.ERROR_KEY, AppConfig.AUTHORIZATION_INVALID);
        }

        LOGGER.finest("retrieved hash: " + hashMap.get(AppConfig.DB_REPO_HASH));

        return result;
    }
}
