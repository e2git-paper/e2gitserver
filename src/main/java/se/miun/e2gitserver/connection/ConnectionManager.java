package se.miun.e2gitserver.connection;

import se.miun.e2gitserver.user.CurrentUserRepo;
import se.miun.e2gitserver.commands.CommandManager;
import se.miun.e2gitserver.logger.E2GitLogger;
import se.miun.e2gitserver.support.AppConfig;
import se.miun.e2gitserver.support.FileUtils;

import org.apache.commons.fileupload2.jakarta.JakartaServletDiskFileUpload;
import org.apache.commons.fileupload2.core.DiskFileItemFactory;
import org.apache.commons.fileupload2.core.DiskFileItem;
import org.apache.commons.io.FileCleaningTracker;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.BufferedReader;
import java.io.OutputStream;
import java.io.InputStream;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.Files;
import java.util.Map;
import java.util.List;
import java.util.HashMap;
import java.util.logging.Logger;

/**
 * Manages HTTP requests, handles multipart/form-data and standard requests,
 * performs commands, and manages file uploads and downloads.
 * @author Leif Rogell
 */
public final class ConnectionManager {

    public static final ConnectionManager INSTANCE = new ConnectionManager();
    private final Logger LOGGER = E2GitLogger.getLogger(this.getClass());
    private CurrentUserRepo currentRepo = CurrentUserRepo.getInstance();
    private FileUtils fileUtils = FileUtils.getInstance();

    /**
     * Private constructor to initialize the ConnectionManager and the MongoDB connection.
     */
    private ConnectionManager() {
        MongoDatabaseConnection.getInstance();
    }

    /**
     * Handles incoming HTTP requests, processes them as multipart or standard requests,
     * and sends the appropriate response.
     * @param request the HTTP request to be handled
     * @param response the HTTP response to be sent
     */
    public void handleRequest(final HttpServletRequest request,
                              final HttpServletResponse response) {
        response.setContentType(AppConfig.CONTENT_TYPE_TEXT_HTML);
        try {
            Map<String, String> responseMap =
                JakartaServletDiskFileUpload.isMultipartContent(request)
                ? handleMultipartRequest(request)
                : handleStandardRequest(request);

            if (AppConfig.COMMAND_REQUEST_REPO_FILE.equals(responseMap.get(AppConfig.COMMAND_KEY))) {
                handleGetRequest(request, response, responseMap);
            } else {
                sendResponse(responseMap, response);
            }
        } catch (Exception e) {
            sendResponse(createErrorResponse(AppConfig.ERROR_CONNECTION),
                         response);
            LOGGER.warning(e.getMessage());
        }
    }

    /**
     * Handles multipart HTTP requests, extracts files, and processes commands.
     * @param request the HTTP request to be processed
     * @return a map containing the response data
     * @throws Exception if an error occurs during file extraction
     */
    private Map<String, String> handleMultipartRequest(final HttpServletRequest request)
        throws Exception {
        String originalPostData = extractFileFromRequest(request);
        LOGGER.info(originalPostData);
        Map<String, String> parameters = parsePostData(originalPostData);
        return performRequestCommand(parameters.get(AppConfig.COMMAND_KEY),
                                     originalPostData,
                                     parameters);
    }

    /**
     * Handles standard HTTP requests (non-multipart), processes commands.
     * @param request the HTTP request to be processed
     * @return a map containing the response data
     */
    private Map<String, String> handleStandardRequest(final HttpServletRequest request) {
        String originalPostData = getPostData(request);
        LOGGER.info(originalPostData);
        Map<String, String> parameters = parsePostData(originalPostData);
            return performRequestCommand(parameters.get(AppConfig.COMMAND_KEY),
                                         originalPostData,
                                         parameters);
    }

    /**
     * Executes the command from the request and returns the corresponding response map.
     * @param command the command to execute
     * @param originalPostData the original post data
     * @param parameters the parameters from the post data
     * @return a map containing the response data
     */
    private Map<String, String> performRequestCommand(final String command,
                                                      final String originalPostData,
                                                      final Map<String, String> parameters) {
        Map<String, String> responseMap = command != null
            ? new HashMap<>(CommandManager.INSTANCE.executeCommand(command,
                                                                   originalPostData,
                                                                   parameters))
            : new HashMap<>(Map.of(AppConfig.ERROR_KEY, AppConfig.ERROR_INVALID_COMMAND));

        if (AppConfig.COMMAND_REQUEST_REPO_FILE.equals(command)) {
            responseMap.put(AppConfig.COMMAND_KEY, command);
        }

        return responseMap;
    }

    /**
     * Parses the post data from a URL-encoded string into a map of parameters.
     * @param postData the URL-encoded post data
     * @return a map containing the parsed parameters
     */
    private Map<String, String> parsePostData(final String postData) {
        Map<String, String> postDataMap = new HashMap<>();

        String[] pairs = postData.split("&");

        for (String pair : pairs) {
            int idx = pair.indexOf('=');
            if (idx != -1) {
                String key = pair.substring(0, idx);
                String value = pair.substring(idx + 1);
                postDataMap.put(key, value);
            }
        }

        return postDataMap;
    }

    /**
     * Retrieves the post data from an HTTP request.
     * @param request the HTTP request containing the post data
     * @return a string containing the post data
     */
    private String getPostData(final HttpServletRequest request) {
        StringBuilder postData = new StringBuilder();
        try (BufferedReader reader = request.getReader()) {
            String line;
            while ((line = reader.readLine()) != null) {
                postData.append(line);
            }
        } catch (IOException e) {
            LOGGER.severe(e.getMessage());
            return e.getMessage();
        }

        return postData.toString();
    }

    /**
     * Converts a map of post data parameters into a map of parameter arrays.
     * @param postDataParams the map of post data parameters
     * @return a map where each value is an array of strings
     */
    private Map<String, String[]> toParameterMap(final Map<String, String> postDataParams) {
        Map<String, String[]> parameters = new HashMap<>();
        postDataParams.forEach((key, value)
                               -> parameters.put(key, new String[]{value}));
        return parameters;
    }

    /**
     * Sends the response map as a response to the client.
     * @param responseMap the map containing the response data
     * @param response the HTTP response to send
     */
    private void sendResponse(final Map<String, String> responseMap,
                              final HttpServletResponse response) {

        try (PrintWriter out = response.getWriter()) {
            LOGGER.info("RESPONSE MAP: " + responseMap.toString());
            out.write(responseMap.toString());

        } catch (IOException e) {

            responseMap.put(AppConfig.ERROR_KEY,
                            AppConfig.ERROR_CONNECTION);
            LOGGER.severe(e.getMessage());

            try (PrintWriter out = response.getWriter()) {
                out.write(responseMap.toString());
            } catch (IOException ex) {
                LOGGER.severe(e.getMessage());
            }
        }
    }

    /**
     * Extracts file data from a multipart HTTP request and returns the post data as a string.
     * @param request the HTTP request containing the file
     * @return the post data extracted from the request
     * @throws Exception if an error occurs during file extraction
     */
    private String extractFileFromRequest(final HttpServletRequest request) throws Exception {

        DiskFileItemFactory factory = DiskFileItemFactory.builder()
            .setPath(Paths.get(System.getProperty(AppConfig.JAVA_TMP)))
            .setBufferSize(AppConfig.EIGHT_KB)
            .setFileCleaningTracker(new FileCleaningTracker())
            .get();

        JakartaServletDiskFileUpload upload = new JakartaServletDiskFileUpload(factory);
        upload.setFileSizeMax(AppConfig.TWO_GB);

        List<DiskFileItem> items = upload.parseRequest(request);
        StringBuilder postDataStringBuilder = new StringBuilder();
        Map<String, String> postData = new HashMap<>();

        for (DiskFileItem item : items) {
            if (item.isFormField()) {
                if (postDataStringBuilder.length() > 0) {
                    postDataStringBuilder.append("&");
                }
                postDataStringBuilder.append(item.getFieldName())
                    .append("=")
                    .append(item.getString());
                postData = parsePostData(postDataStringBuilder.toString());
            } else {
                String fileName = item.getName();
                if (!fileName.isEmpty()) {
                    currentRepo.setEncFileName(fileName);
                    Path uploadedFile = Paths.get(AppConfig.E2GIT_REPO_DIR
                                                  + File.separator
                                                  + postData.get(AppConfig.CREDENTIAL_ACCOUNT_NR)
                                                  + File.separator + fileName);
                    try (InputStream fileContent = new BufferedInputStream(item.getInputStream(),
                                                                           AppConfig.FILE_TRANSFER_BUFFER);
                         OutputStream outputStream =
                         new BufferedOutputStream(Files.newOutputStream(uploadedFile),
                                                  AppConfig.FILE_TRANSFER_BUFFER)) {
                        byte[] buffer = new byte[AppConfig.EIGHT_KB];
                        int bytesRead;
                        while ((bytesRead = fileContent.read(buffer)) != -1) {
                            outputStream.write(buffer, 0, bytesRead);
                        }
                    } catch (IOException e) {
                        LOGGER.severe(e.getMessage());
                        throw new Exception("Error saving uploaded file", e);
                    }
                }
            }
        }

        return postDataStringBuilder.toString();
    }

    /**
     * Handles GET requests to retrieve files from the server.
     * @param request the HTTP request
     * @param response the HTTP response
     * @param responseMap the response data map
     */
    private void handleGetRequest(final HttpServletRequest request,
                                  final HttpServletResponse response,
                                  final Map<String, String> responseMap) {

        String fileName = null;
        if (responseMap.containsKey(AppConfig.COMMAND_SUCCESS)) {
            fileName = responseMap.get(AppConfig.COMMAND_SUCCESS);
        }

        if (fileName == null || fileName.isEmpty()) {
            sendError(response, HttpServletResponse.SC_BAD_REQUEST, "Invalid filename parameter");
            return;
        }

        File file = new File(fileName);
        if (!file.exists()) {
            sendError(response, HttpServletResponse.SC_NOT_FOUND, "File not found");
            return;
        }

        try {
            prepareFileResponse(response, file);
        } catch (IOException e) {
            LOGGER.severe(e.getMessage());
            sendError(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Error while processing file");
        }
    }

    /**
     * Prepares the file response for download by setting headers and writing file to output stream.
     * @param response the HTTP response
     * @param file the file to send to the client
     * @throws IOException if an error occurs while writing the file
     */
    private void prepareFileResponse(final HttpServletResponse response,
                                     final File file)
        throws IOException {
        response.setContentType("application/octet-stream");
        response.setHeader("Content-Disposition", "attachment; filename=\""
                           + file.getName()
                           + "\"");

        LOGGER.fine("Preparing to return file");

        try (FileInputStream fis = new FileInputStream(file);
             BufferedInputStream bis = new BufferedInputStream(fis);
             OutputStream os = response.getOutputStream()) {

            byte[] buffer = new byte[AppConfig.FOUR_KB];
            int bytesRead;
            while ((bytesRead = bis.read(buffer)) != -1) {
                os.write(buffer, 0, bytesRead);
            }
            LOGGER.fine("Completed file transfer");
        } catch (Exception e) {
            LOGGER.severe("File transfer error: " + e.getMessage());
        }
    }

    /**
     * Sends an error response with the specified status code and message.
     * @param response the HTTP response
     * @param statusCode the HTTP status code
     * @param message the error message
     */
    private void sendError(final HttpServletResponse response,
                           final int statusCode,
                           final String message) {
        try {
            response.sendError(statusCode, message);
        } catch (IOException e) {
            LOGGER.severe(e.getMessage());
        }
    }

    /**
     * Creates an error response map with the specified error message.
     * @param errorMessage the error message
     * @return a map containing the error message
     */
    private Map<String, String> createErrorResponse(final String errorMessage) {
        Map<String, String> response = new HashMap<>();
        response.put(AppConfig.ERROR_KEY, errorMessage);
        return response;
    }
}
