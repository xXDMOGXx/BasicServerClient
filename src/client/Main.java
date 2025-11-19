package client;

import shared.messages.Message;
import shared.messages.MessageHandler;
import shared.messages.MessageType;

import java.io.IOException;
import java.net.InetAddress;
import java.net.Socket;
import java.net.UnknownHostException;
import java.util.Scanner;

public class Main {
    private static Connection connection;
    // The ip of the computer that the server is running on
    private static final String ip = "";
    // When true, will automatically use THIS computer's ip as the ip
    // Only for when client and server are on the same computer)
    private static final boolean connectToLocalIP = true;
    // The port can be any combination of 5 digits at or under 65535
    // as long as the client connects to the exact same port on its end
    // (Some ports will likely already be used on your computer)
    private static final int port = 61134;
    private static boolean shutdown;

    public static void main(String[] args) {
        shutdown = false;
        // When the file runs, just opens the connection with the specified port
        openConnection(port);
        // Allow the client to send messages to the server
        consoleInput();
    }

    private static void openConnection(int port) {
        try {
            Socket socket;
            if (connectToLocalIP) {
                socket = new Socket(getLocalIP(), port);
            } else {
                socket = new Socket(ip, port);
            }
            connection = new Connection(socket);
            System.out.println("Connected To Server");
        } catch (IOException e) {
            System.out.println("Error connecting to server!");
            System.out.println("Connection Must Be Reset");
        }
    }

    private static String getLocalIP() {
        String ip;
        try {
            String localHost = String.valueOf(InetAddress.getLocalHost());
            String[] hostSplit = localHost.split("/", 2);
            ip = hostSplit[1];
            return ip;
        } catch (UnknownHostException e) {
            System.out.println("Couldn't Determine Local IP!");
            return "";
        }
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
                        // Tests the connection. Server should respond back
                        Message message = MessageHandler.construct(MessageType.PING_SEND);
                        connection.send(message);
                        System.out.println("Ping Sent");
                    } case "reset" -> openConnection(port);
                    default -> System.out.println("Not A Valid Command!");
                }
            }
            // Always close the reader after use
            reader.close();
        });
        inThread.start();
    }

    // Shuts down the client
    private static void shutdown() {
        shutdown = true;
        if (connection != null) { connection.close(); }
    }
}
