import org.java_websocket.WebSocket;
import org.java_websocket.handshake.ClientHandshake;
import org.java_websocket.server.WebSocketServer;

import java.net.InetSocketAddress;
import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class chatServer extends WebSocketServer {

    // =====================================================
    // ALL CONNECTED CLIENTS
    // =====================================================

    private static final Map<WebSocket, ClientConnection> clients =
            new ConcurrentHashMap<>();


    // =====================================================
    // CONSTRUCTOR
    // =====================================================

    public chatServer(int port) {

        super(
                new InetSocketAddress(port)
        );
    }


    // =====================================================
    // SERVER START
    // =====================================================

    @Override
    public void onStart() {

        System.out.println();
        System.out.println("========================================");
        System.out.println("       CONNECTOR CHAT SERVER");
        System.out.println("========================================");
        System.out.println("WebSocket Server : RUNNING");
        System.out.println("Chat Port        : 7700");
        System.out.println("URL              : ws://localhost:7700");
        System.out.println("========================================");
        System.out.println();

        setConnectionLostTimeout(30);
    }


    // =====================================================
    // CLIENT CONNECTED
    // =====================================================

    @Override
    public void onOpen(
            WebSocket connection,
            ClientHandshake handshake
    ) {

        String resource =
                handshake.getResourceDescriptor();

        String username =
                getQueryParameter(
                        resource,
                        "username"
                );

        String roomString =
                getQueryParameter(
                        resource,
                        "room"
                );


        // Default username

        if (
                username == null ||
                username.isBlank()
        ) {

            username = "Guest";
        }


        // Default room

        int room = 7700;


        try {

            if (
                    roomString != null &&
                    !roomString.isBlank()
            ) {

                room =
                        Integer.parseInt(
                                roomString
                        );
            }

        } catch (NumberFormatException e) {

            room = 7700;
        }


        // =================================================
        // CREATE CLIENT
        // =================================================

        ClientConnection client =
                new ClientConnection(
                        connection,
                        username,
                        room
                );


        clients.put(
                connection,
                client
        );


        // =================================================
        // JOIN ROOM
        // =================================================

        RoomManager.joinRoom(
                room,
                username,
                client
        );


        System.out.println(
                "JOINED  | "
                + username
                + " | Room: "
                + room
        );


        // =================================================
        // SEND CONNECTED EVENT
        // =================================================

        connection.send(
                "{"
                + "\"type\":\"CONNECTED\","
                + "\"username\":\""
                + escape(username)
                + "\","
                + "\"room\":"
                + room
                + "}"
        );


        // =================================================
        // INFORM ROOM
        // =================================================

        RoomManager.broadcastSystemMessage(
                room,
                username + " joined the room"
        );


        // =================================================
        // UPDATE USERS
        // =================================================

        RoomManager.broadcastUsers(
                room
        );
    }


    // =====================================================
    // MESSAGE RECEIVED
    // =====================================================

    @Override
    public void onMessage(
            WebSocket connection,
            String message
    ) {

        ClientConnection client =
                clients.get(connection);


        if (client == null) {
            return;
        }


        System.out.println(
                "MESSAGE | "
                + client.getUsername()
                + " : "
                + message
        );


        String type =
                getJsonValue(
                        message,
                        "type"
                );


        if (type == null) {
            return;
        }


        // =================================================
        // NORMAL MESSAGE
        // =================================================

        if (
                type.equalsIgnoreCase("MESSAGE")
        ) {

            String text =
                    getJsonValue(
                            message,
                            "message"
                    );


            if (
                    text == null ||
                    text.isBlank()
            ) {

                return;
            }


            RoomManager.broadcastMessage(
                    client.getRoom(),
                    client.getUsername(),
                    text
            );

            return;
        }


        // =================================================
        // LEAVE
        // =================================================

        if (
                type.equalsIgnoreCase("LEAVE")
        ) {

            removeClient(
                    connection
            );
        }
    }


    // =====================================================
    // CLIENT DISCONNECTED
    // =====================================================

    @Override
    public void onClose(
            WebSocket connection,
            int code,
            String reason,
            boolean remote
    ) {

        ClientConnection client =
                clients.get(connection);


        if (client != null) {

            System.out.println(
                    "LEFT    | "
                    + client.getUsername()
                    + " | Room: "
                    + client.getRoom()
            );
        }


        removeClient(
                connection
        );
    }


    // =====================================================
    // ERROR
    // =====================================================

    @Override
    public void onError(
            WebSocket connection,
            Exception exception
    ) {

        System.out.println(
                "========================================"
        );

        System.out.println(
                "CHAT SERVER ERROR"
        );

        System.out.println(
                "========================================"
        );


        if (exception != null) {

            exception.printStackTrace();
        }
    }


    // =====================================================
    // REMOVE CLIENT
    // =====================================================

    private void removeClient(
            WebSocket connection
    ) {

        ClientConnection client =
                clients.remove(
                        connection
                );


        if (client == null) {
            return;
        }


        int room =
                client.getRoom();


        String username =
                client.getUsername();


        // Leave RoomManager

        RoomManager.leaveRoom(
                room,
                username
        );


        // Inform remaining users

        RoomManager.broadcastSystemMessage(
                room,
                username + " left the room"
        );


        // Update online users

        RoomManager.broadcastUsers(
                room
        );
    }


    // =====================================================
    // GET QUERY PARAMETER
    // =====================================================

    private static String getQueryParameter(
            String resource,
            String parameter
    ) {

        try {

            URI uri =
                    new URI(
                            resource
                    );


            String query =
                    uri.getQuery();


            if (query == null) {
                return null;
            }


            String[] pairs =
                    query.split("&");


            for (String pair : pairs) {

                String[] values =
                        pair.split(
                                "=",
                                2
                        );


                if (
                        values.length == 2 &&
                        values[0].equals(parameter)
                ) {

                    return URLDecoder.decode(
                            values[1],
                            StandardCharsets.UTF_8
                    );
                }
            }

        } catch (Exception e) {

            System.out.println(
                    "Query parameter error: "
                    + e.getMessage()
            );
        }


        return null;
    }


    // =====================================================
    // SIMPLE JSON VALUE
    // =====================================================

    private static String getJsonValue(
            String json,
            String key
    ) {

        try {

            String search =
                    "\"" + key + "\"";


            int keyIndex =
                    json.indexOf(
                            search
                    );


            if (keyIndex == -1) {
                return null;
            }


            int colon =
                    json.indexOf(
                            ":",
                            keyIndex
                    );


            if (colon == -1) {
                return null;
            }


            int firstQuote =
                    json.indexOf(
                            "\"",
                            colon
                    );


            if (firstQuote == -1) {
                return null;
            }


            int secondQuote =
                    findClosingQuote(
                            json,
                            firstQuote + 1
                    );


            if (secondQuote == -1) {
                return null;
            }


            return json.substring(
                    firstQuote + 1,
                    secondQuote
            );

        } catch (Exception e) {

            return null;
        }
    }


    // =====================================================
    // FIND JSON CLOSING QUOTE
    // =====================================================

    private static int findClosingQuote(
            String text,
            int start
    ) {

        boolean escaped = false;


        for (
                int i = start;
                i < text.length();
                i++
        ) {

            char c =
                    text.charAt(i);


            if (
                    c == '"' &&
                    !escaped
            ) {

                return i;
            }


            if (c == '\\') {

                escaped = !escaped;

            } else {

                escaped = false;
            }
        }


        return -1;
    }


    // =====================================================
    // ESCAPE JSON
    // =====================================================

    private static String escape(
            String value
    ) {

        if (value == null) {
            return "";
        }


        return value
                .replace(
                        "\\",
                        "\\\\"
                )
                .replace(
                        "\"",
                        "\\\""
                )
                .replace(
                        "\n",
                        "\\n"
                )
                .replace(
                        "\r",
                        "\\r"
                );
    }


    // =====================================================
    // MAIN
    // =====================================================

    public static void main(
            String[] args
    ) {

        int port = 7700;


        if (
                args.length > 0
        ) {

            try {

                port =
                        Integer.parseInt(
                                args[0]
                        );

            } catch (Exception e) {

                port = 7700;
            }
        }


        chatServer server =
                new chatServer(
                        port
                );


        server.start();


        System.out.println(
                "Starting Connector Chat Server..."
        );

        System.out.println(
                "WebSocket: ws://localhost:"
                + port
        );
    }
}


/*
=========================================================
CLIENT CONNECTION
=========================================================
*/

class ClientConnection {

    private final WebSocket socket;

    private final String username;

    private final int room;


    public ClientConnection(
            WebSocket socket,
            String username,
            int room
    ) {

        this.socket = socket;

        this.username = username;

        this.room = room;
    }


    public WebSocket getSocket() {

        return socket;
    }


    public String getUsername() {

        return username;
    }


    public int getRoom() {

        return room;
    }


    // =====================================================
    // SEND MESSAGE
    // =====================================================

    public void sendMessage(
            String sender,
            String message
    ) {

        String json =
                "{"
                + "\"type\":\"MESSAGE\","
                + "\"sender\":\""
                + escape(sender)
                + "\","
                + "\"message\":\""
                + escape(message)
                + "\""
                + "}";


        socket.send(
                json
        );
    }


    // =====================================================
    // SEND USER LIST
    // =====================================================

    public void sendUsers(
            String users
    ) {

        String json =
                "{"
                + "\"type\":\"USERS\","
                + "\"users\":\""
                + escape(users)
                + "\""
                + "}";


        socket.send(
                json
        );
    }


    // =====================================================
    // SYSTEM MESSAGE
    // =====================================================

    public void sendSystemMessage(
            String message
    ) {

        String json =
                "{"
                + "\"type\":\"SYSTEM\","
                + "\"message\":\""
                + escape(message)
                + "\""
                + "}";


        socket.send(
                json
        );
    }


    private String escape(
            String value
    ) {

        if (value == null) {
            return "";
        }


        return value
                .replace(
                        "\\",
                        "\\\\"
                )
                .replace(
                        "\"",
                        "\\\""
                )
                .replace(
                        "\n",
                        "\\n"
                )
                .replace(
                        "\r",
                        "\\r"
                );
    }
}