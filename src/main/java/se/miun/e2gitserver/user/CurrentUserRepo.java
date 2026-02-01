package se.miun.e2gitserver.user;

import se.miun.e2gitserver.logger.E2GitLogger;
import se.miun.e2gitserver.support.FileUtils;

import java.util.logging.Logger;

public class CurrentUserRepo {

    private static CurrentUserRepo INSTANCE;
    private final Logger LOGGER = E2GitLogger.getLogger(this.getClass());
        
    private String encFileName;
    private String numChunks;
    private String repoSignature;
    private String fileHash;
    private String repoNameHash;
    private String iv;

    private CurrentUserRepo() { }

    public static CurrentUserRepo getInstance() {
        if (INSTANCE == null) {
            INSTANCE = new CurrentUserRepo();
        }
        return INSTANCE;
    }

    public void setIv(final String iv) {
        this.iv = iv;
    }

    public void setRepoNameHash(final String repoNameHash) {
        this.repoNameHash = repoNameHash;
    }

    public void setEncFileName(final String encFileName) {
        this.encFileName = encFileName;
        LOGGER.finest(encFileName);
    }

    public void setRepoSignature(final String repoSignature) {
        this.repoSignature = repoSignature;
    }

    public void setFileHash(final String fileHash) {
        this.fileHash = fileHash;
    }

    public void setNumChunks(final String numChunks) {
        this.numChunks = numChunks;
    }

    public String getRepoNameHash() {
        return repoNameHash;
    }

    public String getEncFileName() {
        return encFileName;
    }

    public String getFileHash() {
        return fileHash;
    }

    public String getIv() {
        return iv;
    }

    public String getRepoSignature() {
        return repoSignature;
    }

    public String getNumChunks() {
        return numChunks;
    }
}
