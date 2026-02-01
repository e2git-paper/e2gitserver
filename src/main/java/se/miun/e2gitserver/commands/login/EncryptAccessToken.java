package se.miun.e2gitserver.commands.login;

import se.miun.e2gitserver.commands.Command;
import se.miun.e2gitserver.commands.database.SetAccessToken;
import se.miun.e2gitserver.commands.database.GetPubRsaKey;
import se.miun.e2gitserver.user.UserCredentials;
import se.miun.e2gitserver.logger.E2GitLogger;
import se.miun.e2gitserver.crypto.RsaEncrypt;
import se.miun.e2gitserver.crypto.GenerateAccessToken;
import se.miun.e2gitserver.support.AppConfig;

import java.util.Map;
import java.util.logging.Logger;

/**
 * Command that encrypts the access token for a user using RSA encryption.
 * It retrieves the public RSA key, generates an access token, encrypts it,
 * and stores the encrypted token in the database.
 * @author Leif Rogell
 */
public final class EncryptAccessToken extends BaseCommandLogin implements Command {

    private RsaEncrypt encrypter = new RsaEncrypt();
    private GenerateAccessToken tokenGenerator = new GenerateAccessToken();
    private SetAccessToken setAccessToken = new SetAccessToken();
    private GetPubRsaKey getPubRsaKey = new GetPubRsaKey();
    private final Logger LOGGER = E2GitLogger.getLogger(this.getClass());

    /**
     * Executes the process of encrypting the access token and storing it.
     * Retrieves the public RSA key, generates the access token, encrypts it,
     * and saves the encrypted token to the database.
     * @param credentials the user's credentials
     * @return a map containing the success message or error information
     */
    @Override
    public Map<String, String> execute(final UserCredentials credentials) {
        Map<String, String> rsaKeyMap = getPubRsaKey.execute(credentials);
        if (!rsaKeyMap.containsKey(AppConfig.COMMAND_SUCCESS)) {
            return Map.of(AppConfig.ERROR_KEY,
                          AppConfig.ERROR_RSA_ENCRYPTION_FAILED);
        }

        String pubRsaJson = rsaKeyMap.get(AppConfig.DB_PUB_RSA);
        String accessToken = tokenGenerator.getAccessToken(credentials);
        String encAccessToken = encrypter.encryptRsa(accessToken, pubRsaJson);

        if (encAccessToken.equals(AppConfig.ERROR_KEY)) {
            LOGGER.severe("Access Token Encryption Error");
            return Map.of(AppConfig.ERROR_KEY,
                          AppConfig.ERROR_RSA_ENCRYPTION_FAILED);
        }

        credentials.setEncAccessToken(encAccessToken);
        setAccessToken.execute(credentials);

        return Map.of(AppConfig.COMMAND_SUCCESS,
                      "Access token encrypted");
    }
}
