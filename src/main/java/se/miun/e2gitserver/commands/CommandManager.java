package se.miun.e2gitserver.commands;

import se.miun.e2gitserver.commands.login.RequestTotp;
import se.miun.e2gitserver.commands.login.ValidateTotpAndSendEncAccessToken;
import se.miun.e2gitserver.commands.login.SendEncAes;
import se.miun.e2gitserver.commands.login.PerformLogout;
import se.miun.e2gitserver.logger.E2GitLogger;
import se.miun.e2gitserver.commands.database.CheckAuthorization;
import se.miun.e2gitserver.commands.database.SetRepoLock;
import se.miun.e2gitserver.commands.database.GetRepoLock;
import se.miun.e2gitserver.commands.database.ReleaseRepoLock;
import se.miun.e2gitserver.commands.files.ReceiveEncRepo;
import se.miun.e2gitserver.commands.files.ReturnEncRepo;
import se.miun.e2gitserver.commands.files.GetRepoInfo;
import se.miun.e2gitserver.commands.account.GetAccountData;
import se.miun.e2gitserver.commands.account.GetUserList;
import se.miun.e2gitserver.commands.account.GetRepoList;
import se.miun.e2gitserver.commands.account.RequestNewUser;
import se.miun.e2gitserver.commands.account.CheckUserDeletion;
import se.miun.e2gitserver.commands.account.ChangeUserPriv;
import se.miun.e2gitserver.commands.account.CheckRepoDeletion;
import se.miun.e2gitserver.user.UserCredentials;
import se.miun.e2gitserver.user.NewUserCredentials;
import se.miun.e2gitserver.support.AppConfig;

import java.util.Map;
import java.util.HashMap;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;
import java.util.logging.Logger;

/**
 * Manages and executes various commands in the system.
 * This singleton class handles command execution, verifying signatures, timestamps,
 * and user credentials, routing the request to the appropriate command handler.
 * @author Leif Rogell
 */
public final class CommandManager extends BaseCommand {

    public static final CommandManager INSTANCE = new CommandManager();
    private final Logger LOGGER = E2GitLogger.getLogger(this.getClass());
    private VerifyRequests verifyRequests = VerifyRequests.getInstance();
    private Map<String, Command> commandMap = new ConcurrentHashMap<>();

    /**
     * Initializes the CommandManager with predefined commands.
     * Registers commands with their corresponding actions.
     */
    private CommandManager() {
        commandMap.put(AppConfig.COMMAND_REQUEST_LOGOUT,
                       new PerformLogout());
        commandMap.put(AppConfig.COMMAND_GET_TOTP,
                       new RequestTotp());
        commandMap.put(AppConfig.COMMAND_VALIDATE_TOTP,
                       new ValidateTotpAndSendEncAccessToken());
        commandMap.put(AppConfig.COMMAND_REQUEST_AES_KEY,
                       new SendEncAes());
        commandMap.put(AppConfig.COMMAND_VALIDATE_ACCESS_TOKEN,
                       new CheckAuthorization());
        commandMap.put(AppConfig.COMMAND_TRANSFER_REPO,
                       new ReceiveEncRepo());
        commandMap.put(AppConfig.COMMAND_REQUEST_REPO_FILE,
                       new ReturnEncRepo());
        commandMap.put(AppConfig.COMMAND_REQUEST_ACCOUNT_DATA,
                       new GetAccountData());
        commandMap.put(AppConfig.COMMAND_REQUEST_USER_LIST,
                       new GetUserList());
        commandMap.put(AppConfig.COMMAND_REQUEST_REPO_LIST,
                       new GetRepoList());
        commandMap.put(AppConfig.COMMAND_GENERATE_USER,
                       new RequestNewUser());
        commandMap.put(AppConfig.COMMAND_REQUEST_USER_DELETE,
                       new CheckUserDeletion());
        commandMap.put(AppConfig.COMMAND_REQUEST_USER_PRIV_CHANGE,
                       new ChangeUserPriv());
        commandMap.put(AppConfig.COMMAND_SET_REPO_LOCK,
                       new SetRepoLock());
        commandMap.put(AppConfig.COMMAND_GET_REPO_LOCK,
                       new GetRepoLock());
        commandMap.put(AppConfig.COMMAND_RELEASE_REPO_LOCK,
                       new ReleaseRepoLock());
        commandMap.put(AppConfig.COMMAND_REQUEST_REPO_DELETE,
                       new CheckRepoDeletion());
        commandMap.put(AppConfig.COMMAND_REQUEST_REPO_INFO,
                       new GetRepoInfo());
    }

    /**
     * Executes the command corresponding to the given command name.
     * Verifies the signature, timestamp, and credentials before executing the command.
     * @param commandName the name of the command to execute
     * @param postDataString the raw data to verify and execute
     * @param commandArguments the arguments associated with the command
     * @return a map containing the result of the command execution or an error message
     */
    public Map<String, String> executeCommand(final String commandName,
                                              final String postDataString,
                                              final Map<String, String> commandArguments) {
        UserCredentials credentials = new UserCredentials();
        LOGGER.info(commandName + ": " + postDataString);
        return Optional.ofNullable(commandMap.get(commandName))
            .filter(cmd -> setUserCredentials(commandArguments, credentials))
            .filter(cmd -> verifyRequests.verifyCommand(postDataString, credentials))
            .map(cmd -> cmd.execute(credentials))
            .orElseGet(() -> {
                    Map<String, String> errorResult = new HashMap<>();
                    errorResult.put(AppConfig.ERROR_KEY,
                                    String.format("%s %s",
                                                  this.getClass().getName(),
                                                  AppConfig.ERROR_INVALID_COMMAND));
                    return errorResult;
                });
    }

    /**
     * Sets user credentials from the provided command arguments.
     * Maps each argument to the corresponding field in the UserCredentials object.
     * @param commandArguments the command arguments containing user information
     * @param credentials the UserCredentials object to set the data on
     * @return true if the credentials are successfully set
     */
    private boolean setUserCredentials(final Map<String, String> commandArguments,
                                       final UserCredentials credentials) {
        Map<String, Consumer<String>> setters = Map.ofEntries(Map.entry(AppConfig.CREDENTIAL_ACCOUNT_NR,
                                                                        credentials::setAccountNumber),
                                                              Map.entry(AppConfig.CREDENTIAL_USERNAME,
                                                                        credentials::setUsername),
                                                              Map.entry(AppConfig.CREDENTIAL_TOTP_TOKEN,
                                                                        credentials::setTotpToken),
                                                              Map.entry(AppConfig.CREDENTIAL_ACCESS_TOKEN,
                                                                        credentials::setSubmittedAccessToken),
                                                              Map.entry(AppConfig.ENC_FILE_NAME,
                                                                        currentRepo::setEncFileName),
                                                              Map.entry(AppConfig.NUM_CHUNKS,
                                                                        currentRepo::setNumChunks),
                                                              Map.entry(AppConfig.CREDENTIAL_USER_MODIFY,
                                                                        credentials::setUserToModify),
                                                              Map.entry(AppConfig.CREDENTIAL_NEW_ENC_AES,
                                                                        NewUserCredentials.getInstance()::setEncAesKey),
                                                              Map.entry(AppConfig.CREDENTIAL_NEW_ENC_PRIV_RSA,
                                                                        NewUserCredentials.getInstance()::setEncPrivRsa),
                                                              Map.entry(AppConfig.CREDENTIAL_NEW_PUB_RSA,
                                                                        NewUserCredentials.getInstance()::setPubRsa),
                                                              Map.entry(AppConfig.CREDENTIAL_NEW_TOTP_SECRET,
                                                                        NewUserCredentials.getInstance()::setTotpSecret),
                                                              Map.entry(AppConfig.CREDENTIAL_SIGNED_NONCE,
                                                                        credentials::setSignedNonce),
                                                              Map.entry(AppConfig.REPO_SIGNATURE,
                                                                        currentRepo::setRepoSignature),
                                                              Map.entry(AppConfig.FILE_SHA256_HASH,
                                                                        currentRepo::setFileHash),
                                                              Map.entry(AppConfig.REPO_NAME_HASH,
                                                                        currentRepo::setRepoNameHash),
                                                              Map.entry(AppConfig.DB_IV,
                                                                        currentRepo::setIv));

        setters.forEach((key, setter) -> Optional.ofNullable(commandArguments.get(key))
                        .ifPresent(setter));

        return true;
    }
}
