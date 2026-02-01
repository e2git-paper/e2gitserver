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
 * Command to retrieve the TOTP (Time-based One-Time Password) secret for a user from the database.
 * This class executes a query to fetch the TOTP secret associated with a specific user.
 * @author Leif Rogell
 */
public final class GetTotpSecret extends BaseCommandDatabase implements Command {

    private final Logger LOGGER = E2GitLogger.getLogger(this.getClass());
    private final String ERROR_MESSAGE = "Unknown AccountNr and/or Username";

    /**
     * Executes the command to fetch the TOTP secret for a given user from the database.
     * @param credentials The user's credentials, which include the account number and username.
     * @return A map containing the TOTP secret if successful, or an error message if the operation fails.
     */
    @Override
    public Map<String, String> execute(final UserCredentials credentials) {

        Document query = new Document(AppConfig.CREDENTIAL_ACCOUNT_NR,
                                      credentials.getAccountNumber())
            .append(AppConfig.CREDENTIAL_USERNAME,
                    new Document("$regex", "^" + credentials.getUsername() + "$")
                    .append("$options", "i"));

        Map<String, String> result = findOneDocument(AppConfig.DB_COLLECTION_USERS,
                                                     query,
                                                     List.of(AppConfig.DB_TOTP_SECRET),
                                                     ERROR_MESSAGE);

        if (result.containsKey(AppConfig.COMMAND_SUCCESS)) {
            credentials.setTotpSecret(result.get(AppConfig.DB_TOTP_SECRET));
            LOGGER.info(result.get(AppConfig.DB_TOTP_SECRET));
        } else {
            LOGGER.warning(result.get(AppConfig.ERROR_KEY));
        }

        return result;
    }
}
