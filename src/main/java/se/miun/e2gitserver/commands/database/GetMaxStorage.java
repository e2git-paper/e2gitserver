package se.miun.e2gitserver.commands.database;

import se.miun.e2gitserver.commands.Command;
import se.miun.e2gitserver.logger.E2GitLogger;
import se.miun.e2gitserver.user.UserCredentials;
import se.miun.e2gitserver.support.AppConfig;

import org.bson.Document;

import java.util.Map;
import java.util.List;
import java.util.logging.Logger;

public final class GetMaxStorage extends BaseCommandDatabase implements Command {

    private final Logger LOGGER = E2GitLogger.getLogger(this.getClass());
    private final String ERROR_MESSAGE = "Cannot get Max Storage for Account";

    @Override public Map<String, String> execute(final UserCredentials credentials) {

        Document query = new Document(AppConfig.CREDENTIAL_ACCOUNT_NR,
                                      credentials.getAccountNumber());

        Map<String, String> result = findOneDocument(AppConfig.DB_COLLECTION_ACCOUNTS,
                                                     query,
                                                     List.of(AppConfig.DB_ACCOUNT_MAX_STORAGE),
                                                     ERROR_MESSAGE);

        if (result.containsKey(AppConfig.COMMAND_SUCCESS)) {
            LOGGER.info(result.get(AppConfig.DB_ACCOUNT_MAX_STORAGE));
        } else {
            LOGGER.warning(result.get(AppConfig.ERROR_KEY));
        }

        return result;
    }
}
