package server;

import shared.messages.Message;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.HashMap;
import java.util.Random;

public class ConnectionHandler {
    // A ServerSocket is like management overlooking a tunnel system
    private final ServerSocket serverSocket;
    // Maps all the connections with their ids
    private final HashMap<Integer, Connection> connections;
    // For generating random Ids
    private final Random random;
    private final int maxConnections = 10000;

    private boolean accepting;

    // Initializes parameters
    public ConnectionHandler(ServerSocket serverSocket) {
        this.serverSocket = serverSocket;
        connections = new HashMap<>();
        random = new Random();
        accepting = false;
    }

    // Loops accepting connections
    public void startAccepting() {
        accepting = true;
        System.out.println("Accepting Connections");
        while (accepting) {
            try {
                // Will block the thread until something tries to connect
                Socket newSocket = serverSocket.accept();
                // After something connects, save its socket
                addConnection(newSocket);
            } catch (IOException e) {
                // The socket tends to error whenever it's
                // closed since serverSocket.accept() is interrupted
                System.out.println("ConnectionHandler Socket Closed");
            }
        }
    }

    // Pretty simple. Just makes the ConnectionHandler stop accepting new connections
    // (This will also prevent a reconnection if a client disconnects)
    public void stopAccepting() {
        accepting = false;
    }

    // When a connection tries to join, this handles setting it up
    public void addConnection(Socket newSocket) {
        int id = random.nextInt(1, maxConnections+1);
        Connection newConnection = new Connection(newSocket, this, id);
        connections.put(id, newConnection);
        System.out.println("Connection " + id + " Accepted");
    }

    // Closes a specific connection
    public void closeConnection(int id) {
        Connection connection = connections.get(id);
        if (connection != null) {
            connection.close();
        }
        connections.remove(id);
    }

    // This will pass a message to the connection to be sent to a specific client
    public void sendToConnection(Message message, int id) {
        Connection connection = connections.get(id);
        if (connection != null) {
            connection.send(message);
        }
    }

    // This will pass a message to all connections to be sent to EVERY client
    public void sendToAll(Message message) {
        for (Connection connection : connections.values()) {
            connection.send(message);
        }
    }

    // Closes the ConnectionHandler.
    // Should only really be done if the server is closing
    public void close() {
        // Close all streams, remove references, then close the socket
        System.out.println("ConnectionHandler Closing");
        stopAccepting();
        for (Connection connection : connections.values()) {
            connection.close();
        }
        System.out.println("ConnectionHandler Successfully Closed");
    }
}
