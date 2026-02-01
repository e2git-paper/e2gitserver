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
 * Retrieves the encrypted private RSA key in JSON format for a given user.
 * Implements the Command interface to execute the database query and return the result.
 * @author Leif Rogell
 */
public final class GetEncPrivRsaJson extends BaseCommandDatabase implements Command {

    private final Logger LOGGER = E2GitLogger.getLogger(this.getClass());
    private final String ERROR_MESSAGE = "Could not retrieve enc priv rsa json";

    /**
     * Executes the command to retrieve the encrypted private RSA key in JSON format for a user.
     * The method queries the database using the user's account number and username,
     * and fetches the encrypted private RSA key in JSON format.
     * @param credentials The user's credentials, including account number and username.
     * @return A map containing the result of the operation or an error message if retrieval fails.
     */
    @Override
    public Map<String, String> execute(final UserCredentials credentials) {

        Document query = new Document(AppConfig.CREDENTIAL_ACCOUNT_NR,
                                      credentials.getAccountNumber())
            .append(AppConfig.CREDENTIAL_USERNAME,
                    new Document("$regex", "^" + credentials.getUsername() + "$").append("$options", "i"));

        Map<String, String> result = findOneDocument(AppConfig.DB_COLLECTION_USERS,
                                                     query,
                                                     List.of(AppConfig.DB_ENC_PRIV_RSA_JSON),
                                                     ERROR_MESSAGE);

        if (result.containsKey(AppConfig.COMMAND_SUCCESS)) {
            credentials.setEncPrivRsaJson(result.get(AppConfig.DB_ENC_PRIV_RSA_JSON).replace(",", ";"));
        }

        return result;
    }
}
