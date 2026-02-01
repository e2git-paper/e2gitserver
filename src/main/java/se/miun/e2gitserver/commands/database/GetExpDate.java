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
 * Command to retrieve the expiration date of an account from the database.
 * This class executes a query to fetch the expiration date associated with a specific account.
 * @author Leif Rogell
 */
public final class GetExpDate extends BaseCommandDatabase implements Command {

    private final Logger LOGGER = E2GitLogger.getLogger(this.getClass());
    private final String ERROR_MESSAGE = "Cannot retrieve expiration date";

    /**
     * Executes the command to fetch the expiration date for a given account from the database.
     * @param credentials The user's credentials, which include the account number.
     * @return A map containing the expiration date if successful, or an error message if the operation fails.
     */
    @Override
    public Map<String, String> execute(final UserCredentials credentials) {

        Document query = new Document(AppConfig.CREDENTIAL_ACCOUNT_NR,
                                      credentials.getAccountNumber());

        return findOneDocument(AppConfig.DB_COLLECTION_ACCOUNTS, query,
                               List.of(AppConfig.DB_ACCOUNT_EXP_DATE),
                               ERROR_MESSAGE);
    }
}
