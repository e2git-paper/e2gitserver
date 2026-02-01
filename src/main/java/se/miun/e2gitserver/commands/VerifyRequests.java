package se.miun.e2gitserver.commands;

import se.miun.e2gitserver.crypto.Sha256;
import se.miun.e2gitserver.crypto.RsaSign;
import se.miun.e2gitserver.commands.database.GetPubRsaKey;
import se.miun.e2gitserver.user.UserCredentials;
import se.miun.e2gitserver.logger.E2GitLogger;
import se.miun.e2gitserver.support.AppConfig;

import java.time.Instant;
import java.util.Map;
import java.util.Arrays;
import java.util.logging.Logger;

/**
 * Singleton class responsible for verifying the authenticity of requests
 * by validating the hash, signature, and timestamp of the command.
 * @author Leif Rogell
 */
public final class VerifyRequests {

    private static VerifyRequests INSTANCE;
    private Sha256 sha256 = new Sha256();
    private RsaSign rsaSign = new RsaSign();
    private GetPubRsaKey getPubRsaKey = new GetPubRsaKey();
    private final Logger LOGGER = E2GitLogger.getLogger(this.getClass());

    private String[] unsignedCommands = {"&=",
        AppConfig.COMMAND_GET_TOTP,
        AppConfig.COMMAND_VALIDATE_TOTP,
        AppConfig.COMMAND_VALIDATE_ACCESS_TOKEN
    };
    private String hash = null;

    private VerifyRequests() { }

    /**
     * Returns the singleton instance of VerifyRequests.
     * @return the single instance of VerifyRequests
     */
    public static VerifyRequests getInstance() {
        if (INSTANCE == null) {
            synchronized (VerifyRequests.class) {
                if (INSTANCE == null) {
                    INSTANCE = new VerifyRequests();
                }
            }
        }
        return INSTANCE;
    }

    /**
     * Verifies the validity of a command by checking its hash, signature,
     * timestamp, and whether it's an unsigned command.
     * @param postDataString the command string to verify
     * @param credentials the user credentials for signature verification
     * @return true if the command is valid, false otherwise
     */
    public boolean verifyCommand(final String postDataString,
                                 final UserCredentials credentials) {

        if (Arrays.stream(unsignedCommands).anyMatch(postDataString::contains)) {
            LOGGER.info("Valid unsigned command");
            return true;
        }

        if (!validateHash(postDataString)) {
            LOGGER.severe("Invalid command hash");
            return false;
        }

        if (!validateSignature(postDataString, credentials)) {
            LOGGER.severe("Invalid command signature");
            return false;
        }

        if (!validateTimestamp(postDataString)) {
            LOGGER.severe("Invalid command timestamp");
            return false;
        }

        LOGGER.info("Valid signed command");
        return true;
    }

    /**
     * Validates the timestamp of the command to ensure it is within an acceptable range.
     * @param postDataString the command string containing the timestamp
     * @return true if the timestamp is valid, false otherwise
     */
    private boolean validateTimestamp(final String postDataString) {
        String timestampStr = extractTimestamp(postDataString);
        long timestamp = Long.parseLong(timestampStr);
        long currentTime = Instant.now().toEpochMilli();
        return (currentTime - timestamp) <= AppConfig.EXPIRATION_TIME;
    }

    /**
     * Extracts the timestamp value from the command string.
     * @param postDataString the command string
     * @return the extracted timestamp
     */
    private String extractTimestamp(final String postDataString) {
        int timestampPosition = postDataString.indexOf("timestamp=");
        int start = timestampPosition + AppConfig.SIGNATURE_OFFSET;
        int end = postDataString.indexOf("&", start);
        return postDataString.substring(start, end);
    }

    /**
     * Validates the command's signature by comparing it against the public RSA key.
     * @param postDataString the command string containing the signature
     * @param credentials the user's credentials for signature verification
     * @return true if the signature is valid, false otherwise
     */
    private boolean validateSignature(final String postDataString,
                                      final UserCredentials credentials) {
        int signatureIndex = postDataString.indexOf("signature=");
        int start = signatureIndex + AppConfig.SIGNATURE_OFFSET;
        String signature = postDataString.substring(start);
        Map<String, String> pubRsaMap = getPubRsaKey.execute(credentials);
        return rsaSign.verifyRsaSignature(hash, signature, pubRsaMap.get(AppConfig.DB_PUB_RSA));
    }

    /**
     * Validates the hash of the command by comparing it to the hash value in the command string.
     * @param postDataString the command string containing the hash
     * @return true if the hash is valid, false otherwise
     */
    private boolean validateHash(final String postDataString) {
        String unhashedString = null;
        String calcHash = null;
        int hashIndex = postDataString.indexOf("&hash=");

        if (hashIndex != -1) {
            unhashedString = postDataString.substring(0, hashIndex);
            int start = hashIndex + AppConfig.HASH_OFFSET;
            int end = postDataString.indexOf("&", start);
            hash = postDataString.substring(start, end);
        } else {
            return false;
        }

        return hash.equals(sha256.generateSha256HexString(unhashedString));
    }
}
