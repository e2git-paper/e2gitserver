package se.miun.e2gitserver.user;

import java.util.Arrays;

public class UserCredentials {

    private String accountNumber;
    private String totpSecret;
    private String totpToken;
    private String username;
    private String userToModify;
    private String encPrivRsaJson;
    private String encAesJson;
    private String encAccessToken;
    private String accessToken;
    private String signedNonce;
    private String nonce;
    private String submittedAccessToken;
    private boolean isAuthorized = false;

    public void setUserToModify(String userToModify) {
        this.userToModify = userToModify;
    }

    public void setAccountNumber(String accountNumber) {
        this.accountNumber = accountNumber;
    }

    public void setNonce(String nonce) {
        this.nonce = nonce;
    }

    public void setSignedNonce(String signedNonce) {
        this.signedNonce = signedNonce;
    }

    public void setSubmittedAccessToken(String submittedAccessToken) {
        this.submittedAccessToken = submittedAccessToken;
    }   

    public void setAuthorized(boolean isAuthorized) {
        this.isAuthorized = isAuthorized;
    }

    public void setEncAesJson(String encAesJson) {
        this.encAesJson = encAesJson;
    }

    public void setTotpSecret(String totpSecret) {
        this.totpSecret = totpSecret;
    }

    public void setEncPrivRsaJson(String encPrivRsaJson) {
        this.encPrivRsaJson = encPrivRsaJson;
    }

    public void setTotpToken(String totpToken) {
        this.totpToken = totpToken;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public void setEncAccessToken(String encAccessToken) {
        this.encAccessToken = encAccessToken;
    }

    public void setAccessToken(String accessToken) {
        this.accessToken = accessToken;
    }

    public String getSubmittedAccessToken() {
        return submittedAccessToken;
    }

    public String getNonce() {
        return nonce;
    }

    public String getSignedNonce() {
        return signedNonce;
    }

    public String getUserToModify() {
        return userToModify;
    }

    public boolean getAuthorized() {
        return isAuthorized;
    }

    public String getEncAesJson() {
        return encAesJson;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public String getTotpSecret() {
        return totpSecret;
    }

    public String getEncPrivRsaJson() {
        return encPrivRsaJson;
    }

    public String getTotpToken() {
        return totpToken;
    }

    public String getUsername() {
        return username;
    }

    public String getEncAccessToken() {
        return encAccessToken;
    }

    public String getAccessToken() {
        return accessToken;
    }
}
