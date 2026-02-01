package se.miun.e2gitserver.support;

import java.util.logging.Level;

/**
 * Configuration class containing application-wide constants.
 * This class cannot be instantiated.
 * @author Leif Rogell
 */
public final class AppConfig {

    private AppConfig() {
        throw new IllegalStateException("Utility class");
    }

    // Logger configuration
    public static final Level LOG_LEVEL = Level.ALL;

    // Server configuration
    public static final String API_DOMAIN = "api.e2git.net"; // Replace with URL of E2Git Server

    public static final String API_PORT = "11443";

    public static final String URI_PATH = "/e2gitserver-1.0.0/e2git";

    public static final String CONTENT_TYPE_TEXT_HTML = "text/html";

    public static final String REQUEST_TYPE_POST = "POST";

    public static final String REQUEST_TYPE_GET = "GET";

    public static final String CATALINA_HOME = "catalina.base";

    public static final String LOG_DIR = "/opt/tomcat";

    public static final String LOG_FILENAME = "/logs/e2git.log";

    // Path configurations
    public static final String JAVA_TMP = "java.io.tmpdir";

    public static final String E2GIT_REPO_DIR = "/srv/e2git";

    // Crypto
    public static final String CRYPTO_RSA_SIGNATURE_ALGORITHM = "SHA512withRSA";

    // Commands
    public static final String COMMAND_KEY = "COMMAND";

    public static final String COMMAND_SUCCESS = "SUCCESS";

    public static final String COMMAND_EXIT = "EXIT";

    public static final String COMMAND_GET_TOTP = "GET_TOTP";

    public static final String COMMAND_REQUEST_LOGIN = "LOGIN";

    public static final String COMMAND_GENERATE_USER = "NEW_USER";

    public static final String COMMAND_REQUEST_LOGOUT = "LOGOUT";

    public static final String COMMAND_VALIDATE_TOTP = "VALIDATE_TOTP";

    public static final String COMMAND_VALIDATE_ACCESS_TOKEN = "VALIDATE_ACCESS_TOKEN";

    public static final String COMMAND_DECRYPT_ACCESS_TOKEN = "DECRYPT_ACCESS_TOKEN";

    public static final String COMMAND_REQUEST_AES_KEY = "GET_AES_KEY";

    public static final String COMMAND_DECRYPT_AES_KEY = "DECRYPT_AES_KEY";

    public static final String COMMAND_TRANSFER_REPO = "TRANSFER_REPO";

    public static final String COMMAND_REQUEST_REPO_FILE = "REQUEST";

    public static final String COMMAND_REQUEST_REPO_INFO = "REQUEST_INFO";

    public static final String COMMAND_REQUEST_ACCOUNT_DATA = "ACCOUNT_DATA";

    public static final String COMMAND_REQUEST_USER_LIST = "USER_LIST";

    public static final String COMMAND_REQUEST_REPO_LIST = "REPO_LIST";

    public static final String COMMAND_SET_REPO_LOCK = "SET_LOCK";

    public static final String COMMAND_GET_REPO_LOCK = "GET_LOCK";

    public static final String COMMAND_RELEASE_REPO_LOCK = "RELEASE_LOCK";

    public static final String COMMAND_RESEND_LAST_PACKAGE = "RESEND";

    public static final String COMMAND_REQUEST_USER_DELETE = "DELETE_USER";

    public static final String COMMAND_REQUEST_REPO_DELETE = "DELETE_REPO";

    public static final String COMMAND_REQUEST_USER_PRIV_CHANGE = "USER_PRIV_CHANGE";

    // Authorization & Expiration
    public static final String AUTHORIZATION_VALID = "VALID_TOKEN";

    public static final String AUTHORIZATION_EXPIRED = "EXPIRED_TOKEN";

    public static final String AUTHORIZATION_INVALID = "INVALID_TOKEN";

    public static final String AUTHORIZATION_NOT_ADMIN = "You do not have admin privileges";

    public static final String AUTHORIZATION_NOT_VALID = "No valid login could be found";

    public static final String AUTHORIZATION_MISSING = "TOKEN_NOT_FOUND";

    public static final String ACCOUNT_EXPIRED = "ACCOUNT_EXPIRED";

    public static final String ROLE_USER = "user";

    public static final String ROLE_ADMIN = "admin";

    public static final int AUTHORIZATION_EXPIRATION_MINUTES = 60;

    public static final int MINUTE_MILLI_MULTIPLIER = 60 * 1000;

    public static final int EXP_PERIOD = 1;

    // User Credentials Name
    public static final String CREDENTIAL_ACCOUNT_NR = "accountnr";

    public static final String CREDENTIAL_TOTP_TOKEN = "totpToken";

    public static final String CREDENTIAL_USERNAME = "username";

    public static final String CREDENTIAL_NEW_USERNAME = "newUsername";

    public static final String CREDENTIAL_ENC_ACCESS_TOKEN = "encAccessToken";

    public static final String CREDENTIAL_ACCESS_TOKEN = "accessToken";

    public static final String CREDENTIAL_ENC_PRIV_RSA_KEY = "encPrivRsaJson";

    public static final String CREDENTIAL_ENC_AES_KEY = "encAesKey";

    public static final String CREDENTIAL_ACCESS_CODE = "accessCode";

    public static final String CREDENTIAL_ENC_ACCESS_CODE = "encAccessCode";

    public static final String CREDENTIAL_USER_MODIFY = "userToModify";

    public static final String CREDENTIAL_NEW_ENC_PRIV_RSA = "newEncPrivRsaJson";

    public static final String CREDENTIAL_NEW_PUB_RSA = "newPubRsaJson";

    public static final String CREDENTIAL_CURRENT_TIMESTAMPT = "timestamp";

    public static final String CREDENTIAL_NEW_ENC_AES = "newEncAesKey";

    public static final String CREDENTIAL_NEW_TOTP_SECRET = "newTotpSecret";

    public static final String CREDENTIAL_SIGNED_NONCE = "signedNonce";

    // Database Fields
    public static final String DB_COLLECTION_USERS = "users";

    public static final String DB_COLLECTION_ACCESSTOKEN = "accesstokens";

    public static final String DB_COLLECTION_SERVERALLOCATION = "serverallocations";

    public static final String DB_COLLECTION_ACCOUNTS = "accounts";

    public static final String DB_COLLECTION_REPOS = "repos";

    public static final String DB_COLLECTION_USERNAMES = "usernames";

    public static final String DB_SALT = "salt";

    public static final String DB_IV = "iv";

    public static final String DB_ID = "_id";

    public static final String DB_ENC_PRIV_RSA_KEY = "ciphertext";

    public static final String DB_TOTP_SECRET = "totpsecret";

    public static final String DB_ENC_PRIV_RSA_JSON = "encprivrsa";

    public static final String DB_PUB_RSA = "pubrsa";

    public static final String DB_REPO_KEYS = "repokeys";

    public static final String DB_NONCE = "nonce";

    public static final String DB_ADMIN = "admin";

    public static final String DB_ENC_AES_JSON = "encaes";

    public static final String DB_ACCESS_TOKEN = "token";

    public static final String DB_TIMESTAMP = "timestamp";

    public static final String DB_IPV4 = "ipv4";

    public static final String DB_IPV6 = "ipv6";

    public static final String DB_USERNAME = "username";

    public static final String DB_REPO_SIZE = "size";

    public static final String DB_REPO_NAME = "reponame";

    public static final String DB_REPO_OWNER = "owner";

    public static final String DB_REPO_COMMITTER = "lastcommitter";

    public static final String DB_REPO_HASH = "commithash";

    public static final String DB_REPO_NAME_HASH = "reponamehash";

    public static final String DB_REPO_LOCK = "locked";

    public static final String DB_ACCOUNT_TOTAL_SIZE = "totalsize";

    public static final String DB_ACCOUNT_TOTAL_REPOS = "totalrepos";

    public static final String DB_ACCOUNT_TOTAL_USERS = "totalusers";

    public static final String DB_ACCOUNT_MAX_USERS = "maxusers";

    public static final String DB_ACCOUNT_MAX_STORAGE = "maxstorage";

    public static final String DB_ACCOUNT_EXP_DATE = "expdate";

    public static final String DB_PRIVILEGES = "admin";

    // Repo transfer
    public static final String ENC_FILE_NAME = "ENC_FILE_NAME";

    public static final String REPO_NAME_HASH = "REPO_NAME_HASH";

    public static final String NUM_CHUNKS = "NUM_CHUNKS";

    public static final long OVERWRITE_LIMIT = 52428800; // 50 MB = 50 * 1024 * 1024 B;

    public static final String REPO_SIGNATURE = "commithash";

    public static final String FILE_SHA256_HASH = "fileHash";

    public static final int FILE_TRANSFER_BUFFER = 65336;

    // Errors
    public static final String ERROR_DATABASE_CONNECTION = "No MySql Connection";

    public static final String ERROR_CREDENTIALS_MISSING = "No user credentials found - please log in again";

    public static final String ERROR_KEY = "ERROR";

    public static final String ERROR_INVALID_ACCOUNTNR_USERNAME = "Invalid Accountnr and/or Username";

    public static final String ERROR_INVALID_COMMAND = "Command not found";

    public static final String ERROR_TIMESTAMP_EXPIRED = "Timestamp has expired";

    public static final String ERROR_CONNECTION = "Connection failure";

    public static final String ERROR_INVALID_SIGNATURE = "Client signature could not be verified";

    public static final String ERROR_INVALID_TOTP_TOKEN = "Invalid 2FA token";

    public static final String ERROR_RSA_ENCRYPTION_FAILED = "RSA encryption failed";

    public static final String ERROR_NO_SERVER_ALLOCATION = "No server allocation found";

    public static final String ERROR_NO_FREE_USERS = "Maximum amount of users reached";

    public static final String ERROR_MONGODB_PREFLIGHT = "MongoDB PreFlightChecks failed";

    // Status
    public static final String STATUS_NEW_USER_CREATED = "New user successfully created";

    // Login & Verfify
    public static final int EXPIRATION_TIME = 120_000_000;

    public static final int SIGNATURE_OFFSET = 10;

    public static final int HASH_OFFSET = 6;

    // Encryption
    public static final int ACCESS_TOKEN_LENGTH = 64;

    public static final String ACCESS_TOKEN_CHARACTERS =
        "0123456789abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ";

    public static final String CRYPTO_SHA_256 = "SHA-256";

    public static final String CRYPTO_SHA_512 = "SHA-512";

    public static final String CRYPTO_MGF = "MGF1";

    public static final String CRYPTO_RSA = "RSA";

    public static final String CRYPTO_RSA_OAEP = "RSA/ECB/OAEPWithSHA-512AndMGF1Padding";

    // Other
    public static final String NONE = "";

    public static final String NULL_STRING = "null";

    public static final String DASH_SEPARATOR = "-";

    public static final String DOLLAR = "$";

    public static final String UNDERSCORE = "_";

    public static final String UNDERSCORE_SEPARATOR = "_";

    public static final String SEMICOLON_SEPARATOR = ";";

    public static final int MILLISECONDS_FACTOR = 1000;

    public static final long TWO_GB = 2000000000L;

    public static final int ONE_KB = 1024;

    public static final int FOUR_KB = 4096;

    public static final int EIGHT_KB = 8192;
}
