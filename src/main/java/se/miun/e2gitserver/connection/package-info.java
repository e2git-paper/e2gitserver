/**
 * Provides classes for managing MongoDB connections and handling HTTP requests in the context of a Git server.
 *
 * The {@link se.miun.e2gitserver.connection.MongoDatabaseConnection} class manages
 * the connection to a MongoDB database,
 * ensuring that the connection is established, pre-flight checks are performed,
 * and database operations can be conducted.
 * It follows the Singleton design pattern to ensure only one instance of the
 * MongoDB connection exists throughout the application.
 *
 * The {@link se.miun.e2gitserver.connection.ConnectionManager} class handles incoming HTTP requests,
 * managing both standard and multipart requests, interacting with the MongoDB,
 * and processing commands related to file uploads
 * or repository-related operations. It acts as the central point for request handling in the Git server.
 *
 * Classes in this package include:
 * <ul>
 *     <li>{@link se.miun.e2gitserver.connection.MongoDatabaseConnection} - Singleton class to manage
 * MongoDB connection</li>
 *     <li>{@link se.miun.e2gitserver.connection.ConnectionManager} - Manages HTTP requests and responses,
 * and file handling</li>
 * </ul>
 */
package se.miun.e2gitserver.connection;
