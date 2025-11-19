package server;

import shared.messages.Message;
import shared.messages.MessageHandler;
import shared.messages.MessageType;

import java.io.IOException;
import java.net.ServerSocket;
import java.util.Scanner;

public class Main {
    // A socket is basically a metaphorical tunnel system between two devices
    // Data travels back and forth using this tunnel system

    // A ServerSocket is like management overlooking the tunnel
    private static ServerSocket serverSocket;
    // The ConnectionHandler accepts and handles connections
    private static ConnectionHandler connectionHandler;
    // The port can be any combination of 5 digits at or under 65535
    // as long as the client connects to the exact same port on its end
    // (Some ports will likely already be used on your computer)
    private static final int port = 61134;
    private static boolean shutdown;

    public static void main(String[] args) {
        shutdown = false;
        consoleInput();
        // When the file runs, just opens the connection with the specified port
        openConnection(port);
        // Allow the server to send messages to the client
    }

    public static void openConnection(int port) {
        try {
            // Opens the connection on the supplied port
            serverSocket = new ServerSocket(port);
            System.out.println("Server Opened");
        } catch (IOException e) {
            System.out.println("Error Opening Server");
            e.printStackTrace();
        }

        // Creates a handler for incoming connections
        connectionHandler = new ConnectionHandler(serverSocket);
        // Tells the ConnectionHandler to accept incoming connections (uses a separate thread from main)
        connectionHandler.startAccepting();
    }

    // Will read input from the console.
    // Will do specific stuff if you type specific things.
    // Feel free to add your own conditions and stuff
    private static void consoleInput() {
        Thread inThread = new Thread(() -> {
            // Reading from System.in
            Scanner reader = new Scanner(System.in);
            while (!shutdown) {
                // Will block the main thread until you send something in console
                String input = reader.nextLine();
                String[] parts = input.split(" ");
                // If you type shutdown, the server will shut down
                switch (parts[0]) {
                    case "shutdown" -> shutdown();
                    case "ping" -> {
                        // Tests the connections. All clients should respond back
                        Message message = MessageHandler.construct(MessageType.PING_SEND);
                        connectionHandler.sendToAll(message);
                        System.out.println("Ping Sent");
                    } case "close" -> connectionHandler.closeConnection(Integer.parseInt(parts[1]));
                    default -> System.out.println("Not A Valid Command!");
                }
            }
            // Always close the reader after use
            reader.close();
        });
        inThread.start();
    }

    // Shuts down the server
    public static void shutdown() {
        System.out.println("Server Shutdown Started");
        shutdown = true;
        // Close the connection handler
        if (connectionHandler != null) { connectionHandler.close(); }
        // Close the server if it isn't already
        if (serverSocket!= null && !serverSocket.isClosed()) {
            System.out.println("Server Closing");
            try {
                serverSocket.close();
            } catch (IOException e) {
                System.out.println("Error closing Server!");
                e.printStackTrace();
                serverSocket = null;
            }
        }
        System.out.println("Server Closed");
    }
}