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
 * Command for retrieving a user's username from the database based on their account number and username.
 * This class queries the database to fetch the username associated with the provided credentials.
 * @author Leif Rogell
 */
public final class GetUsername extends BaseCommandDatabase implements Command {

    private final Logger LOGGER = E2GitLogger.getLogger(this.getClass());
    private final String ERROR_MESSAGE = "Unknown AccountNr and/or Username";

    /**
     * Executes the command to fetch the username from the database.
     * @param credentials The user's credentials containing the account number and username.
     * @return A map containing the username if found, or an error message if not.
     */
    @Override
    public Map<String, String> execute(final UserCredentials credentials) {

        Document query = new Document(AppConfig.CREDENTIAL_ACCOUNT_NR,
                                      credentials.getAccountNumber())
            .append(AppConfig.CREDENTIAL_USERNAME,
                    new Document("$regex", "^" + credentials.getUsername() + "$")
                    .append("$options", "i"));

        return findOneDocument(AppConfig.DB_COLLECTION_USERS, query,
                               List.of(AppConfig.DB_USERNAME),
                               ERROR_MESSAGE);
    }
}

