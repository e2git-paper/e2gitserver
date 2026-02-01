package se.miun.e2gitserver.crypto;

import se.miun.e2gitserver.support.AppConfig;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.math.BigInteger;
import java.security.KeyFactory;
import java.security.PublicKey;
import java.security.Signature;
import java.security.spec.RSAPublicKeySpec;
import java.util.Base64;

/**
 * Utility class for RSA signature verification.
 * @author Leif Rogell
 */
public final class RsaSign {

    /**
     * Verifies an RSA signature.
     * @param originalString the original string that was signed
     * @param signedString the signed string to verify
     * @param publicKeyJson a JSON string containing the RSA public key with fields "n" and "e"
     * @return true if the signature is valid, false otherwise
     */
    public boolean verifyRsaSignature(final String originalString,
                                      final String signedString,
                                      final String publicKeyJson) {
        try {
            JsonNode publicKeyNode =
                new ObjectMapper().readTree(publicKeyJson);
            BigInteger modulus =
                new BigInteger(1, Base64.getUrlDecoder().decode(publicKeyNode.get("n").asText()));
            BigInteger exponent =
                new BigInteger(1, Base64.getUrlDecoder().decode(publicKeyNode.get("e").asText()));
            
            PublicKey publicKey =
                KeyFactory.getInstance(AppConfig.CRYPTO_RSA)
                .generatePublic(new RSAPublicKeySpec(modulus, exponent));

            Signature signature = Signature.getInstance(AppConfig.CRYPTO_RSA_SIGNATURE_ALGORITHM);

            signature.initVerify(publicKey);
            signature.update(originalString.getBytes());

            byte[] signedBytes = Base64.getUrlDecoder().decode(signedString);

            return signature.verify(signedBytes);
        } catch (Exception e) {
            return false;
        }
    }
}
