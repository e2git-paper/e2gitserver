package se.miun.e2gitserver.user;

import se.miun.e2gitserver.support.FileUtils;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

public class NewUserCredentials {

    private static NewUserCredentials INSTANCE;

    private String encPrivRsa;
    private String pubRsa;
    private String encAesKey;
    private String username;
    private String totpSecret;

    private NewUserCredentials() { }

    public static NewUserCredentials getInstance() {
        if (INSTANCE == null) {
            INSTANCE = new NewUserCredentials();
        }
        return INSTANCE;
    }

    public void setTotpSecret(String totpSecret) {
        this.totpSecret = totpSecret;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public void setEncPrivRsa(String encPrivRsa) {
        this.encPrivRsa = "{" + base64UrlDecode(encPrivRsa) + "}";
    }

    public void setPubRsa(String pubRsa) {
        this.pubRsa = base64UrlDecode(pubRsa);
    }
        
    public void setEncAesKey(String encAesKey) {
        this.encAesKey = base64UrlDecode(encAesKey);
    }

    public String getTotpSecret() {
        return totpSecret;
    }

    public String getUsername() {
        return username;
    }

    public String getEncPrivRsa() {
        return encPrivRsa;
    }

    public String getPubRsa() {
        return pubRsa;
    }

    public String getEncAesKey() {
        return encAesKey;
    }

    private String base64UrlDecode(String encoded) {
        byte[] decodedBytes = Base64.getUrlDecoder().decode(encoded);
        return new String(decodedBytes, StandardCharsets.UTF_8);
    }
}
