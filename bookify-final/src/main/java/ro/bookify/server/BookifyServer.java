package ro.bookify.server;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonSerializer;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonPrimitive;
import com.google.gson.JsonObject;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import ro.bookify.database.*;
import ro.bookify.model.*;

import java.io.*;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Bookify Server - Integrated HTTP + Socket Server
 *
 * Features:
 * - HTTP API for web frontend
 * - Socket protocol for requirement 4
 * - Multi-threaded client handling for requirement 3
 * - Database integration for requirements 5-8
 */
public class BookifyServer {
    private static final int HTTP_PORT = 8080;
    private static final int SOCKET_PORT = 8081;

    // Gson with LocalDateTime adapter
    private static final Gson gson = new GsonBuilder()
            .registerTypeAdapter(LocalDateTime.class, (JsonSerializer<LocalDateTime>) (src, typeOfSrc, context) ->
                    new JsonPrimitive(src.toString()))
            .registerTypeAdapter(LocalDateTime.class, (JsonDeserializer<LocalDateTime>) (json, typeOfT, context) ->
                    LocalDateTime.parse(json.getAsString()))
            .create();

    private static final UserDAO userDAO = new UserDAO();
    private static final ServiceDAO serviceDAO = new ServiceDAO();
    private static final AppointmentDAO appointmentDAO = new AppointmentDAO();

    public static void main(String[] args) {
        try {
            // Initialize database
            DatabaseManager.initializeDatabase();
            System.out.println("✓ Database initialized");

            // Start Socket Server in separate thread (Requirement 3 & 4)
            Thread socketThread = new Thread(() -> startSocketServer());
            socketThread.setDaemon(true);
            socketThread.start();
            System.out.println("✓ Socket server started on port " + SOCKET_PORT);

            // Start HTTP Server for web frontend
            startHttpServer();
            System.out.println("✓ HTTP server started on port " + HTTP_PORT);

            System.out.println("\n🚀 Bookify Server is running!");
            System.out.println("📱 Web: http://localhost:" + HTTP_PORT);
            System.out.println("🔌 Socket: localhost:" + SOCKET_PORT);

        } catch (Exception e) {
            System.err.println("Server error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Socket Server - Requirement 4: Socket Communication
     * Requirement 3: Multi-threading - Each client in separate thread
     */
    private static void startSocketServer() {
        try (ServerSocket serverSocket = new ServerSocket(SOCKET_PORT)) {
            while (true) {
                Socket clientSocket = serverSocket.accept();
                // Requirement 3: Create new thread for each client
                Thread clientThread = new Thread(new SocketClientHandler(clientSocket));
                clientThread.start();
            }
        } catch (IOException e) {
            System.err.println("Socket server error: " + e.getMessage());
        }
    }

    /**
     * HTTP Server - For web frontend
     */
    private static void startHttpServer() throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(HTTP_PORT), 0);

        // API Endpoints
        server.createContext("/api/login", BookifyServer::handleLogin);
        server.createContext("/api/register", BookifyServer::handleRegister);
        server.createContext("/api/services", BookifyServer::handleServices);
        server.createContext("/api/appointments", BookifyServer::handleAppointments);
        server.createContext("/api/users", BookifyServer::handleUsers);

        // Static file serving for web frontend
        server.createContext("/", BookifyServer::handleStaticFiles);

        server.setExecutor(null); // Creates a default executor
        server.start();
    }

    // ========== HTTP HANDLERS FOR WEB FRONTEND ==========

    private static void handleLogin(HttpExchange exchange) throws IOException {
        // Handle CORS preflight
        if ("OPTIONS".equals(exchange.getRequestMethod())) {
            handleOptions(exchange);
            return;
        }

        if (!"POST".equals(exchange.getRequestMethod())) {
            sendResponse(exchange, 405, "{\"error\":\"Method not allowed\"}");
            return;
        }

        String body = new String(exchange.getRequestBody().readAllBytes());
        JsonObject json = gson.fromJson(body, JsonObject.class);

        String email = json.get("email").getAsString();
        String password = json.get("password").getAsString();

        try {
            var userOpt = userDAO.findByEmail(email);
            if (userOpt.isPresent() && userOpt.get().checkPassword(password)) {
                User user = userOpt.get();
                JsonObject response = new JsonObject();
                response.addProperty("success", true);
                response.addProperty("userId", user.getId());
                response.addProperty("name", user.getName());
                response.addProperty("role", user.getRole().name());
                sendResponse(exchange, 200, gson.toJson(response));
            } else {
                sendResponse(exchange, 401, "{\"success\":false,\"message\":\"Invalid credentials\"}");
            }
        } catch (SQLException e) {
            sendResponse(exchange, 500, "{\"error\":\"Database error\"}");
        }
    }

    private static void handleRegister(HttpExchange exchange) throws IOException {
        // Handle CORS preflight
        if ("OPTIONS".equals(exchange.getRequestMethod())) {
            handleOptions(exchange);
            return;
        }

        if (!"POST".equals(exchange.getRequestMethod())) {
            sendResponse(exchange, 405, "{\"error\":\"Method not allowed\"}");
            return;
        }

        String body = new String(exchange.getRequestBody().readAllBytes());
        JsonObject json = gson.fromJson(body, JsonObject.class);

        try {
            String name = json.get("name").getAsString();
            String email = json.get("email").getAsString();
            String password = json.get("password").getAsString();

            // Check if email exists
            if (userDAO.findByEmail(email).isPresent()) {
                sendResponse(exchange, 400, "{\"success\":false,\"message\":\"Email already exists\"}");
                return;
            }

            // Requirement 9: Input validation happens in User constructor
            User newUser = new User(0, name, email, password, Role.CLIENT);
            long userId = userDAO.insert(newUser);

            JsonObject response = new JsonObject();
            response.addProperty("success", true);
            response.addProperty("userId", userId);
            sendResponse(exchange, 200, gson.toJson(response));

        } catch (IllegalArgumentException e) {
            sendResponse(exchange, 400, "{\"success\":false,\"message\":\"" + e.getMessage() + "\"}");
        } catch (SQLException e) {
            sendResponse(exchange, 500, "{\"error\":\"Database error\"}");
        }
    }

    private static void handleServices(HttpExchange exchange) throws IOException {
        // Handle CORS preflight
        if ("OPTIONS".equals(exchange.getRequestMethod())) {
            handleOptions(exchange);
            return;
        }

        if ("GET".equals(exchange.getRequestMethod())) {
            try {
                List<Service> services = serviceDAO.findAll();
                String json = gson.toJson(services);
                sendResponse(exchange, 200, json);
            } catch (SQLException e) {
                sendResponse(exchange, 500, "{\"error\":\"Database error\"}");
            }
        } else if ("POST".equals(exchange.getRequestMethod())) {
            // Create service (admin only)
            String body = new String(exchange.getRequestBody().readAllBytes());
            JsonObject json = gson.fromJson(body, JsonObject.class);

            try {
                String name = json.get("name").getAsString();
                int duration = json.get("duration").getAsInt();
                double price = json.get("price").getAsDouble();

                Service service = new Service(0, name, duration, price);
                long id = serviceDAO.insert(service);

                JsonObject response = new JsonObject();
                response.addProperty("success", true);
                response.addProperty("serviceId", id);
                sendResponse(exchange, 200, gson.toJson(response));
            } catch (Exception e) {
                sendResponse(exchange, 400, "{\"error\":\"" + e.getMessage() + "\"}");
            }
        }
    }

    private static void handleAppointments(HttpExchange exchange) throws IOException {
        // Handle CORS preflight
        if ("OPTIONS".equals(exchange.getRequestMethod())) {
            handleOptions(exchange);
            return;
        }

        String path = exchange.getRequestURI().getPath();
        String query = exchange.getRequestURI().getQuery();

        if ("GET".equals(exchange.getRequestMethod())) {
            try {
                List<Appointment> appointments;
                if (query != null && query.startsWith("userId=")) {
                    long userId = Long.parseLong(query.split("=")[1]);
                    appointments = appointmentDAO.findByUserId(userId);
                } else {
                    appointments = appointmentDAO.findAll();
                }

                String json = gson.toJson(appointments);
                sendResponse(exchange, 200, json);
            } catch (SQLException e) {
                e.printStackTrace();
                sendResponse(exchange, 500, "{\"error\":\"Database error\"}");
            } catch (Exception e) {
                e.printStackTrace();
                sendResponse(exchange, 500, "{\"error\":\"Server error\"}");
            }
        } else if ("POST".equals(exchange.getRequestMethod())) {
            String body = new String(exchange.getRequestBody().readAllBytes());
            JsonObject json = gson.fromJson(body, JsonObject.class);

            try {
                long userId = json.get("userId").getAsLong();
                long serviceId = json.get("serviceId").getAsLong();
                String dateTimeStr = json.get("dateTime").getAsString();
                LocalDateTime dateTime = LocalDateTime.parse(dateTimeStr);

                if (appointmentDAO.hasOverlappingAppointment(userId, dateTime)) {
                    sendResponse(exchange, 400, "{\"success\":false,\"message\":\"Overlapping appointment\"}");
                    return;
                }

                Appointment appointment = new Appointment(0, userId, serviceId, dateTime, "CREATED");
                long id = appointmentDAO.insert(appointment);

                JsonObject response = new JsonObject();
                response.addProperty("success", true);
                response.addProperty("appointmentId", id);
                sendResponse(exchange, 200, gson.toJson(response));
            } catch (Exception e) {
                sendResponse(exchange, 400, "{\"error\":\"" + e.getMessage() + "\"}");
            }
        } else if ("PUT".equals(exchange.getRequestMethod())) {
            // Update appointment status
            String body = new String(exchange.getRequestBody().readAllBytes());
            JsonObject json = gson.fromJson(body, JsonObject.class);

            try {
                long id = json.get("id").getAsLong();
                String status = json.get("status").getAsString();

                var aptOpt = appointmentDAO.findById(id);
                if (aptOpt.isPresent()) {
                    Appointment apt = aptOpt.get();
                    apt.setStatus(status);
                    appointmentDAO.update(apt);
                    sendResponse(exchange, 200, "{\"success\":true}");
                } else {
                    sendResponse(exchange, 404, "{\"error\":\"Appointment not found\"}");
                }
            } catch (Exception e) {
                sendResponse(exchange, 400, "{\"error\":\"" + e.getMessage() + "\"}");
            }
        }
    }

    private static void handleUsers(HttpExchange exchange) throws IOException {
        // Handle CORS preflight
        if ("OPTIONS".equals(exchange.getRequestMethod())) {
            handleOptions(exchange);
            return;
        }

        if ("GET".equals(exchange.getRequestMethod())) {
            try {
                List<User> users = userDAO.findAll();
                String json = gson.toJson(users);
                sendResponse(exchange, 200, json);
            } catch (SQLException e) {
                sendResponse(exchange, 500, "{\"error\":\"Database error\"}");
            }
        }
    }

    private static void handleStaticFiles(HttpExchange exchange) throws IOException {
        // Handle CORS preflight
        if ("OPTIONS".equals(exchange.getRequestMethod())) {
            handleOptions(exchange);
            return;
        }

        String path = exchange.getRequestURI().getPath();
        if (path.equals("/")) path = "/index.html";

        File file = new File("web" + path);
        if (file.exists() && !file.isDirectory()) {
            String contentType = getContentType(path);
            exchange.getResponseHeaders().add("Content-Type", contentType);
            exchange.getResponseHeaders().add("Access-Control-Allow-Origin", "*");
            byte[] content = java.nio.file.Files.readAllBytes(file.toPath());
            exchange.sendResponseHeaders(200, content.length);
            exchange.getResponseBody().write(content);
        } else {
            sendResponse(exchange, 404, "Not Found");
        }
        exchange.close();
    }

    private static String getContentType(String path) {
        if (path.endsWith(".html")) return "text/html";
        if (path.endsWith(".css")) return "text/css";
        if (path.endsWith(".js")) return "application/javascript";
        if (path.endsWith(".json")) return "application/json";
        return "text/plain";
    }

    private static void sendResponse(HttpExchange exchange, int status, String response) throws IOException {
        exchange.getResponseHeaders().add("Content-Type", "application/json");
        exchange.getResponseHeaders().add("Access-Control-Allow-Origin", "*");
        exchange.getResponseHeaders().add("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS");
        exchange.getResponseHeaders().add("Access-Control-Allow-Headers", "Content-Type, Authorization");

        byte[] bytes = response.getBytes(StandardCharsets.UTF_8);
        exchange.sendResponseHeaders(status, bytes.length);
        exchange.getResponseBody().write(bytes);
        exchange.close();
    }

    private static void handleOptions(HttpExchange exchange) throws IOException {
        exchange.getResponseHeaders().add("Access-Control-Allow-Origin", "*");
        exchange.getResponseHeaders().add("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS");
        exchange.getResponseHeaders().add("Access-Control-Allow-Headers", "Content-Type, Authorization");
        exchange.sendResponseHeaders(204, -1); // No content
        exchange.close();
    }

    // ========== SOCKET CLIENT HANDLER (Requirements 3 & 4) ==========

    /**
     * Handles socket protocol communication
     * Requirement 3: Each client in separate thread
     * Requirement 4: Socket-based communication
     */
    static class SocketClientHandler implements Runnable {
        private final Socket socket;
        private BufferedReader in;
        private PrintWriter out;

        public SocketClientHandler(Socket socket) {
            this.socket = socket;
        }

        @Override
        public void run() {
            try {
                in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                out = new PrintWriter(socket.getOutputStream(), true);

                String command;
                while ((command = in.readLine()) != null) {
                    String[] parts = command.split("\\|");
                    String action = parts[0];

                    try {
                        switch (action) {
                            case "LOGIN" -> handleSocketLogin(parts);
                            case "REGISTER" -> handleSocketRegister(parts);
                            case "LIST_SERVICES" -> handleSocketListServices();
                            case "CREATE_APPOINTMENT" -> handleSocketCreateAppointment(parts);
                            case "LIST_APPOINTMENTS" -> handleSocketListAppointments(parts);
                            case "UPDATE_STATUS" -> handleSocketUpdateStatus(parts);
                            case "EXIT" -> { return; }
                            default -> out.println("ERROR|Unknown command");
                        }
                    } catch (Exception e) {
                        out.println("ERROR|" + e.getMessage());
                    }
                }
            } catch (IOException e) {
                System.err.println("Socket client error: " + e.getMessage());
            } finally {
                try { socket.close(); } catch (IOException e) { }
            }
        }

        private void handleSocketLogin(String[] parts) throws SQLException {
            if (parts.length < 3) {
                out.println("ERROR|Invalid format");
                return;
            }

            String email = parts[1];
            String password = parts[2];

            var userOpt = userDAO.findByEmail(email);
            if (userOpt.isPresent() && userOpt.get().checkPassword(password)) {
                User user = userOpt.get();
                out.println("SUCCESS|" + user.getId() + "|" + user.getName() + "|" + user.getRole());
            } else {
                out.println("ERROR|Invalid credentials");
            }
        }

        private void handleSocketRegister(String[] parts) throws SQLException {
            if (parts.length < 4) {
                out.println("ERROR|Invalid format");
                return;
            }

            try {
                User user = new User(0, parts[1], parts[2], parts[3], Role.CLIENT);
                long id = userDAO.insert(user);
                out.println("SUCCESS|" + id);
            } catch (IllegalArgumentException e) {
                out.println("ERROR|" + e.getMessage());
            }
        }

        private void handleSocketListServices() throws SQLException {
            List<Service> services = serviceDAO.findAll();
            out.println("SUCCESS|" + services.size());
            for (Service s : services) {
                out.println(s.getId() + "|" + s.getName() + "|" + s.getDurationMinutes() + "|" + s.getPrice());
            }
        }

        private void handleSocketCreateAppointment(String[] parts) throws SQLException {
            if (parts.length < 4) {
                out.println("ERROR|Invalid format");
                return;
            }

            try {
                long userId = Long.parseLong(parts[1]);
                long serviceId = Long.parseLong(parts[2]);
                LocalDateTime dateTime = LocalDateTime.parse(parts[3]);

                if (appointmentDAO.hasOverlappingAppointment(userId, dateTime)) {
                    out.println("ERROR|Overlapping appointment");
                    return;
                }

                Appointment apt = new Appointment(0, userId, serviceId, dateTime, "CREATED");
                long id = appointmentDAO.insert(apt);
                out.println("SUCCESS|" + id);
            } catch (Exception e) {
                out.println("ERROR|" + e.getMessage());
            }
        }

        private void handleSocketListAppointments(String[] parts) throws SQLException {
            long userId = Long.parseLong(parts[1]);
            List<Appointment> appointments = appointmentDAO.findByUserId(userId);
            out.println("SUCCESS|" + appointments.size());
            for (Appointment a : appointments) {
                out.println(a.getId() + "|" + a.getServiceId() + "|" + a.getDateTime() + "|" + a.getStatus());
            }
        }

        private void handleSocketUpdateStatus(String[] parts) throws SQLException {
            long id = Long.parseLong(parts[1]);
            String status = parts[2];

            var aptOpt = appointmentDAO.findById(id);
            if (aptOpt.isPresent()) {
                Appointment apt = aptOpt.get();
                apt.setStatus(status);
                appointmentDAO.update(apt);
                out.println("SUCCESS");
            } else {
                out.println("ERROR|Not found");
            }
        }
    }
}