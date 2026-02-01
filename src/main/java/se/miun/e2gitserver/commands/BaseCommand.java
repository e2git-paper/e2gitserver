package se.miun.e2gitserver.commands;

import se.miun.e2gitserver.user.CurrentUserRepo;
import se.miun.e2gitserver.crypto.RsaSign;
import se.miun.e2gitserver.support.AppConfig;

import java.time.Instant;

/**
 * Abstract base class for commands, providing common functionality for signature validation
 * and timestamp validation. This class is extended by other command classes to share logic.
 * @author Leif Rogell
 */
public abstract class BaseCommand {

    protected CurrentUserRepo currentRepo = CurrentUserRepo.getInstance();
    protected RsaSign rsaSign = new RsaSign();

    /**
     * Validates the signature of the original string using RSA public key.
     * @param originalString the original string to be validated
     * @param signedString the signed string to verify
     * @param pubRsaJson the RSA public key in JSON format
     * @return true if the signature is valid, false otherwise
     */
    protected boolean validateSignature(final String originalString,
                                        final String signedString,
                                        final String pubRsaJson) {
        return rsaSign.verifyRsaSignature(originalString,
                                          signedString,
                                          pubRsaJson);
    }

    /**
     * Validates the timestamp by comparing it with the current time to ensure it's within an allowed range.
     * @param timestamp the timestamp to validate
     * @param seconds the allowed difference in seconds from the current time
     * @return true if the timestamp is valid, false otherwise
     * @throws IllegalArgumentException if the timestamp is invalid or cannot be parsed
     */
    protected boolean validateTimestamp(final String timestamp,
                                         final int seconds) {
        long unixTimeMillis;

        StringBuilder digits = new StringBuilder();
        for (char c : timestamp.toCharArray()) {
            if (Character.isDigit(c)) {
                digits.append(c);
            }
        }

        try {
            unixTimeMillis = Long.parseLong(digits.toString());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Could not extract timestamp");
        }

        long currentTimeMillis = Instant.now().toEpochMilli();
        long differenceMillis = currentTimeMillis - unixTimeMillis;

        return differenceMillis < seconds * AppConfig.MILLISECONDS_FACTOR;
    }
}
