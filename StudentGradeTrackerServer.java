import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.*;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.Executors;

public class StudentGradeTrackerServer {
    private static final int PORT = 8080;
    private static final Path DATA_FILE = Paths.get("data", "students.csv");
    private static final List<Student> students = new ArrayList<>();
    private static int nextId = 1;

    static class Student {
        int id;
        String rollNo;
        String name;
        int mark1, mark2, mark3;

        Student(int id, String rollNo, String name, int mark1, int mark2, int mark3) {
            this.id = id;
            this.rollNo = rollNo;
            this.name = name;
            this.mark1 = mark1;
            this.mark2 = mark2;
            this.mark3 = mark3;
        }

        double average() {
            return (mark1 + mark2 + mark3) / 3.0;
        }

        int highest() {
            return Math.max(mark1, Math.max(mark2, mark3));
        }

        int lowest() {
            return Math.min(mark1, Math.min(mark2, mark3));
        }
    }

    public static void main(String[] args) throws Exception {
        loadStudents();

        HttpServer server = HttpServer.create(new InetSocketAddress(PORT), 0);
        server.createContext("/api/students", StudentGradeTrackerServer::handleStudents);
        server.createContext("/", StudentGradeTrackerServer::serveWebsite);
        server.setExecutor(Executors.newCachedThreadPool());
        server.start();

        System.out.println("======================================");
        System.out.println(" Student Grade Tracker is running!");
        System.out.println(" Open: http://localhost:" + PORT);
        System.out.println(" Press Ctrl+C to stop the server.");
        System.out.println("======================================");
    }

    private static synchronized void handleStudents(HttpExchange exchange) throws IOException {
        String method = exchange.getRequestMethod();

        try {
            if ("GET".equalsIgnoreCase(method)) {
                sendJson(exchange, 200, studentsToJson());
            } else if ("POST".equalsIgnoreCase(method)) {
                Map<String, String> form = parseForm(readBody(exchange));
                String rollNo = clean(form.get("rollNo"));
                String name = clean(form.get("name"));

                if (rollNo.isEmpty() || name.isEmpty()) {
                    sendJson(exchange, 400, "{\"error\":\"Roll number and student name are required.\"}");
                    return;
                }

                int mark1 = parseMark(form.get("mark1"));
                int mark2 = parseMark(form.get("mark2"));
                int mark3 = parseMark(form.get("mark3"));

                for (Student s : students) {
                    if (s.rollNo.equalsIgnoreCase(rollNo)) {
                        sendJson(exchange, 409, "{\"error\":\"This roll number already exists.\"}");
                        return;
                    }
                }

                Student student = new Student(nextId++, rollNo, name, mark1, mark2, mark3);
                students.add(student);
                saveStudents();
                sendJson(exchange, 201, studentToJson(student));
            } else if ("DELETE".equalsIgnoreCase(method)) {
                String query = exchange.getRequestURI().getRawQuery();
                Map<String, String> params = parseForm(query == null ? "" : query);
                int id = Integer.parseInt(params.getOrDefault("id", "0"));

                boolean removed = students.removeIf(s -> s.id == id);
                if (removed) {
                    saveStudents();
                    sendJson(exchange, 200, "{\"message\":\"Student deleted successfully.\"}");
                } else {
                    sendJson(exchange, 404, "{\"error\":\"Student not found.\"}");
                }
            } else {
                sendJson(exchange, 405, "{\"error\":\"Method not allowed.\"}");
            }
        } catch (IllegalArgumentException ex) {
            sendJson(exchange, 400, "{\"error\":\"" + jsonEscape(ex.getMessage()) + "\"}");
        } catch (Exception ex) {
            ex.printStackTrace();
            sendJson(exchange, 500, "{\"error\":\"Server error. Please try again.\"}");
        }
    }

    private static int parseMark(String value) {
        try {
            int mark = Integer.parseInt(value);
            if (mark < 0 || mark > 100) {
                throw new IllegalArgumentException("Marks must be between 0 and 100.");
            }
            return mark;
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Please enter valid marks between 0 and 100.");
        }
    }

    private static String clean(String value) {
        return value == null ? "" : value.trim();
    }

    private static String readBody(HttpExchange exchange) throws IOException {
        try (InputStream input = exchange.getRequestBody()) {
            return new String(input.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    private static Map<String, String> parseForm(String body) throws UnsupportedEncodingException {
        Map<String, String> result = new HashMap<>();
        if (body == null || body.isEmpty()) return result;

        for (String pair : body.split("&")) {
            String[] parts = pair.split("=", 2);
            String key = URLDecoder.decode(parts[0], "UTF-8");
            String value = parts.length > 1 ? URLDecoder.decode(parts[1], "UTF-8") : "";
            result.put(key, value);
        }
        return result;
    }

    private static String studentsToJson() {
        StringBuilder json = new StringBuilder("[");
        for (int i = 0; i < students.size(); i++) {
            if (i > 0) json.append(",");
            json.append(studentToJson(students.get(i)));
        }
        return json.append("]").toString();
    }

    private static String studentToJson(Student s) {
        return String.format(Locale.US,
            "{\"id\":%d,\"rollNo\":\"%s\",\"name\":\"%s\",\"mark1\":%d,\"mark2\":%d,\"mark3\":%d,\"average\":%.2f,\"highest\":%d,\"lowest\":%d}",
            s.id, jsonEscape(s.rollNo), jsonEscape(s.name),
            s.mark1, s.mark2, s.mark3, s.average(), s.highest(), s.lowest());
    }

    private static String jsonEscape(String value) {
        return value.replace("\\", "\\\\").replace("\"", "\\\"")
                    .replace("\n", "\\n").replace("\r", "\\r");
    }

    private static void sendJson(HttpExchange exchange, int status, String body) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
        exchange.getResponseHeaders().set("Cache-Control", "no-store");
        exchange.sendResponseHeaders(status, bytes.length);
        try (OutputStream output = exchange.getResponseBody()) {
            output.write(bytes);
        }
    }

    private static void serveWebsite(HttpExchange exchange) throws IOException {
        String path = exchange.getRequestURI().getPath();
        if ("/".equals(path)) path = "/index.html";

        // Only serve files from the public folder.
        Path file = Paths.get("public", path.substring(1)).normalize();
        if (!file.startsWith(Paths.get("public")) || !Files.exists(file) || Files.isDirectory(file)) {
            byte[] notFound = "404 - File not found".getBytes(StandardCharsets.UTF_8);
            exchange.sendResponseHeaders(404, notFound.length);
            try (OutputStream output = exchange.getResponseBody()) {
                output.write(notFound);
            }
            return;
        }

        String contentType = "text/plain; charset=UTF-8";
        String fileName = file.getFileName().toString().toLowerCase(Locale.ROOT);
        if (fileName.endsWith(".html")) contentType = "text/html; charset=UTF-8";
        else if (fileName.endsWith(".css")) contentType = "text/css; charset=UTF-8";
        else if (fileName.endsWith(".js")) contentType = "application/javascript; charset=UTF-8";

        byte[] bytes = Files.readAllBytes(file);
        exchange.getResponseHeaders().set("Content-Type", contentType);
        exchange.sendResponseHeaders(200, bytes.length);
        try (OutputStream output = exchange.getResponseBody()) {
            output.write(bytes);
        }
    }

    private static void loadStudents() throws IOException {
        Files.createDirectories(DATA_FILE.getParent());
        if (!Files.exists(DATA_FILE)) {
            Files.write(DATA_FILE, "id,rollNo,name,mark1,mark2,mark3\n".getBytes(StandardCharsets.UTF_8));
            return;
        }

        List<String> lines = Files.readAllLines(DATA_FILE, StandardCharsets.UTF_8);
        for (int i = 1; i < lines.size(); i++) {
            String[] p = lines.get(i).split(",", -1);
            if (p.length == 6) {
                try {
                    Student s = new Student(Integer.parseInt(p[0]), p[1], p[2],
                        Integer.parseInt(p[3]), Integer.parseInt(p[4]), Integer.parseInt(p[5]));
                    students.add(s);
                    nextId = Math.max(nextId, s.id + 1);
                } catch (NumberFormatException ignored) {
                    System.out.println("Skipped invalid data row: " + lines.get(i));
                }
            }
        }
    }

    private static void saveStudents() throws IOException {
        Files.createDirectories(DATA_FILE.getParent());
        StringBuilder csv = new StringBuilder("id,rollNo,name,mark1,mark2,mark3\n");
        for (Student s : students) {
            // Commas and newlines are replaced to keep this beginner-friendly CSV format safe.
            csv.append(s.id).append(",")
               .append(s.rollNo.replace(",", " ")).append(",")
               .append(s.name.replace(",", " ").replace("\n", " ")).append(",")
               .append(s.mark1).append(",").append(s.mark2).append(",").append(s.mark3).append("\n");
        }
        Files.write(DATA_FILE, csv.toString().getBytes(StandardCharsets.UTF_8));
    }
}
