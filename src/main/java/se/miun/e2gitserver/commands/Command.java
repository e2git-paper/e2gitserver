package se.miun.e2gitserver.commands;

import se.miun.e2gitserver.user.UserCredentials;

import java.util.Map;

/**
 * Interface representing a command to be executed.
 * Each command must implement the execute method to process the provided user credentials
 * and return the corresponding result as a map of key-value pairs.
 * @author Leif Rogell
 */
public interface Command {

    /**
     * Executes the command with the provided user credentials.
     * @param credentials the user credentials to be used during command execution
     * @return a map containing the result of the command execution
     */
    Map<String, String> execute(UserCredentials credentials);
}
