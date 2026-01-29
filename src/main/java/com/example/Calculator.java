package com.example;

import com.sun.net.httpserver.HttpServer;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URI;
import java.util.HashMap;
import java.util.Map;

public class Calculator {

    // ===== Business logic (used by JUnit) =====
    public int add(int a, int b) {
        return a + b;
    }

    public int subtract(int a, int b) {
        return a - b;
    }

    public int multiply(int a, int b) {
        return a * b;
    }

    public int divide(int a, int b) {
        if (b == 0) {
            throw new IllegalArgumentException("Cannot divide by zero");
        }
        return a / b;
    }

    // ===== Main method (used to run app) =====
    public static void main(String[] args) throws Exception {

        Calculator calc = new Calculator();

        HttpServer server = HttpServer.create(new InetSocketAddress(7000), 0);

        server.createContext("/", exchange -> {

            String html =
                    "<html>" +
                    "<head>" +
                    "<title>Calculator</title>" +
                    "<style>" +
                    "body { background-color:#f0f8ff; font-family:Arial; }" +
                    "h1 { color:#2c3e50; }" +
                    "</style>" +
                    "</head>" +
                    "<body>" +
                    "<h1>Welcome to Calculator App</h1>" +
                    "<form action='/calc' method='get'>" +
                    "Number 1: <input type='number' name='a'><br><br>" +
                    "Number 2: <input type='number' name='b'><br><br>" +
                    "<select name='op'>" +
                    "<option value='add'>Add</option>" +
                    "<option value='sub'>Subtract</option>" +
                    "<option value='mul'>Multiply</option>" +
                    "<option value='div'>Divide</option>" +
                    "</select><br><br>" +
                    "<input type='submit' value='Calculate'>" +
                    "</form>" +
                    "</body>" +
                    "</html>";

            exchange.sendResponseHeaders(200, html.length());
            OutputStream os = exchange.getResponseBody();
            os.write(html.getBytes());
            os.close();
        });

        server.createContext("/calc", exchange -> {

            URI uri = exchange.getRequestURI();
            Map<String, String> params = queryToMap(uri.getQuery());

            int a = Integer.parseInt(params.get("a"));
            int b = Integer.parseInt(params.get("b"));
            String op = params.get("op");

            int result = 0;

            switch (op) {
                case "add": result = calc.add(a, b); break;
                case "sub": result = calc.subtract(a, b); break;
                case "mul": result = calc.multiply(a, b); break;
                case "div": result = calc.divide(a, b); break;
            }

            String response =
                    "<html><body style='background-color:#f0f8ff;font-family:Arial'>" +
                    "<h1>Result = " + result + "</h1>" +
                    "<a href='/'>Back</a>" +
                    "</body></html>";

            exchange.sendResponseHeaders(200, response.length());
            OutputStream os = exchange.getResponseBody();
            os.write(response.getBytes());
            os.close();
        });

        server.start();
        System.out.println("Calculator running on http://localhost:7000");
    }

    private static Map<String, String> queryToMap(String query) {
        Map<String, String> map = new HashMap<>();
        if (query == null) return map;

        for (String pair : query.split("&")) {
            String[] kv = pair.split("=");
            map.put(kv[0], kv[1]);
        }
        return map;
    }
}
