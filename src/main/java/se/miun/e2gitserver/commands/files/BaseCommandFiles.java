package se.miun.e2gitserver.commands.files;

import se.miun.e2gitserver.commands.BaseCommand;
import se.miun.e2gitserver.commands.database.CheckAuthorization;
import se.miun.e2gitserver.support.FileUtils;

/**
 * Abstract base class for file-related commands in the E2Git system.
 * Provides common functionality for file operations, such as file utility methods
 * and authorization checks, to be used by subclasses for specific file-related commands.
 * @author Leif Rogell
 */
public abstract class BaseCommandFiles extends BaseCommand {

    protected FileUtils fileUtils = FileUtils.getInstance();
    protected CheckAuthorization checkAuthorization = new CheckAuthorization();

    /**
     * Extracts the base file name by removing the part file extension (e.g., ".part1").
     * @param fileName the full file name, including the part extension
     * @return the base file name without the part extension
     */
    protected String extractBaseFileName(final String fileName) {
        return fileName.replaceAll("\\.part\\d+$", "");
    }
}
