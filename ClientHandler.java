import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

public class ClientHandler implements Runnable {

    private Socket socket;
    private ChatServer server;
    private BufferedReader input;
    private PrintWriter output;
    private String username;

    public ClientHandler(Socket socket, ChatServer server) {
        this.socket = socket;
        this.server = server;
    }

    @Override
    public void run() {
        try {
            input = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            output = new PrintWriter(socket.getOutputStream(), true);

            setupUsername();     // handles username input
            sendChatHistory();   // loads previous messages

            server.broadcast("SERVER: " + username + " joined the chat.");

            String message;

            while ((message = input.readLine()) != null) {

                if (message.equalsIgnoreCase("/quit")) {
                    break;
                } 
                
                else if (message.startsWith("/msg ")) {
                    handlePrivateMessage(message);
                } 
                
                else {
                    server.broadcast(username + ": " + message);
                }
            }

        } catch (IOException e) {
            System.out.println("Client disconnected unexpectedly.");
        } finally {
            closeConnection();
        }
    }

    // Handles username input and ensures uniqueness
    private void setupUsername() throws IOException {
        output.println("Enter username:");

        while (true) {
            username = input.readLine();

            if (username == null) {
                throw new IOException("Client disconnected early.");
            }

            username = username.trim();

            if (username.length() == 0) {
                output.println("Username cannot be blank. Try again:");
            } 
            else if (server.addUser(username, this)) {
                output.println("Welcome, " + username + "!");
                output.println("Use /msg (username) (message) for DM.");
                output.println("Use /quit to exit.");
                break;
            } 
            else {
                output.println("Username already taken. Try again:");
            }
        }
    }

    // Parses and sends private messages
    private void handlePrivateMessage(String message) {
        String[] parts = message.split(" ", 3);

        if (parts.length < 3) {
            sendMessage("SERVER: Use /msg username message");
            return;
        }

        String receiver = parts[1];
        String privateMessage = parts[2];

        server.sendPrivateMessage(username, receiver, privateMessage);
    }

        // Loads global chat history and this user's DM history
    private void sendChatHistory() {
        output.println("----- Global Chat History -----");

        try (BufferedReader reader = new BufferedReader(new FileReader("global_history.txt"))) {
            String line;

            while ((line = reader.readLine()) != null) {
                output.println(line);
            }

        } catch (IOException e) {
            output.println("No global chat history yet.");
        }

        output.println("----- Your DM History -----");

        try (BufferedReader reader = new BufferedReader(new FileReader("dm_history.txt"))) {
            String line;

            while ((line = reader.readLine()) != null) {
                if (line.contains("from " + username + " to ") || line.contains(" to " + username + ":")) {
                    output.println(line);
                }
            }

        } catch (IOException e) {
            output.println("No DM history yet.");
        }

        output.println("---------------------------");
}

    // Sends message to this specific client
    public void sendMessage(String message) {
        output.println(message);
    }

    // Handles cleanup when client disconnects
    private void closeConnection() {
        server.removeUser(username);

        try {
            if (socket != null) {
                socket.close();
            }
        } catch (IOException e) {
                System.out.println("Error closing socket.");
        }
    }
}