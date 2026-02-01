package se.miun.e2gitserver.crypto;

import se.miun.e2gitserver.support.AppConfig;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.stream.IntStream;
import java.util.stream.Collectors;

/**
 * Utility class for generating SHA-256 hash strings.
 * @author Leif Rogell
 */
public final class Sha256 {

    /**
     * Generates a SHA-256 hash of the given input and returns it as a hexadecimal string.
     * @param input the input string to be hashed
     * @return the SHA-256 hash of the input as a hexadecimal string
     * @throws RuntimeException if the SHA-256 algorithm is not found
     */
    public String generateSha256HexString(final String input) {
        try {
            MessageDigest md = MessageDigest.getInstance(AppConfig.CRYPTO_SHA_256);
            byte[] digest = md.digest(input.getBytes());
            return bytesToHex(digest);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Converts a byte array to a hexadecimal string.
     * @param bytes the byte array to be converted
     * @return the hexadecimal string representation of the byte array
     */
    private String bytesToHex(final byte[] bytes) {
        return IntStream.range(0, bytes.length)
            .mapToObj(i -> String.format("%02x", bytes[i]))
            .collect(Collectors.joining());
     }
}
