import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.HashMap;

public class ChatServer {

    private static final int PORT = 5000;
    private static final String GLOBAL_HISTORY_FILE = "global_history.txt";
    private static final String DM_HISTORY_FILE = "dm_history.txt";
    private static final int MAX_GLOBAL_MESSAGES = 50;

    // Stores active users in a map
    private HashMap<String, ClientHandler> users = new HashMap<>();

    public static void main(String[] args) {
        ChatServer server = new ChatServer();
        server.startServer();
    }

    public void startServer() {
        System.out.println("Server starting...");

        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            System.out.println("Server is listening on port " + PORT);

            while (true) {
                Socket socket = serverSocket.accept();
                System.out.println("New client connected.");

                // Creates a new thread for each client
                ClientHandler handler = new ClientHandler(socket, this);
                Thread thread = new Thread(handler);
                thread.start();
            }

        } catch (IOException e) {
            System.out.println("Server error: " + e.getMessage());
        }
    }

    // Adds user if username is unique
    public synchronized boolean addUser(String username, ClientHandler handler) {
        if (users.containsKey(username)) {
            return false;
        }

        users.put(username, handler);
        broadcastUserList();
        return true;
    }

    // Removes user on disconnect
    public synchronized void removeUser(String username) {
        if (username != null) {
            users.remove(username);
            broadcast("SERVER: " + username + " left the chat.");
            broadcastUserList();
        }
    }

    // Sends global message to all clients
    public synchronized void broadcast(String message) {
        saveGlobalMessage(message);

        for (ClientHandler user : users.values()) {
            user.sendMessage(message);
        }
    }

    // Sends private message between two users
    public synchronized void sendPrivateMessage(String sender, String receiver, String message) {
        ClientHandler receiverHandler = users.get(receiver);
        ClientHandler senderHandler = users.get(sender);

        if (receiverHandler == null) {
            senderHandler.sendMessage("SERVER: User not found.");
            return;
        }

        String fullMessage = "DM from " + sender + " to " + receiver + ": " + message;

        receiverHandler.sendMessage(fullMessage);
        senderHandler.sendMessage(fullMessage);

        saveDMMessage(fullMessage);
    }

    // Sends updated user list to all clients
    public synchronized void broadcastUserList() {
        String userList = "USERS: " + users.keySet();

        for (ClientHandler user : users.values()) {
            user.sendMessage(userList);
        }
    }

    // Saves global messages and keeps only the newest 50
    private void saveGlobalMessage(String message) {
        ArrayList<String> messages = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(new FileReader(GLOBAL_HISTORY_FILE))) {
            String line;

            while ((line = reader.readLine()) != null) {
                messages.add(line);
            }

        } catch (IOException e) {
            // File may not exist yet.
        }

        messages.add(message);

        while (messages.size() > MAX_GLOBAL_MESSAGES) {
            messages.remove(0); // removes oldest message
        }

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(GLOBAL_HISTORY_FILE))) {
            for (String savedMessage : messages) {
                writer.write(savedMessage);
                writer.newLine();
            }

        } catch (IOException e) {
            System.out.println("Could not save global message: " + e.getMessage());
        }
    }

    // Saves private messages to a separate DM history file
    private void saveDMMessage(String message) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(DM_HISTORY_FILE, true))) {
            writer.write(message);
            writer.newLine();

        } catch (IOException e) {
            System.out.println("Could not save DM message: " + e.getMessage());
        }
    }
}