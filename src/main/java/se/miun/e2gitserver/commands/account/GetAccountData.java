package se.miun.e2gitserver.commands.account;

import se.miun.e2gitserver.commands.Command;
import se.miun.e2gitserver.commands.database.GetMaxNumUsers;
import se.miun.e2gitserver.commands.database.GetTotalNumUsers;
import se.miun.e2gitserver.commands.database.GetMaxStorage;
import se.miun.e2gitserver.commands.database.GetRepoTotalSize;
import se.miun.e2gitserver.commands.database.GetTotalNumRepos;
import se.miun.e2gitserver.user.UserCredentials;
import se.miun.e2gitserver.logger.E2GitLogger;
import se.miun.e2gitserver.support.AppConfig;

import java.util.Map;
import java.util.HashMap;
import java.util.logging.Logger;

/**
 * Command that retrieves account-related data such as user limits, storage, and repository statistics.
 * @author Leif Rogell
 */
public final class GetAccountData extends BaseCommandAccount implements Command {

    private final Logger LOGGER = E2GitLogger.getLogger(this.getClass());
    private GetMaxNumUsers getMaxNumUsers = new GetMaxNumUsers();
    private GetTotalNumUsers getTotalNumUsers = new GetTotalNumUsers();
    private GetMaxStorage getMaxStorage = new GetMaxStorage();
    private GetRepoTotalSize getRepoTotalSize = new GetRepoTotalSize();
    private GetTotalNumRepos getTotalNumRepos = new GetTotalNumRepos();
    //private GetExpDate getExpDate = new GetExpDate();

    /**
     * Executes the command to retrieve account data after validating the user's authorization.
     * @param credentials the user credentials to authenticate the operation
     * @return a map containing the account data such as user limits, storage usage, and number of repositories
     */
    @Override
    public Map<String, String> execute(final UserCredentials credentials) {
        Map<String, String> authorizationMap = checkAuthorization.execute(credentials);

        return authorizationMap.containsValue(AppConfig.AUTHORIZATION_VALID)
            ? fetchData(credentials)
            : Map.of(AppConfig.ERROR_KEY, authorizationMap.get(AppConfig.ERROR_KEY));
    }

    /**
     * Retrieves account-related data including max users, total users, max storage, and repository details.
     * Adds each piece of data to the result map.
     * @param credentials the user credentials to fetch account data for
     * @return a map containing various account statistics
     */
    private Map<String, String> fetchData(final UserCredentials credentials) {
        Map<String, String> result = new HashMap<>();
        addDataToResult(result,
                        getMaxNumUsers.execute(credentials),
                        AppConfig.DB_ACCOUNT_MAX_USERS);
        addDataToResult(result,
                        getTotalNumUsers.execute(credentials),
                        AppConfig.DB_ACCOUNT_TOTAL_USERS);
        addDataToResult(result,
                        getMaxStorage.execute(credentials),
                        AppConfig.DB_ACCOUNT_MAX_STORAGE);
        addDataToResult(result,
                        getRepoTotalSize.execute(credentials),
                        AppConfig.DB_ACCOUNT_TOTAL_SIZE);
        addDataToResult(result,
                        getTotalNumRepos.execute(credentials),
                        AppConfig.DB_ACCOUNT_TOTAL_REPOS);
        result.put(AppConfig.DB_ACCOUNT_EXP_DATE, "2025-08-19");
        /*addDataToResult(result,
                        getExpDate.execute(),
                        AppConfig.DB_ACCOUNT_EXP_DATE);*/
        return result;
    }
}
