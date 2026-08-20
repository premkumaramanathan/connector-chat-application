import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

import java.net.InetSocketAddress;
import java.net.URLDecoder;

import java.nio.charset.StandardCharsets;

import java.util.HashMap;
import java.util.Map;


public class servers {

    public static void main(String[] args) throws Exception {

        HttpServer server =
                HttpServer.create(
                        new InetSocketAddress(8080),
                        0
                );


        // CREATE ACCOUNT
        server.createContext(
                "/register",
                servers::register
        );


        // LOGIN
        server.createContext(
                "/login",
                servers::login
        );


        server.setExecutor(null);

        server.start();

        System.out.println(
                "Server started at http://localhost:8080"
        );
    }


    // =====================================================
    // REGISTER
    // =====================================================

    public static void register(
            HttpExchange exchange
    ) throws IOException {


        if (!exchange.getRequestMethod()
                .equalsIgnoreCase("POST")) {

            sendResponse(
                    exchange,
                    405,
                    "Only POST method is allowed"
            );

            return;
        }


        InputStream inputStream =
                exchange.getRequestBody();


        String body =
                new String(
                        inputStream.readAllBytes(),
                        StandardCharsets.UTF_8
                );


        System.out.println(
                "Register data: " + body
        );


        Map<String, String> data =
                parseFormData(body);


        String firstname =
                data.get("firstname");

        String lastname =
                data.get("lastname");

        String email =
                data.get("email");

        String password =
                data.get("password");


        boolean success =
                DAO.createuser(
                        firstname,
                        lastname,
                        email,
                        password
                );


        if (success) {

            sendResponse(
                    exchange,
                    200,
                    "Account created successfully!"
            );

        } else {

            sendResponse(
                    exchange,
                    400,
                    "Account creation failed!"
            );
        }
    }


    // =====================================================
    // LOGIN
    // =====================================================

    public static void login(
            HttpExchange exchange
    ) throws IOException {


        if (!exchange.getRequestMethod()
                .equalsIgnoreCase("POST")) {

            sendResponse(
                    exchange,
                    405,
                    "Only POST method is allowed"
            );

            return;
        }


        InputStream inputStream =
                exchange.getRequestBody();


        String body =
                new String(
                        inputStream.readAllBytes(),
                        StandardCharsets.UTF_8
                );


        System.out.println(
                "Login data: " + body
        );


        Map<String, String> data =
                parseFormData(body);


        String email =
                data.get("email");


        String password =
                data.get("password");


        boolean success =
                DAO.loginUser(
                        email,
                        password
                );


        if (success) {

            sendResponse(
                    exchange,
                    200,
                    "Login successful!"
            );

        } else {

            sendResponse(
                    exchange,
                    401,
                    "Invalid email or password"
            );
        }
    }


    // =====================================================
    // PARSE FORM DATA
    // =====================================================

    private static Map<String, String>
    parseFormData(String body) {


        Map<String, String> data =
                new HashMap<>();


        String[] pairs =
                body.split("&");


        for (String pair : pairs) {


            String[] keyValue =
                    pair.split("=", 2);


            if (keyValue.length == 2) {


                String key =
                        URLDecoder.decode(
                                keyValue[0],
                                StandardCharsets.UTF_8
                        );


                String value =
                        URLDecoder.decode(
                                keyValue[1],
                                StandardCharsets.UTF_8
                        );


                data.put(
                        key,
                        value
                );
            }
        }


        return data;
    }


    // =====================================================
    // SEND RESPONSE
    // =====================================================

    private static void sendResponse(
            HttpExchange exchange,
            int statusCode,
            String response
    ) throws IOException {


        exchange.getResponseHeaders()
                .set(
                        "Access-Control-Allow-Origin",
                        "*"
                );


        exchange.getResponseHeaders()
                .set(
                        "Content-Type",
                        "text/plain; charset=UTF-8"
                );


        byte[] responseBytes =
                response.getBytes(
                        StandardCharsets.UTF_8
                );


        exchange.sendResponseHeaders(
                statusCode,
                responseBytes.length
        );


        OutputStream outputStream =
                exchange.getResponseBody();


        outputStream.write(
                responseBytes
        );


        outputStream.close();
    }
}