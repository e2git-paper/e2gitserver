package se.miun.e2gitserver.crypto;

import se.miun.e2gitserver.support.AppConfig;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.IntStream;
import java.util.stream.Collectors;

/**
 * Utility class for generating SHA-256 hashes of files.
 * @author Leif Rogell
 */
public final class Sha256File {

    /**
     * Generates a SHA-256 hash of the file at the specified path and returns it as a hexadecimal string.
     * @param filePath the path of the file to hash
     * @return the SHA-256 hash of the file as a hexadecimal string
     * @throws RuntimeException if the file cannot be read or the SHA-256 algorithm is not available
     */
    public String generateSha256HexString(final String filePath) {
        try {
            MessageDigest md = MessageDigest.getInstance(AppConfig.CRYPTO_SHA_256);
            byte[] fileBytes = Files.readAllBytes(Path.of(filePath));
            byte[] digest = md.digest(fileBytes);
            return bytesToHex(digest);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 algorithm not found", e);
        } catch (IOException e) {
            throw new RuntimeException("Failed to read the file: " + filePath, e);
        }
    }

    /**
     * Converts a byte array into a hexadecimal string representation.
     * @param bytes the byte array to convert
     * @return the hexadecimal string representation of the byte array
     */
    private String bytesToHex(final byte[] bytes) {
        return IntStream.range(0, bytes.length)
            .mapToObj(i -> String.format("%02x", bytes[i]))
            .collect(Collectors.joining());
     }
}
