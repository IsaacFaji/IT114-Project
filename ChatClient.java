import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

public class ChatClient {

    private static final String SERVER_ADDRESS = "localhost";
    private static final int PORT = 5000;

    public static void main(String[] args) {
        try (
            // Connects to server
            Socket socket = new Socket(SERVER_ADDRESS, PORT);

            BufferedReader serverInput = new BufferedReader(
                    new InputStreamReader(socket.getInputStream()));

            PrintWriter serverOutput = new PrintWriter(
                    socket.getOutputStream(), true);

            BufferedReader keyboard = new BufferedReader(
                    new InputStreamReader(System.in))
        ) {
            System.out.println("Connected to server.");

            // Thread that listens for messages from server
            Thread listener = new Thread(() -> {
                try {
                    String message;

                    while ((message = serverInput.readLine()) != null) {
                        System.out.println(message);
                    }

                } catch (IOException e) {
                    System.out.println("Lost connection to server.");
                }
            });

            listener.start();

            // Reads user input and sends to server
            String userInput;

            while ((userInput = keyboard.readLine()) != null) {
                serverOutput.println(userInput);

                if (userInput.equalsIgnoreCase("/quit")) {
                    break;
                }
            }

        } catch (IOException e) {
            System.out.println("Client error: " + e.getMessage());
        }
    }
}