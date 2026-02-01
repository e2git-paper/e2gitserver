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
 * Retrieves the public RSA key for a given user from the database.
 * Implements the Command interface for executing the command to fetch the public key.
 * @author Leif Rogell
 */
public final class GetPubRsaKey extends BaseCommandDatabase implements Command {

    private final Logger LOGGER = E2GitLogger.getLogger(this.getClass());
    private final String ERROR_MESSAGE = "Could not retrieve pub rsa key";

    /**
     * Executes the command to retrieve the public RSA key for the user.
     * The method queries the database using the user's account number and username.
     * @param credentials The user's credentials, including account number and username.
     * @return A map containing the result of the query, which includes the public RSA key.
     */
    @Override
    public Map<String, String> execute(final UserCredentials credentials) {

        Document query = new Document(AppConfig.CREDENTIAL_ACCOUNT_NR,
                                      credentials.getAccountNumber())
            .append(AppConfig.CREDENTIAL_USERNAME,
                    new Document("$regex", "^" + credentials.getUsername() + "$").append("$options", "i"));

        return findOneDocument(AppConfig.DB_COLLECTION_USERS, query,
                               List.of(AppConfig.DB_PUB_RSA),
                               ERROR_MESSAGE);
    }
}
