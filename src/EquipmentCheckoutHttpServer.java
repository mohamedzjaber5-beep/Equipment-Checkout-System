import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.InputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Lightweight HTTP interface for deploying the existing equipment system on a VPS. */
public class EquipmentCheckoutHttpServer {
    private static final int MAX_INVENTORY = 5;
    private static final int MAX_CHECKOUTS = 3;
    private final EquipmentLinkedList inventory = new EquipmentLinkedList();
    private final EquipmentLinkedList checkedOut = new EquipmentLinkedList();

    public static void main(String[] args) throws Exception {
        int port = Integer.parseInt(System.getenv().getOrDefault("PORT", "8080"));
        EquipmentCheckoutHttpServer app = new EquipmentCheckoutHttpServer();
        HttpServer server = HttpServer.create(new InetSocketAddress("0.0.0.0", port), 0);
        server.createContext("/", app::handle);
        server.setExecutor(null);
        server.start();
        System.out.println("Equipment Checkout API listening on port " + port);
    }

    private void handle(HttpExchange exchange) throws IOException {
        addCors(exchange);
        String method = exchange.getRequestMethod();
        String path = exchange.getRequestURI().getPath();
        if ("OPTIONS".equalsIgnoreCase(method)) { send(exchange, 204, ""); return; }
        try {
            if ("GET".equalsIgnoreCase(method) && "/".equals(path)) {
                send(exchange, 200, "{\"service\":\"Equipment Checkout System\",\"status\":\"running\",\"health\":\"/health\",\"inventory\":\"/api/equipment\"}");
            } else if ("GET".equalsIgnoreCase(method) && "/health".equals(path)) {
                send(exchange, 200, "{\"status\":\"ok\"}");
            } else if ("GET".equalsIgnoreCase(method) && "/api/equipment".equals(path)) {
                send(exchange, 200, "{\"inventory\":" + inventory.toJsonArray() + ",\"checkedOut\":" + checkedOut.toJsonArray() + "}");
            } else if ("POST".equalsIgnoreCase(method) && "/api/equipment".equals(path)) {
                String body = readBody(exchange);
                String id = jsonValue(body, "id");
                String name = jsonValue(body, "name");
                if (id == null || id.trim().isEmpty() || name == null || name.trim().isEmpty()) {
                    send(exchange, 400, error("Both id and name are required."));
                } else if (inventory.size() >= MAX_INVENTORY) {
                    send(exchange, 409, error("Inventory capacity of 5 items reached."));
                } else if (inventory.findById(id) != null) {
                    send(exchange, 409, error("Equipment ID already exists."));
                } else {
                    Equipment item = new Equipment(id, name);
                    inventory.addLast(item);
                    send(exchange, 201, "{\"message\":\"Equipment added\",\"equipment\":" + itemJson(item) + "}");
                }
            } else if ("POST".equalsIgnoreCase(method) && "/api/checkout".equals(path)) {
                String id = jsonValue(readBody(exchange), "id");
                Equipment item = id == null ? null : inventory.findById(id);
                if (id == null || id.trim().isEmpty()) send(exchange, 400, error("Equipment id is required."));
                else if (checkedOut.size() >= MAX_CHECKOUTS) send(exchange, 409, error("Maximum of 3 active checkouts reached."));
                else if (item == null) send(exchange, 404, error("Equipment not found."));
                else if (!item.isAvailable()) send(exchange, 409, error("Equipment is already checked out."));
                else {
                    checkedOut.addLast(item); item.setAvailable(false);
                    send(exchange, 200, "{\"message\":\"Equipment checked out\",\"equipment\":" + itemJson(item) + "}");
                }
            } else if ("POST".equalsIgnoreCase(method) && "/api/return".equals(path)) {
                String id = jsonValue(readBody(exchange), "id");
                Equipment item = id == null ? null : checkedOut.removeById(id);
                if (id == null || id.trim().isEmpty()) send(exchange, 400, error("Equipment id is required."));
                else if (item == null) send(exchange, 404, error("Equipment is not currently checked out."));
                else {
                    item.setAvailable(true);
                    send(exchange, 200, "{\"message\":\"Equipment returned\",\"equipment\":" + itemJson(item) + "}");
                }
            } else {
                send(exchange, 404, error("Endpoint not found."));
            }
        } catch (Exception ex) {
            send(exchange, 500, error("Internal server error."));
        }
    }

    private static String readBody(HttpExchange exchange) throws IOException {
        try (InputStream in = exchange.getRequestBody()) { return new String(in.readAllBytes(), StandardCharsets.UTF_8); }
    }
    private static String jsonValue(String json, String key) {
        Pattern p = Pattern.compile("\\\"" + Pattern.quote(key) + "\\\"\\s*:\\s*\\\"((?:\\\\.|[^\\\"\\\\])*)\\\"");
        Matcher m = p.matcher(json);
        if (!m.find()) return null;
        return m.group(1).replace("\\\"", "\"").replace("\\\\", "\\");
    }
    private static String itemJson(Equipment e) {
        return "{\"id\":\"" + escape(e.getId()) + "\",\"name\":\"" + escape(e.getName()) + "\",\"available\":" + e.isAvailable() + "}";
    }
    private static String error(String message) { return "{\"error\":\"" + escape(message) + "\"}"; }
    private static String escape(String s) {
        return s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n").replace("\r", "\\r");
    }
    private static void addCors(HttpExchange ex) {
        ex.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
        ex.getResponseHeaders().set("Access-Control-Allow-Methods", "GET,POST,OPTIONS");
        ex.getResponseHeaders().set("Access-Control-Allow-Headers", "Content-Type");
        ex.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
    }
    private static void send(HttpExchange ex, int status, String body) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        if (status == 204) { ex.sendResponseHeaders(status, -1); ex.close(); return; }
        ex.sendResponseHeaders(status, bytes.length);
        ex.getResponseBody().write(bytes);
        ex.close();
    }
}
