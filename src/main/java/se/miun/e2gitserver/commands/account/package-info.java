/**
 * Provides commands related to user account management within the E2Git system.
 * This package includes various command classes that interact with the user database to
 * manage user accounts, including creating new users and checking user limits.
 *
 * <p>Classes in this package handle actions such as requesting new user creation,
 * checking admin authorization, and verifying user limits (e.g., total number of users
 * and maximum allowed users).</p>
 *
 * <p>Key classes in this package include:</p>
 * <ul>
 *     <li><strong>RequestNewUser</strong>: Handles the creation of new users after
 * verifying admin authorization and checking user limits.</li>
 *     <li><strong>SetNewUser</strong>: Performs the actual user creation in the database.</li>
 *     <li><strong>GetMaxNumUsers</strong>: Retrieves the maximum number of users allowed in the system.</li>
 *     <li><strong>GetTotalNumUsers</strong>: Retrieves the current total number of users in the system.</li>
 * </ul>
 */
package se.miun.e2gitserver.commands.account;
