import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.HashMap;

public class ChatServer {

    private static final int PORT = 5000;
    private static final String HISTORY_FILE = "chat_history.txt";

    // Stores active users (username -> client handler)
    private HashMap<String, ClientHandler> users = new HashMap<>();

    public static void main(String[] args) {
        ChatServer server = new ChatServer();
        server.startServer();
    }

    // Starts server and listens for clients
    public void startServer() {
        System.out.println("Server starting...");

        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            System.out.println("Server is listening on port " + PORT);

            while (true) {
                Socket socket = serverSocket.accept(); // waits for client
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
        broadcastUserList(); // updates all clients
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

    // Sends message to all clients
    public synchronized void broadcast(String message) {
        saveMessage(message); // save message to file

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

        saveMessage(fullMessage); // save DM to file
    }

    // Sends updated user list to all clients
    public synchronized void broadcastUserList() {
        String userList = "USERS: " + users.keySet();

        for (ClientHandler user : users.values()) {
            user.sendMessage(userList);
        }
    }

    // Saves messages to a text file
    private void saveMessage(String message) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(HISTORY_FILE, true))) {
            writer.write(message);
            writer.newLine();
        } catch (IOException e) {
            System.out.println("Could not save message: " + e.getMessage());
        }
    }
}