package se.miun.e2gitserver.commands.database;

import se.miun.e2gitserver.commands.Command;
import se.miun.e2gitserver.user.UserCredentials;
import se.miun.e2gitserver.user.NewUserCredentials;
import se.miun.e2gitserver.logger.E2GitLogger;
import se.miun.e2gitserver.support.AppConfig;

import org.bson.Document;

import java.util.Map;
import java.util.logging.Logger;

/**
 * Handles the creation and saving of a new user in the database.
 * Implements the Command interface to execute the process of adding a new user with randomly generated credentials.
 * @author Leif Rogell
 */
public final class SetNewUser extends BaseCommandDatabase implements Command {

    private final Logger LOGGER = E2GitLogger.getLogger(this.getClass());
    private NewUserCredentials newCredentials = NewUserCredentials.getInstance();
    private final String ERROR_MESSAGE = AppConfig.ERROR_NO_FREE_USERS;

    /**
     * Executes the command to create and save a new user to the database.
     * It retrieves a random username from the database, generates new credentials for the user, and saves them.
     * @param credentials The user's credentials, which include the account number for the new user.
     * @return A map containing the result of the operation, either success or an error message.
     */
    @Override
    public Map<String, String> execute(final UserCredentials credentials) {

        Map<String, String> randomUsername = findRandomDocument(AppConfig.DB_COLLECTION_USERNAMES,
                                                                AppConfig.DB_USERNAME,
                                                                ERROR_MESSAGE);

        Document newUser = new Document(AppConfig.CREDENTIAL_ACCOUNT_NR, credentials.getAccountNumber())
            .append(AppConfig.DB_USERNAME, randomUsername.get(AppConfig.DB_USERNAME))
            .append(AppConfig.DB_ADMIN, false)
            .append(AppConfig.DB_TOTP_SECRET, newCredentials.getTotpSecret())
            .append(AppConfig.DB_ENC_AES_JSON, newCredentials.getEncAesKey())
            .append(AppConfig.DB_PUB_RSA, newCredentials.getPubRsa())
            .append(AppConfig.DB_ENC_PRIV_RSA_JSON, newCredentials.getEncPrivRsa());

        return saveDocument(AppConfig.DB_COLLECTION_USERS,
                            newUser, ERROR_MESSAGE);
    }
}
