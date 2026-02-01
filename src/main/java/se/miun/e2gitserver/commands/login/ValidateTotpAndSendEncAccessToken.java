package se.miun.e2gitserver.commands.login;

import se.miun.e2gitserver.commands.Command;
import se.miun.e2gitserver.commands.database.GetTotpSecret;
import se.miun.e2gitserver.commands.database.GetEncPrivRsaJson;
import se.miun.e2gitserver.user.UserCredentials;
import se.miun.e2gitserver.logger.E2GitLogger;
import se.miun.e2gitserver.support.AppConfig;

import com.warrenstrange.googleauth.GoogleAuthenticator;
import java.util.Map;
import java.util.HashMap;
import java.util.logging.Logger;

/**
 * Command to validate a TOTP token and send an encrypted access token.
 * This class verifies the TOTP token, retrieves the encrypted private RSA key,
 * and sends the encrypted access token to the user upon successful validation.
 * @author Leif Rogell
 */
public final class ValidateTotpAndSendEncAccessToken extends BaseCommandLogin implements Command {

    private final Logger LOGGER = E2GitLogger.getLogger(this.getClass());
    private GetTotpSecret getTotpSecret = new GetTotpSecret();
    private GetEncPrivRsaJson getEncPrivRsaJson = new GetEncPrivRsaJson();
    private GoogleAuthenticator gAuth = new GoogleAuthenticator();
    private EncryptAccessToken encryptAccessToken = new EncryptAccessToken();

    private final String ERROR_MESSAGE = "Invalid TOTP token";

    /**
     * Executes the TOTP validation process and sends the encrypted access token if the token is valid.
     * First, retrieves the TOTP secret and then validates the TOTP token.
     * If valid, it retrieves and encrypts the access token and sends it to the user.
     * @param credentials the user's credentials containing TOTP data
     * @return a map containing the result of the command execution
     */
    @Override
    public Map<String, String> execute(final UserCredentials credentials) {
        Map<String, String> response = getTotpSecret.execute(credentials);
        return response.containsKey(AppConfig.COMMAND_SUCCESS)
            ? validateTotpToken(credentials) : response;
    }

    /**
     * Validates the TOTP token provided by the user.
     * If the token is valid, retrieves the encrypted private RSA key and the encrypted access token,
     * and adds them to the result map. Also adds a command to decrypt the access token.
     * @param credentials the user's credentials containing TOTP token and secret
     * @return a map containing the result of the TOTP validation and encrypted data
     */
    private Map<String, String> validateTotpToken(final UserCredentials credentials) {
        Map<String, String> result = new HashMap<>();
        boolean isValid = gAuth.authorize(credentials.getTotpSecret(),
                                          Integer.parseInt(credentials.getTotpToken()));

        if (isValid) {
            addToResult(result,
                        getEncPrivRsaJson.execute(credentials),
                        AppConfig.CREDENTIAL_ENC_PRIV_RSA_KEY,
                        s -> s.substring(1, s.length() - 1),
                        credentials);
            addToResult(result,
                        encryptAccessToken.execute(credentials),
                        AppConfig.CREDENTIAL_ENC_ACCESS_TOKEN,
                        s -> credentials.getEncAccessToken(),
                        credentials);
            result.put(AppConfig.COMMAND_KEY,
                       AppConfig.COMMAND_DECRYPT_ACCESS_TOKEN);
        } else {
            result.put(AppConfig.ERROR_KEY,
                       ERROR_MESSAGE);
            LOGGER.warning("Invalid totp token");
        }

        return result;
    }
}
