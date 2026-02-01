package se.miun.e2gitserver.commands.database;

import se.miun.e2gitserver.user.UserCredentials;
import se.miun.e2gitserver.logger.E2GitLogger;
import se.miun.e2gitserver.support.AppConfig;

import org.bson.Document;

import java.util.Map;
import java.util.HashMap;
import java.util.Locale;
import java.util.logging.Logger;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;

/**
 * Abstract base class for handling authorization commands in the system.
 * It provides common methods for token validation and expiration checks.
 * @author Leif Rogell
 */
public abstract class BaseCommandAuthorization extends BaseCommandDatabase {

    private final Logger LOGGER = E2GitLogger.getLogger(this.getClass());
    private final String ERROR_MESSAGE_TOKEN = "Could not update access token";

    /**
     * Checks if the provided date has expired based on the system's expiration period.
     * @param dateStr The expiration date as a string.
     * @return True if the date has expired, otherwise false.
     */
    private boolean isExpired(final String dateStr) {
        LocalDate givenDate = LocalDate.parse(dateStr,
                                              DateTimeFormatter.ofPattern("EEE MMM dd HH:mm:ss zzz yyyy",
                                                                          Locale.ENGLISH));
        LocalDate today = LocalDate.now();
        long daysDifference = ChronoUnit.DAYS.between(givenDate, today);

        return daysDifference > AppConfig.EXP_PERIOD;
    }

    /**
     * Checks if the provided timestamp has expired based on the system's expiration time.
     * @param timestamp The timestamp as a string.
     * @return True if the token has expired, otherwise false.
     */
    private boolean isAuthorizationExpired(final String timestamp) {
        try {
            long providedTime = Long.parseLong(timestamp);
            long currentTime = System.currentTimeMillis();
            long expirationTime = AppConfig.AUTHORIZATION_EXPIRATION_MINUTES
                * AppConfig.MINUTE_MILLI_MULTIPLIER;

            return (currentTime - providedTime) > expirationTime;
        } catch (NumberFormatException e) {
            LOGGER.severe("Invalid timestamp format: " + timestamp);
            return true;
        }
    }

    /**
     * Updates the timestamp for the user's access token to the current system time.
     * @param credentials The user's credentials containing account number and username.
     */
    private void updateTimestampToCurrent(final UserCredentials credentials) {

        Document filter = new Document("accountnr", credentials.getAccountNumber())
            .append("username", credentials.getUsername());

        Document update = new Document("$set", new Document("timestamp", System.currentTimeMillis()));

        Map<String, String> result = updateDocument(AppConfig.DB_COLLECTION_ACCESSTOKEN,
                                                    filter, update, ERROR_MESSAGE_TOKEN);
    }

    /**
     * Validates the access token by checking its expiration and authenticity.
     * @param result The result containing token and timestamp information.
     * @param credentials The user's credentials.
     * @return A map containing success or error messages based on the token validation.
     */
    protected Map<String, String> validateToken(final Map<String, String> result,
                                                final UserCredentials credentials) {
        String token = result.get(AppConfig.DB_ACCESS_TOKEN);
        String timestamp = String.valueOf(result.get(AppConfig.DB_TIMESTAMP));
        String expDate = result.get(AppConfig.DB_ACCOUNT_EXP_DATE);
        Map<String, String> response = new HashMap<>();

        if (token.equals(credentials.getSubmittedAccessToken())) {
            if (isExpired(expDate)) {
                LOGGER.warning("Expired account");
                response.put(AppConfig.ERROR_KEY, AppConfig.ACCOUNT_EXPIRED);
            } else if (isAuthorizationExpired(timestamp)) {
                LOGGER.warning("Expired access token");
                response.put(AppConfig.ERROR_KEY, AppConfig.AUTHORIZATION_EXPIRED);
            } else {
                response.put(AppConfig.COMMAND_SUCCESS,
                             AppConfig.AUTHORIZATION_VALID);
                updateTimestampToCurrent(credentials);
            }
        } else {
            LOGGER.warning("Invalid access token");
            response.put(AppConfig.ERROR_KEY, AppConfig.AUTHORIZATION_INVALID);
        }
        return response;
    }
}
