package se.miun.e2gitserver.commands.database;

import se.miun.e2gitserver.commands.Command;
import se.miun.e2gitserver.user.UserCredentials;
import se.miun.e2gitserver.logger.E2GitLogger;
import se.miun.e2gitserver.support.AppConfig;

import org.bson.Document;

import java.io.IOException;
import java.io.File;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.Files;
import java.util.Map;
import java.util.logging.Logger;

/**
 * Sets or updates the repository data in the database.
 * Implements the Command interface to perform the data setting operation.
 * @author Leif Rogell
 */
public final class SetRepoData extends BaseCommandDatabase implements Command {

    private final Logger LOGGER = E2GitLogger.getLogger(this.getClass());
    private final String ERROR_MESSAGE = "Could not set repo data";

    /**
     * Executes the command to set or update repository data in the database.
     * The method queries the database to find a repository by the user's account number and the repository's hash,
     * and updates the repository's hash in the database.
     * @param credentials The user's credentials, including account number and the repository data.
     * @return A map containing the result of the update operation or an error message if it fails.
     */
    @Override
    public Map<String, String> execute(final UserCredentials credentials) {

        LOGGER.info("Setting repo data");

        long fileSize = 0;
        try {
            Path uploadedFile = Paths.get(AppConfig.E2GIT_REPO_DIR
                                          + File.separator
                                          + credentials.getAccountNumber()
                                          + File.separator
                                          + currentRepo.getRepoNameHash());
            fileSize = Files.size(uploadedFile);
        } catch (IOException e) {
            LOGGER.warning("Could not retrieve file size: " + e.getMessage());
        }

        Document filter = new Document(AppConfig.CREDENTIAL_ACCOUNT_NR,
                                       credentials.getAccountNumber())
            .append(AppConfig.DB_REPO_NAME_HASH, currentRepo.getRepoNameHash());
        LOGGER.fine(filter.toJson());

        Document updateSize = new Document("$set", new Document(AppConfig.DB_REPO_SIZE,
                                                                (int) fileSize));
        LOGGER.finest(updateSize.toJson());

        Document updateSignature = new Document("$set", new Document(AppConfig.DB_REPO_HASH,
                                                            currentRepo.getRepoSignature()));
        LOGGER.finest(updateSignature.toJson());

        Document updateIv = new Document("$set", new Document(AppConfig.DB_IV,
                                                              currentRepo.getIv()));
        LOGGER.finest(updateIv.toJson());

        Document updateName = new Document("$set", new Document(AppConfig.DB_REPO_NAME,
                                                                currentRepo.getEncFileName()));
        LOGGER.finest(updateName.toJson());

        updateDocument(AppConfig.DB_COLLECTION_REPOS,
                       filter, updateIv, ERROR_MESSAGE);

        updateDocument(AppConfig.DB_COLLECTION_REPOS,
                       filter, updateName, ERROR_MESSAGE);

        updateDocument(AppConfig.DB_COLLECTION_REPOS,
                       filter, updateSize, ERROR_MESSAGE);

        return updateDocument(AppConfig.DB_COLLECTION_REPOS,
                              filter, updateSignature, ERROR_MESSAGE);
    }
}
