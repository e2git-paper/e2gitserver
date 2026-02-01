package se.miun.e2gitserver.connection;

import se.miun.e2gitserver.logger.E2GitLogger;
import se.miun.e2gitserver.support.AppConfig;

import org.bson.Document;
import com.mongodb.ConnectionString;
import com.mongodb.MongoClientSettings;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoDatabase;

import java.util.logging.Logger;

/**
 * Singleton class responsible for managing the MongoDB connection and database operations.
 * Provides methods to establish a connection, perform pre-flight checks, and access the database.
 * @author Leif Rogell
 */
public final class MongoDatabaseConnection {

    public static final MongoDatabaseConnection INSTANCE = new MongoDatabaseConnection();
    private final Logger LOGGER = E2GitLogger.getLogger(this.getClass());
    private MongoClient mongoClient;
    private MongoDatabase database;

    private final String CONNECTION_STRING =
        "mongodb://127.0.0.1:33061/?tls=true&tlsCAFile=ca.crt&tlsAllowInvalidCertificates=true";
    private final String DATABASE_NAME = "e2git";

    private String error;

    /**
     * Private constructor to initialize the MongoDB client and database.
     * Performs a pre-flight check to ensure the MongoDB connection is established properly.
     */
    private MongoDatabaseConnection() {
        try {
            this.mongoClient = createConnection();
            if (!preFlightChecks(mongoClient)) {
                LOGGER.severe(AppConfig.ERROR_MONGODB_PREFLIGHT);
                return;
            }
            this.database = mongoClient.getDatabase(DATABASE_NAME);
        } catch (Exception e) {
            this.error = e.getMessage();
            LOGGER.severe(this.error);
        }
    }

    /**
     * Performs a pre-flight check to ensure the MongoDB client is responding correctly.
     * @param mongoClient the MongoDB client to check
     * @return true if the MongoDB client responds with a successful ping
     */
    private boolean preFlightChecks(final MongoClient mongoClient) {
        Document pingCommand = new Document("ping", 1);
        Document response = mongoClient.getDatabase("admin").runCommand(pingCommand);
        return response.get("ok", Number.class).intValue() == 1;
    }

    /**
     * Creates and configures the MongoDB connection client.
     * @return a configured MongoClient instance
     */
    private MongoClient createConnection() {
        try {
            MongoClientSettings settings = MongoClientSettings.builder()
                .applyConnectionString(new ConnectionString(CONNECTION_STRING))
                .applyToSslSettings(builder -> builder.enabled(true)
                                    .invalidHostNameAllowed(true))
                .retryReads(false)
                .build();

            return MongoClients.create(settings);
        } catch (Exception e) {
            LOGGER.severe("Error creating MongoDB client: " + e.getMessage());
            throw new RuntimeException("Error creating MongoDB client", e);
        }
    }

    /**
     * Retrieves the error message if the connection to the MongoDB failed.
     * @return the error message, or null if no error occurred
     */
    public String getError() {
        return error;
    }

    /**
     * Retrieves the MongoDatabase instance for interacting with the MongoDB.
     * @return the MongoDatabase instance
     */
    public MongoDatabase getDatabase() {
        return database;
    }

    /**
     * Retrieves the singleton instance of MongoDatabaseConnection.
     * @return the MongoDatabaseConnection instance
     */
    public static MongoDatabaseConnection getInstance() {
        return INSTANCE;
    }

    /**
     * Closes the MongoDB connection.
     * @return true if the connection was closed successfully, false otherwise
     */
    public boolean closeMongoConnection() {
        try {
            if (mongoClient != null) {
                mongoClient.close();
            }
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}
