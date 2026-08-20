import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class RoomManager {

    // =====================================================
    // ROOMS
    // =====================================================

    private static final Map<Integer, List<ClientConnection>> rooms =
            new HashMap<>();


    // =====================================================
    // JOIN ROOM
    // =====================================================

    public static synchronized void joinRoom(
            int room,
            String username,
            ClientConnection client
    ) {

        List<ClientConnection> users =
                rooms.computeIfAbsent(
                        room,
                        k -> new ArrayList<>()
                );


        // Avoid duplicate same socket

        if (!users.contains(client)) {

            users.add(client);
        }


        System.out.println(
                username
                + " joined room "
                + room
        );


        broadcastUsers(room);
    }


    // =====================================================
    // LEAVE ROOM
    // =====================================================

    public static synchronized void leaveRoom(
            int room,
            String username
    ) {

        List<ClientConnection> users =
                rooms.get(room);


        if (users == null) {
            return;
        }


        users.removeIf(
                client ->
                        client.getUsername()
                                .equals(username)
        );


        System.out.println(
                username
                + " left room "
                + room
        );


        if (users.isEmpty()) {

            rooms.remove(room);

        } else {

            broadcastUsers(room);
        }
    }


    // =====================================================
    // BROADCAST MESSAGE
    // =====================================================

    public static synchronized void broadcastMessage(
            int room,
            String sender,
            String message
    ) {

        List<ClientConnection> users =
                rooms.get(room);


        if (users == null) {
            return;
        }


        for (ClientConnection client : users) {

            client.sendMessage(
                    sender,
                    message
            );
        }
    }


    // =====================================================
    // BROADCAST SYSTEM MESSAGE
    // =====================================================

    public static synchronized void broadcastSystemMessage(
            int room,
            String message
    ) {

        List<ClientConnection> users =
                rooms.get(room);


        if (users == null) {
            return;
        }


        for (ClientConnection client : users) {

            client.sendSystemMessage(
                    message
            );
        }
    }


    // =====================================================
    // BROADCAST USERS
    // =====================================================

    public static synchronized void broadcastUsers(
            int room
    ) {

        List<ClientConnection> users =
                rooms.get(room);


        if (users == null) {
            return;
        }


        List<String> usernames =
                new ArrayList<>();


        for (ClientConnection client : users) {

            usernames.add(
                    client.getUsername()
            );
        }


        String usersString =
                String.join(
                        ",",
                        usernames
                );


        for (ClientConnection client : users) {

            client.sendUsers(
                    usersString
            );
        }
    }


    // =====================================================
    // GET USERS
    // =====================================================

    public static synchronized List<String> getUsers(
            int room
    ) {

        List<ClientConnection> users =
                rooms.get(room);


        if (users == null) {

            return Collections.emptyList();
        }


        List<String> result =
                new ArrayList<>();


        for (ClientConnection client : users) {

            result.add(
                    client.getUsername()
            );
        }


        return result;
    }


    // =====================================================
    // ROOM EXISTS
    // =====================================================

    public static synchronized boolean roomExists(
            int room
    ) {

        return rooms.containsKey(room);
    }


    // =====================================================
    // ROOM USER COUNT
    // =====================================================

    public static synchronized int getUserCount(
            int room
    ) {

        List<ClientConnection> users =
                rooms.get(room);


        if (users == null) {
            return 0;
        }


        return users.size();
    }


    // =====================================================
    // CLEAR ROOM
    // =====================================================

    public static synchronized void clearRoom(
            int room
    ) {

        rooms.remove(room);
    }


    // =====================================================
    // CLEAR ALL ROOMS
    // =====================================================

    public static synchronized void clearAllRooms() {

        rooms.clear();
    }
}