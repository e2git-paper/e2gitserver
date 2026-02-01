/**
 * This package `e2gitservercli.commands` is responsible for managing and executing various commands
 * related to user authentication, repository management, and account operations within the
 * e2GitServer CLI application.
 *
 * The package includes classes that handle specific tasks such as:
 *
 * - **Login and Authentication**: Handles Two-Factor Authentication (TOTP), AES key validation,
 *   and session management (e.g., `RequestTotp`, `ValidateTotpAndSendEncAccessToken`, `SendEncAesAndValidateNonceSignature`,
 *   and `PerformLogout`).
 *
 * - **Authorization**: Manages user authorization to ensure proper access controls
 *   (`CheckAuthorization`).
 *
 * - **File Management**: Manages encrypted repository files, including receiving, returning,
 *   and assembling repositories (e.g., `ReceiveEncRepo`, `ReturnEncRepo`, and `AssemblyEncRepo`).
 *
 * - **Account Management**: Provides operations related to user accounts, such as retrieving account
 *   data, managing users, and modifying user privileges (e.g., `GetAccountData`, `GetUserList`, `RequestNewUser`,
 *   `ChangeUserPriv`).
 *
 * The `CommandManager` class is the central command executor that maps commands to their respective
 * handlers and executes them based on input received from the application.
 *
 * This package interacts closely with other packages such as `e2gitservercli.user` for user credentials
 * and repository data, and `e2gitservercli.support` for application configuration and file utilities.
 */
package se.miun.e2gitserver.commands;
