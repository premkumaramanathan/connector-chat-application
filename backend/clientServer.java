import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

import org.java_websocket.client.WebSocketClient;
import org.java_websocket.handshake.ServerHandshake;

public class clientServer extends WebSocketClient {

    private final String username;


    // =====================================================
    // CONSTRUCTOR
    // =====================================================

    public clientServer(
            String username,
            int port
    ) throws Exception {

        super(
                new URI(
                        "ws://localhost:"
                        + port
                        + "/?username="
                        + URLEncoder.encode(
                                username,
                                StandardCharsets.UTF_8
                        )
                        + "&room="
                        + port
                )
        );


        this.username =
                username;
    }


    // =====================================================
    // CONNECTED
    // =====================================================

    @Override
    public void onOpen(
            ServerHandshake handshake
    ) {

        System.out.println();
        System.out.println(
                "================================"
        );

        System.out.println(
                " CONNECTED TO CONNECTOR"
        );

        System.out.println(
                " Username : "
                + username
        );

        System.out.println(
                "================================"
        );

        System.out.println(
                "Type message and press ENTER."
        );

        System.out.println(
                "Type /leave to disconnect."
        );

        System.out.println();
    }


    // =====================================================
    // MESSAGE RECEIVED
    // =====================================================

    @Override
    public void onMessage(
            String message
    ) {

        System.out.println(
                "\nSERVER >> "
                + message
        );

        System.out.print(
                "You >> "
        );
    }


    // =====================================================
    // CLOSED
    // =====================================================

    @Override
    public void onClose(
            int code,
            String reason,
            boolean remote
    ) {

        System.out.println();

        System.out.println(
                "Disconnected from server."
        );

        System.out.println(
                "Reason: "
                + reason
        );
    }


    // =====================================================
    // ERROR
    // =====================================================

    @Override
    public void onError(
            Exception exception
    ) {

        System.out.println(
                "Client error:"
        );

        exception.printStackTrace();
    }


    // =====================================================
    // SEND MESSAGE
    // =====================================================

    public void sendChatMessage(
            String text
    ) {

        String json =
                "{"
                + "\"type\":\"MESSAGE\","
                + "\"message\":\""
                + escape(text)
                + "\""
                + "}";


        send(
                json
        );
    }


    // =====================================================
    // MAIN
    // =====================================================

    public static void main(
            String[] args
    ) {

        try {

            Scanner scanner =
                    new Scanner(
                            System.in
                    );


            System.out.print(
                    "Enter username: "
            );


            String username =
                    scanner.nextLine()
                            .trim();


            if (
                    username.isBlank()
            ) {

                username = "Guest";
            }


            System.out.print(
                    "Enter port [7700]: "
            );


            String portInput =
                    scanner.nextLine()
                            .trim();


            int port = 7700;


            if (
                    !portInput.isBlank()
            ) {

                port =
                        Integer.parseInt(
                                portInput
                        );
            }


            clientServer client =
                    new clientServer(
                            username,
                            port
                    );


            System.out.println(
                    "\nConnecting..."
            );


            client.connect();


            // Give connection some time

            Thread.sleep(
                    1500
            );


            while (
                    client.isOpen()
            ) {

                System.out.print(
                        "You >> "
                );


                String message =
                        scanner.nextLine();


                if (
                        message.equalsIgnoreCase(
                                "/leave"
                        )
                ) {

                    client.close();

                    break;
                }


                if (
                        !message.isBlank()
                ) {

                    client.sendChatMessage(
                            message
                    );
                }
            }


            scanner.close();


        } catch (Exception e) {

            System.out.println(
                    "Unable to start client."
            );

            e.printStackTrace();
        }
    }


    // =====================================================
    // ESCAPE
    // =====================================================

    private static String escape(
            String value
    ) {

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