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
 * Command to retrieve the encrypted AES JSON key for a specific user from the database.
 * @author Leif Rogell
 */
public final class GetEncAesJson extends BaseCommandDatabase implements Command {

    private final Logger LOGGER = E2GitLogger.getLogger(this.getClass());
    private final String ERROR_MESSAGE = "Could not retrieve end aes key";

    /**
     * Executes the command to fetch the encrypted AES JSON key for the specified user.
     * @param credentials the user credentials to authenticate the operation
     * @return a map containing the encrypted AES JSON key or an error message
     */
    @Override
    public Map<String, String> execute(final UserCredentials credentials) {

        Document query = new Document(AppConfig.CREDENTIAL_ACCOUNT_NR,
                                      credentials.getAccountNumber())
            .append(AppConfig.CREDENTIAL_USERNAME,
                    new Document("$regex", "^" + credentials.getUsername() + "$").append("$options", "i"));

        Map<String, String> result = findOneDocument(AppConfig.DB_COLLECTION_USERS,
                                                     query,
                                                     List.of(AppConfig.DB_ENC_AES_JSON),
                                                     ERROR_MESSAGE);

        if (result.containsKey(AppConfig.COMMAND_SUCCESS)) {
            credentials.setEncAesJson(result.get(AppConfig.DB_ENC_AES_JSON));
            LOGGER.info(result.get(AppConfig.DB_ENC_AES_JSON));
        } else {
            LOGGER.severe(result.get(AppConfig.ERROR_KEY));
        }

        return result;
    }
}
