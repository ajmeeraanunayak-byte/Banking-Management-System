import com.sun.net.httpserver.*;
import java.io.*;
import java.math.BigDecimal;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/** Web server: serves the page and the API. */
public class Main {
    static final BankOperations bank = new BankService("bank.dat");
    static final Map<String, Integer> sessions = new ConcurrentHashMap<>();

    public static void main(String[] args) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 8080), 0);
        server.createContext("/", x -> {
            if (!x.getRequestURI().getPath().equals("/")) send(x, 404, "text/plain", "Not found");
            else send(x, 200, "text/html", new String(
                    Files.readAllBytes(Paths.get("web/index.html")), StandardCharsets.UTF_8));
        });
        server.createContext("/api/", Main::api);
        server.start();
        System.out.println("Bank is running: open http://localhost:8080");
    }

    static void api(HttpExchange x) throws IOException {
        try {
            if (!x.getRequestMethod().equals("POST")) throw new IllegalArgumentException("Use POST");
            Map<String, String> in = form(x);
            String action = x.getRequestURI().getPath().substring(5);
            if (action.equals("open")) {
                Account a = bank.open(in.get("name"), in.get("pin"), paise(in.get("amount")));
                send(x, 200, "application/json", "{\"number\":" + a.getNumber() + "}");
                return;
            }
            if (action.equals("login")) {
                Account a = bank.login(number(in.get("number")), in.get("pin"));
                String token = UUID.randomUUID().toString();
                sessions.put(token, a.getNumber());
                send(x, 200, "application/json", "{\"token\":\"" + token + "\"}");
                return;
            }
            Integer me = sessions.get(in.getOrDefault("token", ""));
            if (me == null) throw new IllegalArgumentException("Please log in again");
            switch (action) {
                case "deposit": bank.deposit(me, paise(in.get("amount"))); break;
                case "withdraw": bank.withdraw(me, paise(in.get("amount"))); break;
                case "transfer": bank.transfer(me, number(in.get("to")), paise(in.get("amount"))); break;
                case "account": break;
                case "logout": sessions.remove(in.get("token")); break;
                default: throw new IllegalArgumentException("Unknown action");
            }
            Account a = bank.find(me);
            StringJoiner rows = new StringJoiner(",", "[", "]");
            for (String row : bank.history(me)) rows.add(quote(row));
            send(x, 200, "application/json", "{\"number\":" + me + ",\"name\":" + quote(a.getName())
                    + ",\"balance\":" + a.getBalance() / 100.0 + ",\"history\":" + rows + "}");
        } catch (IllegalArgumentException e) {
            send(x, 400, "application/json", "{\"error\":" + quote(e.getMessage()) + "}");
        } catch (RuntimeException e) {
            e.printStackTrace();
            send(x, 500, "application/json", "{\"error\":\"Server error\"}");
        }
    }

    static Map<String, String> form(HttpExchange x) throws IOException {
        ByteArrayOutputStream body = new ByteArrayOutputStream();
        InputStream in = x.getRequestBody();
        for (int b; (b = in.read()) != -1; ) {
            body.write(b);
            if (body.size() > 4096) throw new IllegalArgumentException("Request too large");
        }
        Map<String, String> map = new HashMap<>();
        for (String pair : body.toString("UTF-8").split("&")) {
            String[] p = pair.split("=", 2);
            if (p.length == 2) map.put(p[0], URLDecoder.decode(p[1], "UTF-8"));
        }
        return map;
    }

    static long paise(String s) {
        if (s == null || s.isEmpty()) return 0;
        if (!s.matches("\\d{1,10}(\\.\\d{1,2})?")) throw new IllegalArgumentException("Enter a valid amount");
        return new BigDecimal(s).movePointRight(2).longValueExact();
    }

    static int number(String s) {
        if (s == null || !s.matches("\\d{1,9}")) throw new IllegalArgumentException("Enter a valid account number");
        return Integer.parseInt(s);
    }

    static String quote(String s) {
        return "\"" + s.replace("\\", "\\\\").replace("\"", "\\\"") + "\"";
    }

    static void send(HttpExchange x, int code, String type, String text) throws IOException {
        byte[] bytes = text.getBytes(StandardCharsets.UTF_8);
        x.getResponseHeaders().set("Content-Type", type + "; charset=utf-8");
        x.sendResponseHeaders(code, bytes.length);
        try (OutputStream out = x.getResponseBody()) { out.write(bytes); }
    }
}
