package com.vt.iam.app;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class DemoIamServer {
    public static final String BASE_URL = "http://localhost:8087";
    private static final Map<String, String> USERS = Map.of(
            "employee1", "Employee123!",
            "admin1", "Admin123!"
    );
    private static final Map<String, String> ROLES = Map.of(
            "employee1", "EMPLOYEE",
            "admin1", "ADMIN"
    );
    private static final Map<String, String> SESSIONS = new ConcurrentHashMap<>();
    private static HttpServer server;

    private DemoIamServer() {}

    public static synchronized void start() {
        if (server != null) {
            return;
        }
        try {
            server = HttpServer.create(new InetSocketAddress("localhost", 8087), 0);
            server.createContext("/", DemoIamServer::handle);
            server.setExecutor(null);
            server.start();
            System.out.println("Demo IAM application started at " + BASE_URL);
        } catch (IOException e) {
            throw new IllegalStateException(
                    "Could not start demo IAM server on port 8087. Is the port already in use?", e);
        }
    }

    public static synchronized void stop() {
        if (server != null) {
            server.stop(0);
            server = null;
            SESSIONS.clear();
            System.out.println("Demo IAM application stopped.");
        }
    }

    private static void handle(HttpExchange exchange) throws IOException {
        String path = exchange.getRequestURI().getPath();
        String method = exchange.getRequestMethod();

        try {
            switch (path) {
                case "/", "/login" -> {
                    if ("POST".equalsIgnoreCase(method)) {
                        handleUiLogin(exchange);
                    } else {
                        sendHtml(exchange, 200, loginPage(""));
                    }
                }
                case "/dashboard" -> handleDashboard(exchange);
                case "/admin" -> handleAdminPage(exchange);
                case "/logout" -> {
                    String token = readCookie(exchange, "IAMSESSION");
                    if (token != null) SESSIONS.remove(token);
                    exchange.getResponseHeaders().add("Set-Cookie",
                            "IAMSESSION=; Path=/; Max-Age=0; HttpOnly; SameSite=Lax");
                    redirect(exchange, "/login");
                }
                case "/api/login" -> handleApiLogin(exchange);
                case "/api/me" -> handleApiMe(exchange);
                case "/api/admin" -> handleApiAdmin(exchange);
                default -> sendHtml(exchange, 404, page("Not Found", "<h1>Not Found</h1>"));
            }
        } catch (Exception e) {
            sendHtml(exchange, 500, page("Server Error", "<h1>Internal demo server error</h1>"));
        }
    }

    private static void handleUiLogin(HttpExchange exchange) throws IOException {
        Map<String, String> form = parseForm(new String(
                exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
        String username = form.getOrDefault("username", "");
        String password = form.getOrDefault("password", "");
        if (!isValid(username, password)) {
            sendHtml(exchange, 401, loginPage("Invalid username or password"));
            return;
        }
        String token = createSession(username);
        exchange.getResponseHeaders().add("Set-Cookie",
                "IAMSESSION=" + token + "; Path=/; HttpOnly; SameSite=Lax");
        redirect(exchange, "/dashboard");
    }

    private static void handleApiLogin(HttpExchange exchange) throws IOException {
        Map<String, String> form = parseForm(new String(
                exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
        String username = form.getOrDefault("username", "");
        String password = form.getOrDefault("password", "");
        if (!isValid(username, password)) {
            sendJson(exchange, 401, "{\"message\":\"Invalid credentials\"}");
            return;
        }
        String token = createSession(username);
        exchange.getResponseHeaders().add("Set-Cookie",
                "IAMSESSION=" + token + "; Path=/; HttpOnly; SameSite=Lax");
        sendJson(exchange, 200, "{\"message\":\"Authenticated\",\"role\":\""
                + ROLES.get(username) + "\"}");
    }

    private static void handleDashboard(HttpExchange exchange) throws IOException {
        String role = currentRole(exchange);
        if (role == null) {
            redirect(exchange, "/login");
            return;
        }
        String title = "ADMIN".equals(role) ? "Administrator Dashboard" : "Employee Dashboard";
        String body = "<h1 id='dashboard-title'>" + title + "</h1>"
                + "<p id='user-role'>Role: " + role + "</p>"
                + ("ADMIN".equals(role)
                ? "<a id='admin-link' href='/admin'>Administrator area</a>"
                : "<p id='employee-message'>You have employee access.</p>")
                + "<a href='/logout'>Sign out</a>";
        sendHtml(exchange, 200, page("Dashboard", body));
    }

    private static void handleAdminPage(HttpExchange exchange) throws IOException {
        String role = currentRole(exchange);
        if (role == null) {
            redirect(exchange, "/login");
        } else if (!"ADMIN".equals(role)) {
            sendHtml(exchange, 403, page("Access Denied",
                    "<h1 id='access-denied'>Access Denied</h1><p>You do not have permission to view this page.</p>"));
        } else {
            sendHtml(exchange, 200, page("Administrator",
                    "<h1 id='admin-title'>Administrator Area</h1><p>Admin-only controls</p>"));
        }
    }

    private static void handleApiMe(HttpExchange exchange) throws IOException {
        String role = currentRole(exchange);
        if (role == null) {
            sendJson(exchange, 401, "{\"message\":\"Unauthenticated\"}");
        } else {
            sendJson(exchange, 200, "{\"message\":\"Authenticated\",\"role\":\"" + role + "\"}");
        }
    }

    private static void handleApiAdmin(HttpExchange exchange) throws IOException {
        String role = currentRole(exchange);
        if (role == null) {
            sendJson(exchange, 401, "{\"message\":\"Unauthenticated\"}");
        } else if (!"ADMIN".equals(role)) {
            sendJson(exchange, 403, "{\"message\":\"Access denied\"}");
        } else {
            sendJson(exchange, 200, "{\"message\":\"Welcome, administrator\"}");
        }
    }

    private static boolean isValid(String username, String password) {
        return USERS.containsKey(username) && USERS.get(username).equals(password);
    }

    private static String createSession(String username) {
        String token = UUID.randomUUID().toString();
        SESSIONS.put(token, ROLES.get(username));
        return token;
    }

    private static String currentRole(HttpExchange exchange) {
        String token = readCookie(exchange, "IAMSESSION");
        return token == null ? null : SESSIONS.get(token);
    }

    private static String readCookie(HttpExchange exchange, String name) {
        String cookieHeader = exchange.getRequestHeaders().getFirst("Cookie");
        if (cookieHeader == null) return null;
        for (String part : cookieHeader.split(";")) {
            String[] pair = part.trim().split("=", 2);
            if (pair.length == 2 && pair[0].equals(name)) return pair[1];
        }
        return null;
    }

    private static Map<String, String> parseForm(String body) {
        Map<String, String> values = new java.util.HashMap<>();
        for (String pair : body.split("&")) {
            String[] parts = pair.split("=", 2);
            if (parts.length == 2) {
                values.put(URLDecoder.decode(parts[0], StandardCharsets.UTF_8),
                        URLDecoder.decode(parts[1], StandardCharsets.UTF_8));
            }
        }
        return values;
    }

    private static String loginPage(String error) {
        String errorHtml = error.isBlank() ? "" : "<p id='login-error'>" + error + "</p>";
        return page("IAM Login", "<h1>University IAM Portal</h1>" + errorHtml
                + "<form method='post' action='/login'>"
                + "<label>Username <input id='username' name='username'></label>"
                + "<label>Password <input id='password' name='password' type='password'></label>"
                + "<button id='login-button' type='submit'>Sign in</button></form>");
    }

    private static String page(String title, String body) {
        return "<!doctype html><html><head><meta charset='UTF-8'><title>" + title
                + "</title><style>body{font-family:Arial;margin:50px;max-width:650px}"
                + "label{display:block;margin:14px 0}input{margin-left:8px;padding:7px}"
                + "button{padding:8px 18px}a{display:block;margin-top:20px}</style></head>"
                + "<body>" + body + "</body></html>";
    }

    private static void sendHtml(HttpExchange exchange, int status, String body) throws IOException {
        send(exchange, status, "text/html; charset=UTF-8", body);
    }

    private static void sendJson(HttpExchange exchange, int status, String body) throws IOException {
        send(exchange, status, "application/json; charset=UTF-8", body);
    }

    private static void send(HttpExchange exchange, int status, String contentType, String body)
            throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", contentType);
        exchange.sendResponseHeaders(status, bytes.length);
        try (var output = exchange.getResponseBody()) {
            output.write(bytes);
        }
    }

    private static void redirect(HttpExchange exchange, String location) throws IOException {
        exchange.getResponseHeaders().set("Location", location);
        exchange.sendResponseHeaders(302, -1);
        exchange.close();
    }
}
