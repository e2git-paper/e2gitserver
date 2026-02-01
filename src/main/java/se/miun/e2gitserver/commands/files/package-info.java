/**
 * Provides commands related to file operations in the E2Git system.
 * This package includes command classes for managing file interactions within the repository,
 * such as receiving and handling encrypted files, and managing file locks.
 *
 * <p>Classes in this package handle actions such as receiving encrypted repository files,
 * verifying file integrity through hashes, setting and getting repository locks, and updating
 * repository data associated with files.</p>
 *
 * <p>Key classes in this package include:</p>
 * <ul>
 *     <li><strong>ReceiveEncRepo</strong>: Handles receiving encrypted repository files, verifying their integrity,
 *         and performing related file operations such as locking the repository during uploads.</li>
 *     <li><strong>ReturnEncRepo</strong>: Returns the encrypted repo file to the client.</li>
 * </ul>
 */
package se.miun.e2gitserver.commands.files;
