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
 * Command to retrieve the encrypted AES JSON key for a specific user and repo from the database.
 * @author Leif Rogell
 */
public final class GetRepoEncAes extends BaseCommandDatabase implements Command {

    private final Logger LOGGER = E2GitLogger.getLogger(this.getClass());
    private final String ERROR_MESSAGE = "Could not retrieve enc aes key";

    /**
     * Executes the command to fetch the encrypted AES JSON key for the specified user and repo.
     * @param credentials the user credentials to authenticate the operation
     * @return a map containing the encrypted AES JSON key or an error message
     */
    @Override
    public Map<String, String> execute(final UserCredentials credentials) {
        
        Document query = new Document(AppConfig.CREDENTIAL_ACCOUNT_NR,
                                      credentials.getAccountNumber())
            .append(AppConfig.DB_REPO_NAME_HASH, currentRepo.getRepoNameHash());

        Document elemMatch = new Document(AppConfig.DB_USERNAME,
                                          new Document("$regex", "^"
                                                       + credentials.getUsername()
                                                       + AppConfig.DOLLAR).append("$options", "i"));

        Map<String, String> result = findOneDocument(AppConfig.DB_COLLECTION_REPOS,
                                                     query,
                                                     AppConfig.DB_REPO_KEYS,
                                                     elemMatch,
                                                     ERROR_MESSAGE);

        if (result.containsKey(AppConfig.COMMAND_SUCCESS)) {
            String encValue = result.get(AppConfig.DB_ENC_AES_JSON);
            credentials.setEncAesJson(encValue);
            LOGGER.info(encValue);
        } else {
            LOGGER.severe(result.get(AppConfig.ERROR_KEY));
        }

        return result;
    }
}
