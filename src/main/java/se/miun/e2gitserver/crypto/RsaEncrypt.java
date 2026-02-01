package se.miun.e2gitserver.crypto;

import se.miun.e2gitserver.support.AppConfig;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import javax.crypto.Cipher;
import javax.crypto.spec.OAEPParameterSpec;
import javax.crypto.spec.PSource;
import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.security.KeyFactory;
import java.security.PublicKey;
import java.security.spec.RSAPublicKeySpec;
import java.security.spec.MGF1ParameterSpec;
import java.util.Base64;

/**
 * Utility class for RSA encryption using a public key in JSON format.
 * @author Leif Rogell
 */
public class RsaEncrypt {

    /**
     * Encrypts the given plaintext using the RSA encryption algorithm and a public key in JSON format.
     * The public key should include the modulus (n) and exponent (e) in Base64 URL encoding.
     * @param plaintext the text to be encrypted
     * @param publicKeyJson the RSA public key in JSON format (Base64 URL encoded 'n' and 'e')
     * @return the encrypted text, encoded in Base64, or "ERROR" if the encryption fails
     */
    public String encryptRsa(final String plaintext, final String publicKeyJson) {
        try {
            JsonNode publicKeyNode = new ObjectMapper().readTree(publicKeyJson);
            BigInteger modulus = new BigInteger(1, Base64.getUrlDecoder().decode(publicKeyNode.get("n").asText()));
            BigInteger exponent = new BigInteger(1, Base64.getUrlDecoder().decode(publicKeyNode.get("e").asText()));

            PublicKey publicKey = KeyFactory.getInstance(AppConfig.CRYPTO_RSA)
                                            .generatePublic(new RSAPublicKeySpec(modulus, exponent));

            Cipher cipher = Cipher.getInstance(AppConfig.CRYPTO_RSA_OAEP);
            cipher.init(Cipher.ENCRYPT_MODE, publicKey, createOaepParams());

            return Base64.getEncoder().encodeToString(cipher.doFinal(plaintext.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception e) {
            return AppConfig.ERROR_KEY;
        }
    }

    /**
     * Creates the OAEP (Optimal Asymmetric Encryption Padding) parameters for RSA encryption.
     * @return an OAEPParameterSpec object configured with SHA-512 and MGF1 with SHA-512
     */
    private OAEPParameterSpec createOaepParams() {
        return new OAEPParameterSpec(AppConfig.CRYPTO_SHA_512,
                                     AppConfig.CRYPTO_MGF,
                                     MGF1ParameterSpec.SHA512,
                                     PSource.PSpecified.DEFAULT);
    }
}
