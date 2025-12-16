import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpExchange;
import java.io.*;
import java.net.InetSocketAddress;
import java.util.*;

public class SmartParkingServer {

    static class User {
        String name, email, password, role;
        User(String n, String e, String p, String r) {
            name = n; email = e; password = p; role = r;
        }
    }

    static class Slot {
        String id;
        boolean occupied;
        String bookedBy;
        Slot(String id) { this.id = id; this.occupied = false; }
    }

    private static final Map<String, User> users = new HashMap<>();
    private static final Map<String, Slot> slots = new LinkedHashMap<>();

    public static void main(String[] args) throws IOException {
        // Initialize slots
        for (int i = 1; i <= 5; i++) slots.put("A" + i, new Slot("A" + i));

        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);
        server.createContext("/register", SmartParkingServer::handleRegister);
        server.createContext("/login", SmartParkingServer::handleLogin);
        server.createContext("/slots", SmartParkingServer::handleSlots);
        server.createContext("/book", SmartParkingServer::handleBook);
        server.createContext("/release", SmartParkingServer::handleRelease);

        server.setExecutor(null);
        System.out.println("🚗 Smart Parking API running at http://localhost:8080");
        server.start();
    }

    private static void handleRegister(HttpExchange exchange) throws IOException {
        if ("POST".equals(exchange.getRequestMethod())) {
            String body = new String(exchange.getRequestBody().readAllBytes());
            Map<String, String> data = parseQuery(body);
            users.put(data.get("email"), new User(
                data.get("name"), data.get("email"), data.get("password"), data.getOrDefault("role", "USER")
            ));
            sendResponse(exchange, "✅ User registered: " + data.get("email"));
        } else sendResponse(exchange, "Use POST method for /register");
    }

    private static void handleLogin(HttpExchange exchange) throws IOException {
        if ("POST".equals(exchange.getRequestMethod())) {
            String body = new String(exchange.getRequestBody().readAllBytes());
            Map<String, String> data = parseQuery(body);
            User user = users.get(data.get("email"));
            if (user != null && user.password.equals(data.get("password"))) {
                sendResponse(exchange, "✅ Login success (" + user.role + ")");
            } else {
                sendResponse(exchange, "❌ Invalid credentials");
            }
        } else sendResponse(exchange, "Use POST method for /login");
    }

    private static void handleSlots(HttpExchange exchange) throws IOException {
        StringBuilder sb = new StringBuilder();
        for (Slot s : slots.values()) {
            sb.append(s.id).append(": ").append(s.occupied ? "Occupied by " + s.bookedBy : "Available").append("\n");
        }
        sendResponse(exchange, sb.toString());
    }

    private static void handleBook(HttpExchange exchange) throws IOException {
        if ("POST".equals(exchange.getRequestMethod())) {
            String body = new String(exchange.getRequestBody().readAllBytes());
            Map<String, String> data = parseQuery(body);
            Slot slot = slots.get(data.get("slot"));
            if (slot != null && !slot.occupied) {
                slot.occupied = true;
                slot.bookedBy = data.get("user");
                sendResponse(exchange, "✅ Slot " + slot.id + " booked by " + slot.bookedBy);
            } else sendResponse(exchange, "❌ Slot not available");
        } else sendResponse(exchange, "Use POST method for /book");
    }

    private static void handleRelease(HttpExchange exchange) throws IOException {
        if ("POST".equals(exchange.getRequestMethod())) {
            String body = new String(exchange.getRequestBody().readAllBytes());
            Map<String, String> data = parseQuery(body);
            Slot slot = slots.get(data.get("slot"));
            if (slot != null) {
                slot.occupied = false;
                slot.bookedBy = null;
                sendResponse(exchange, "✅ Slot " + slot.id + " released");
            } else sendResponse(exchange, "❌ Slot not found");
        } else sendResponse(exchange, "Use POST method for /release");
    }

    private static Map<String, String> parseQuery(String body) {
        Map<String, String> map = new HashMap<>();
        for (String pair : body.split("&")) {
            String[] kv = pair.split("=");
            if (kv.length == 2) map.put(kv[0], kv[1]);
        }
        return map;
    }

    private static void sendResponse(HttpExchange exchange, String response) throws IOException {
        exchange.sendResponseHeaders(200, response.getBytes().length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(response.getBytes());
        }
    }
}
