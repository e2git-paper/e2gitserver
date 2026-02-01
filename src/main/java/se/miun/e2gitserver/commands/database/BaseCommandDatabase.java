package se.miun.e2gitserver.commands.database;

import se.miun.e2gitserver.commands.BaseCommand;
import se.miun.e2gitserver.connection.MongoDatabaseConnection;
import se.miun.e2gitserver.logger.E2GitLogger;
import se.miun.e2gitserver.support.AppConfig;

import com.mongodb.MongoWriteException;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoCursor;
import com.mongodb.client.AggregateIterable;
import com.mongodb.client.FindIterable;
import com.mongodb.client.model.UpdateOptions;
import com.mongodb.client.model.Projections;
import com.mongodb.client.model.Aggregates;
import com.mongodb.client.model.Accumulators;
import com.mongodb.client.result.UpdateResult;
import com.mongodb.client.result.DeleteResult;
import org.bson.Document;
import org.bson.conversions.Bson;

import java.util.Map;
import java.util.List;
import java.util.HashMap;
import java.util.Arrays;
import java.util.logging.Logger;

/**
 * A base class providing common database operations for handling MongoDB documents and SQL queries.
 * It includes methods for updating, saving, deleting, and querying documents in MongoDB collections.
 * @author Leif Rogell
 */
public abstract class BaseCommandDatabase extends BaseCommand {

    protected MongoDatabase mongodb = MongoDatabaseConnection.getInstance().getDatabase();
    private final Logger LOGGER = E2GitLogger.getLogger(this.getClass());

    /**
     * Updates a document in the specified MongoDB collection based on the filter and document provided.
     * @param collectionName The collection to update.
     * @param filter The filter to find the document.
     * @param document The document to update.
     * @param errorMessage The error message to log if the update fails.
     * @return A map containing the result of the operation.
     */
    protected Map<String, String> updateDocument(final String collectionName,
                                                 final Document filter,
                                                 final Document document,
                                                 final String errorMessage) {
        Map<String, String> result = new HashMap<>();
        try {
            MongoCollection<Document> collection = mongodb.getCollection(collectionName);
            long count = mongodb.getCollection(collectionName).countDocuments(filter);
            Document existing = collection.find(filter).first();

            UpdateResult updateResult = collection.updateOne(filter, document, new UpdateOptions().upsert(true));
            result.put(AppConfig.COMMAND_SUCCESS, AppConfig.NONE);
        } catch (Exception e) {
            LOGGER.severe("Document NOT updated: " + e.getMessage());
            result.put(AppConfig.ERROR_KEY, errorMessage);
        }
        return result;
    }

    /**
     * Deletes a document from the specified MongoDB collection based on the provided filter.
     * @param collectionName The collection to delete from.
     * @param filter The filter to find the document.
     * @param errorMessage The error message to log if the deletion fails.
     * @return A map containing the result of the operation.
     */
    protected Map<String, String> deleteDocument(final String collectionName,
                                                 final Document filter,
                                                 final String errorMessage) {
        Map<String, String> result = new HashMap<>();
        try {
            MongoCollection<Document> collection = mongodb.getCollection(collectionName);
            long count = collection.countDocuments(filter);
            Document existing = collection.find(filter).first();

            if (existing != null) {
                DeleteResult deleteResult = collection.deleteOne(filter);

                if (deleteResult.getDeletedCount() > 0) {
                    result.put(AppConfig.COMMAND_SUCCESS, "");
                } else {
                    result.put(AppConfig.ERROR_KEY, "No document was deleted.");
                }
            } else {
                result.put(AppConfig.ERROR_KEY, "No matching document found to delete.");
            }
        } catch (Exception e) {
            LOGGER.severe("Document NOT deleted: " + e.getMessage());
            result.put(AppConfig.ERROR_KEY, errorMessage);
        }
        return result;
    }

    /**
     * Sums a field in documents matching the provided query in a MongoDB collection.
     * @param collectionName The collection to query.
     * @param query The query to match documents.
     * @param field The field to sum.
     * @param key The key for the result.
     * @param errorMessage The error message to log if the summing fails.
     * @return A map containing the sum or error message.
     */
    protected Map<String, String> sumByDocument(final String collectionName,
                                                final Document query,
                                                final String field,
                                                final String key,
                                                final String errorMessage) {
        Map<String, String> result = new HashMap<>();

        try {
            MongoCollection<Document> collection = mongodb.getCollection(collectionName);

            List<Bson> pipeline = Arrays.asList(Aggregates.match(query),
                                                Aggregates.group(null, Accumulators.sum(key, "$" + field)));

            AggregateIterable<Document> aggregateDoc = collection.aggregate(pipeline);
            Document doc = aggregateDoc.first();

            if (doc != null) {
                Object value = doc.get(key);
                if (value instanceof Number) {
                    result.put(AppConfig.COMMAND_SUCCESS, "");
                    result.put(key, String.valueOf(((Number) value).longValue()));
                } else {
                    LOGGER.warning("Unexpected type for key " + key + ": "
                                   + (value != null ? value.getClass() : "null"));
                    result.put(key, "0");
                }
            } else {
                LOGGER.warning("No matching documents found. Setting " + key + " to 0");
                result.put(key, "0");
            }
        } catch (Exception e) {
            LOGGER.severe("Error occurred while summing sizes: " + e);
            result.put(AppConfig.ERROR_KEY, errorMessage);
        }

        return result;
    }

    /**
     * Saves a new document to the specified MongoDB collection.
     * @param collectionName The collection to save to.
     * @param document The document to save.
     * @param errorMessage The error message to log if the save fails.
     * @return A map containing the result of the operation.
     */
    protected Map<String, String> saveDocument(final String collectionName,
                                               final Document document,
                                               final String errorMessage) {
        Map<String, String> result = new HashMap<>();
        try {
            MongoCollection<Document> collection = mongodb.getCollection(collectionName);
            collection.insertOne(document);
            LOGGER.info("Document inserted into " + collectionName);
            document.forEach((key, value) -> result.put(key, value != null ? value.toString() : "null"));
            result.put(AppConfig.COMMAND_SUCCESS, "true");
        } catch (MongoWriteException e) {
            LOGGER.severe("Document NOT inserted: " + e.getMessage());
            result.put(AppConfig.ERROR_KEY, errorMessage);
        }
        return result;
    }

    /**
     * Finds one document in the specified MongoDB collection that matches the query and projects specified fields.
     * @param collectionName The collection to search in.
     * @param query The query to find the document.
     * @param targetFields The fields to retrieve.
     * @param errorMessage The error message to log if the operation fails.
     * @return A map containing the found document or an error message.
     */
    protected Map<String, String> findOneDocument(final String collectionName,
                                                  final Document query,
                                                  final List<String> targetFields,
                                                  final String errorMessage) {
        Map<String, String> result = new HashMap<>();

        MongoCollection<Document> collection = mongodb.getCollection(collectionName);
        Document document = collection.find(query)
            .projection(Projections.fields(Projections.include(targetFields),
                                           Projections.excludeId()))
            .first();

        if (document != null) {
            for (String field : targetFields) {
                if (document.containsKey(field)) {
                    Object value = document.get(field);
                    result.put(field, value != null ? value.toString() : AppConfig.NULL_STRING);
                }
            }
            result.put(AppConfig.COMMAND_SUCCESS, AppConfig.NONE);
        } else {
            result.put(AppConfig.ERROR_KEY, errorMessage);
        }

        return result;
    }

    protected Map<String, String> findOneDocument(final String collectionName,
                                                  final Document query,
                                                  final String arrayField,
                                                  final Document elemMatchFilter,
                                                  final String errorMessage) {
        Map<String, String> result = new HashMap<>();

        try {
            MongoCollection<Document> collection = mongodb.getCollection(collectionName);

            Document projection = new Document(arrayField,
                                               new Document("$elemMatch", elemMatchFilter))
                .append(AppConfig.DB_ID, 0);

            Document document = collection.find(query)
                .projection(projection)
                .first();

            if (document != null && document.containsKey(arrayField)) {
                List<Document> array = (List<Document>) document.get(arrayField);
                if (!array.isEmpty()) {
                    Document match = array.get(0);
                    for (Map.Entry<String, Object> entry : match.entrySet()) {
                        result.put(entry.getKey(), entry.getValue() != null
                                   ? entry.getValue().toString()
                                   : AppConfig.NULL_STRING);
                    }
                    result.put(AppConfig.COMMAND_SUCCESS, AppConfig.NONE);
                } else {
                    result.put(AppConfig.ERROR_KEY, "No matching " + arrayField + " entry found.");
                }
            } else {
                result.put(AppConfig.ERROR_KEY, "No matching document found.");
            }

        } catch (Exception e) {
            LOGGER.severe("Error in findOneDocument with elemMatch: " + e.getMessage());
            result.put(AppConfig.ERROR_KEY, errorMessage);
        }

        return result;
    }


    /**
     * Finds a random document from the specified MongoDB collection.
     * @param collectionName The collection to search in.
     * @param fieldName The field to retrieve from the random document.
     * @param errorMessage The error message to log if the operation fails.
     * @return A map containing the found random document or an error message.
     */
    protected Map<String, String> findRandomDocument(final String collectionName,
                                                     final String fieldName,
                                                     final String errorMessage) {

        Map<String, String> result = new HashMap<>();

        try {
            MongoCollection<Document> collection = mongodb.getCollection(collectionName);
            MongoCursor<Document> cursor = collection.aggregate(Arrays.asList(Aggregates.sample(1)))
                .iterator();

            if (cursor.hasNext()) {
                Document randomDoc = cursor.next();
                String value = randomDoc.getString(fieldName);
                result.put(AppConfig.COMMAND_SUCCESS, "true");
                result.put(fieldName, value != null ? value : "null");
            } else {
                result.put(AppConfig.COMMAND_SUCCESS, "false");
                result.put(AppConfig.ERROR_KEY, "No matching document found.");
            }

        } catch (Exception e) {
            LOGGER.severe("Error occurred while fetching random document: " + e);
            result.put(AppConfig.ERROR_KEY, errorMessage);
        }

        return result;
    }

    /**
     * Counts the number of documents in the specified MongoDB collection that match the query.
     * @param collectionName The collection to query.
     * @param query The query to match documents.
     * @param key The key for the result.
     * @param errorMessage The error message to log if the counting fails.
     * @return A map containing the count or an error message.
     */
    protected Map<String, String> countMatchingDocuments(final String collectionName,
                                                         final Document query,
                                                         final String key,
                                                         final String errorMessage) {

        Map<String, String> result = new HashMap<>();

        try {
            MongoCollection<Document> collection = mongodb.getCollection(collectionName);
            long count = collection.countDocuments(query);

            result.put(AppConfig.COMMAND_SUCCESS, "true");
            result.put(key, String.valueOf(count));
        } catch (Exception e) {
            LOGGER.severe("Error occurred while counting documents: " + e);
            result.put(AppConfig.ERROR_KEY, errorMessage);
        }

        return result;
    }

    /**
     * Finds documents in the specified MongoDB collection that match the query and retrieves specified fields.
     * @param collectionName The collection to search in.
     * @param query The query to find the documents.
     * @param targetFields The fields to retrieve from the documents.
     * @param errorMessage The error message to log if the operation fails.
     * @return A map containing the found documents or an error message.
     */
    protected Map<String, String> findMatchingDocuments(final String collectionName,
                                                        final Document query,
                                                        final List<String> targetFields,
                                                        final String errorMessage) {
        Map<String, String> result = new HashMap<>();

        StringBuilder logString = new StringBuilder("Finding ");
        for (String targetField : targetFields) {
            logString.append(targetField).append(" ");
        }
        logString.append("in ").append(collectionName);

        try {
            MongoCollection<Document> collection = mongodb.getCollection(collectionName);
            FindIterable<Document> documents = collection.find(query)
                .projection(Projections.fields(Projections.include(targetFields), Projections.excludeId()));

            int docIndex = 0;
            for (Document document : documents) {
                if (document != null) {
                    String value = String.join(AppConfig.UNDERSCORE, targetFields.stream()
                                               .map(field -> String.valueOf(document.get(field)).replace(",", ";"))
                                               .toArray(String[]::new));
                    result.put(String.valueOf(docIndex), value);
                    docIndex++;
                }
            }

            if (docIndex > 0) {
                result.put(AppConfig.COMMAND_SUCCESS, "true");
            } else {
                result.put(AppConfig.ERROR_KEY, AppConfig.ERROR_INVALID_COMMAND);
                LOGGER.warning("No matching documents found.");
            }
        } catch (Exception e) {
            LOGGER.severe("Error while retrieving documents: " + e.getMessage());
            result.put(AppConfig.ERROR_KEY, errorMessage);
        }

        return result;
    }
}
