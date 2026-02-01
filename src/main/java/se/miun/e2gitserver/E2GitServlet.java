package se.miun.e2gitserver;

import se.miun.e2gitserver.connection.ConnectionManager;
import se.miun.e2gitserver.connection.MongoDatabaseConnection;
import se.miun.e2gitserver.logger.E2GitLogger;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.logging.Logger;


/**
 * Servlet handling HTTP GET and POST requests for the E2Git server.
 * It initializes database connections on startup and closes them on shutdown.
 */
@WebServlet("/")
public class E2GitServlet extends HttpServlet {

    private final Logger LOGGER = E2GitLogger.getLogger(this.getClass());

    /**
     * Initializes the servlet, logging the server start and initializing database connections.
     * @throws ServletException if an error occurs during initialization
     */
    @Override
    public void init() throws ServletException {
        super.init();
        LOGGER.info("Server started...");
        MongoDatabaseConnection.getInstance();
    }

    /**
     * Handles HTTP POST requests, logging the request source and delegating processing to ConnectionManager.
     * @param request  the HttpServletRequest object containing the request details
     * @param response the HttpServletResponse object for sending the response
     * @throws ServletException if an error occurs during request handling
     * @throws IOException if an I/O error occurs
     */
    @Override protected void doPost(final HttpServletRequest request,
                                    final HttpServletResponse response)
        throws ServletException, IOException {
        LOGGER.info("Received POST Request from " + request.getHeader("X-Forwarded-For"));
        ConnectionManager.INSTANCE.handleRequest(request,
                                                 response);
    }

    /**
     * Handles HTTP GET requests, logging the request source and delegating processing to ConnectionManager.
     * @param request  the HttpServletRequest object containing the request details
     * @param response the HttpServletResponse object for sending the response
     * @throws ServletException if an error occurs during request handling
     * @throws IOException if an I/O error occurs
     */
    @Override protected void doGet(final HttpServletRequest request,
                                   final HttpServletResponse response)
        throws ServletException, IOException {
        LOGGER.info("Received GET Request from " + request.getHeader("X-Forwarded-For"));
        ConnectionManager.INSTANCE.handleRequest(request, response);
    }

    /**
     * Cleans up resources when the servlet is destroyed by closing database connections.
     */
    @Override public void destroy() {
        MongoDatabaseConnection.getInstance().closeMongoConnection();
        super.destroy();
    }
}
