package se.miun.e2gitserver.crypto;

import se.miun.e2gitserver.user.UserCredentials;
import se.miun.e2gitserver.support.AppConfig;

import java.security.SecureRandom;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * Utility class for generating secure access tokens for user authentication.
 * @author Leif Rogell
 */
public final class GenerateAccessToken {

    private final SecureRandom random = new SecureRandom();

    /**
     * Generates a random access token of a predefined length using characters from a configured set.
     * @return a randomly generated access token string
     */
    private String generateRandomAccessToken() {
        return IntStream.range(0, AppConfig.ACCESS_TOKEN_LENGTH)
                        .map(i -> random.nextInt(AppConfig.ACCESS_TOKEN_CHARACTERS.length()))
                        .mapToObj(AppConfig.ACCESS_TOKEN_CHARACTERS::charAt)
                        .map(Object::toString)
                        .collect(Collectors.joining());
    }

    /**
     * Generates a new access token for the provided user credentials and sets it.
     * @param credentials the user credentials to associate the access token with
     * @return the generated access token
     */
    public String getAccessToken(final UserCredentials credentials) {
        String token = generateRandomAccessToken();
        credentials.setAccessToken(token);
        return token;
    }
}

