package se.miun.e2gitserver.commands.login;

import se.miun.e2gitserver.commands.Command;
import se.miun.e2gitserver.commands.database.GetEncAesJson;
import se.miun.e2gitserver.commands.database.GetPubRsaKey;
import se.miun.e2gitserver.commands.database.GetServerAllocation;
import se.miun.e2gitserver.user.UserCredentials;
import se.miun.e2gitserver.logger.E2GitLogger;
import se.miun.e2gitserver.support.AppConfig;

import java.util.Map;
import java.util.HashMap;
import java.util.logging.Logger;
import java.util.regex.Pattern;

/**
 * Command for sending the encrypted AES key along with server allocation details.
 * This class processes the server allocation and, if authorized, retrieves and sends
 * the encrypted AES key for the user.
 * @author Leif Rogell
 */
public final class SendEncAes extends BaseCommandLogin implements Command {

    private GetEncAesJson getEncAesJson = new GetEncAesJson();
    private GetPubRsaKey getPubRsaKey = new GetPubRsaKey();
    private Logger LOGGER = E2GitLogger.getLogger(this.getClass());
    private GetServerAllocation getServerAllocation = new GetServerAllocation();
    private final Pattern IPV4_PATTERN =
        Pattern.compile("^(([0-9]|[1-9][0-9]|1[0-9]{2}|2[0-4][0-9]|25[0-5])\\.){3}([0-9]|[1-9][0-9]|1[0-9]{2}|2[0-4][0-9]|25[0-5])$");

    /**
     * Executes the command to retrieve and process the server allocation details
     * and the encrypted AES key for the user.
     * @param credentials the user's credentials used to retrieve the server allocation and AES key
     * @return a map containing the result of the operation, including encrypted AES key and server allocation details
     */
    @Override
    public Map<String, String> execute(final UserCredentials credentials) {
        Map<String, String> result = new HashMap<>();
        Map<String, String> authorizationMap = checkAuthorization.execute(credentials);
        Map<String, String> serverAllocationMap = getServerAllocation.execute(credentials);

        if (authorizationMap.containsKey(AppConfig.COMMAND_SUCCESS)) {
            result = processServerAllocation(serverAllocationMap, authorizationMap, credentials);
        } else {
            LOGGER.severe("Processing server allocation error");
            result.put(AppConfig.ERROR_KEY,
                       AppConfig.AUTHORIZATION_INVALID);
        }

        return result;
    }

    /**
     * Processes the server allocation and updates the result based on authorization status.
     * If authorized, it retrieves the encrypted AES key and includes server details in the result.
     * @param serverAllocationMap the map containing the server allocation details
     * @param authorizationMap the map containing the authorization status
     * @param credentials the user's credentials used to retrieve the encrypted AES key
     * @return a map with the result, including AES key and server allocation details if authorized
     */
    private Map<String, String> processServerAllocation(final Map<String, String> serverAllocationMap,
                                                        final Map<String, String> authorizationMap,
                                                        final UserCredentials credentials) {
        Map<String, String> result = new HashMap<>();
        if (serverAllocationMap.containsKey(AppConfig.COMMAND_SUCCESS)) {
            String ipv4 = serverAllocationMap.get(AppConfig.DB_IPV4);
            String ipv6 = serverAllocationMap.get(AppConfig.DB_IPV6);
            String authStatus = authorizationMap.get(AppConfig.COMMAND_SUCCESS);

            switch (authStatus) {
            case AppConfig.AUTHORIZATION_VALID:
                getEncAesJson.execute(credentials);
                result.put(AppConfig.COMMAND_KEY,
                           AppConfig.COMMAND_DECRYPT_AES_KEY);
                result.put(AppConfig.CREDENTIAL_ENC_AES_KEY,
                           credentials.getEncAesJson());
                result.put(AppConfig.DB_IPV4, ipv4);
                result.put(AppConfig.DB_IPV6, ipv6);
                break;
            case AppConfig.AUTHORIZATION_INVALID:
            case AppConfig.AUTHORIZATION_MISSING:
            case AppConfig.AUTHORIZATION_EXPIRED:
                result.put(AppConfig.ERROR_KEY,
                           authStatus);
                break;
            default:
                break;
            }

        }
        return result;
    }
}
