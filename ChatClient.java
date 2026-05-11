import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.event.ActionEvent;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;


public class ChatClient {

    private static final String SERVER_ADDRESS = "localhost";
    private static final int PORT = 5000;

    private Socket socket;
    private BufferedReader serverInput;
    private PrintWriter serverOutput;

    private JFrame frame;
    private JTextArea chatArea;
    private JTextField messageField;
    private JButton sendButton;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            ChatClient client = new ChatClient();
            client.start();
        });
    }

    // Starts the GUI and connects to server
    public void start() {
        createGUI();
        connectToServer();
    }

    /// Creates the window and chat layout
    private void createGUI() {
        frame = new JFrame("Java Chat Client");
        frame.setSize(500, 400);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        Color backgroundColor = new Color(30, 30, 30);
        Color textColor = new Color(230, 230, 230);
        Color inputColor = new Color(45, 45, 45);
        Color buttonColor = new Color(70, 70, 70);

        chatArea = new JTextArea();
        chatArea.setEditable(false);
        chatArea.setLineWrap(true);
        chatArea.setWrapStyleWord(true);
        chatArea.setBackground(backgroundColor);
        chatArea.setForeground(textColor);
        chatArea.setCaretColor(textColor);

        JScrollPane scrollPane = new JScrollPane(chatArea);
        scrollPane.getViewport().setBackground(backgroundColor);

        messageField = new JTextField();
        messageField.setBackground(inputColor);
        messageField.setForeground(textColor);
        messageField.setCaretColor(textColor);

        sendButton = new JButton("Send");
        sendButton.setBackground(buttonColor);
        sendButton.setForeground(textColor);
        sendButton.setFocusPainted(false);

        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setBackground(backgroundColor);
        bottomPanel.add(messageField, BorderLayout.CENTER);
        bottomPanel.add(sendButton, BorderLayout.EAST);

        frame.getContentPane().setBackground(backgroundColor);
        frame.add(scrollPane, BorderLayout.CENTER);
        frame.add(bottomPanel, BorderLayout.SOUTH);

        // Sends message when button is clicked
        sendButton.addActionListener((ActionEvent e) -> sendMessage());

        // Sends message when Enter key is pressed
        messageField.addActionListener((ActionEvent e) -> sendMessage());

        frame.setVisible(true);
    }

    // Connects client to the server
    private void connectToServer() {
        try {
            socket = new Socket(SERVER_ADDRESS, PORT);

            serverInput = new BufferedReader(
                    new InputStreamReader(socket.getInputStream()));

            serverOutput = new PrintWriter(socket.getOutputStream(), true);

            chatArea.append("Connected to server.\n");

            // Thread listens for messages from server
            Thread listener = new Thread(() -> listenForMessages());
            listener.start();

        } catch (IOException e) {
            chatArea.append("Could not connect to server.\n");
            chatArea.append("Make sure ChatServer is running first.\n");
        }
    }

    // Keeps reading messages from server
    private void listenForMessages() {
        try {
            String message;

            while ((message = serverInput.readLine()) != null) {
                chatArea.append(message + "\n");
            }

        } catch (IOException e) {
            chatArea.append("Lost connection to server.\n");
        }
    }

    // Sends text from textbox to server
    private void sendMessage() {
        String message = messageField.getText().trim();

        if (message.length() == 0) {
            return;
        }

        serverOutput.println(message);
        messageField.setText("");

        if (message.equalsIgnoreCase("/quit")) {
            closeConnection();
        }
    }

    // Closes socket when user quits
    private void closeConnection() {
        try {
            if (socket != null) {
                socket.close();
            }

            frame.dispose();

        } catch (IOException e) {
            chatArea.append("Error closing connection.\n");
        }
    }
}