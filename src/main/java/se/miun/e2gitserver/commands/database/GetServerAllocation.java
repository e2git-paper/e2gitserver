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
 * Command to retrieve the current server allocation details (IPv4 and IPv6) for a user's account from the database.
 * This class executes a query to fetch the server allocation details associated with a specific user.
 * @author Leif Rogell
 */
public final class GetServerAllocation extends BaseCommandDatabase implements Command {

    private final Logger LOGGER = E2GitLogger.getLogger(this.getClass());
    private final String ERROR_MESSAGE = "Could not retrieve current server allocation";

    /**
     * Executes the command to fetch the server allocation details (IPv4 and IPv6) for a given user.
     * @param credentials The user's credentials, which include the account number.
     * @return A map containing the IPv4 and IPv6 server allocation details if successful.
     */
    @Override
    public Map<String, String> execute(final UserCredentials credentials) {

        Document query = new Document(AppConfig.CREDENTIAL_ACCOUNT_NR,
                                      credentials.getAccountNumber());

        Map<String, String> result = findOneDocument(AppConfig.DB_COLLECTION_SERVERALLOCATION,
                                                     query,
                                                     List.of(AppConfig.DB_IPV4,
                                                             AppConfig.DB_IPV6),
                                                     ERROR_MESSAGE);


        if (result.containsKey(AppConfig.COMMAND_SUCCESS)) {
            result.put(AppConfig.DB_IPV4, result.get(AppConfig.DB_IPV4));
            result.put(AppConfig.DB_IPV6, result.get(AppConfig.DB_IPV6));
        } else {
            LOGGER.severe(result.get(AppConfig.ERROR_KEY));
        }

        return result;
    }
}
