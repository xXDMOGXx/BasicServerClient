package server;

import shared.ConnectionInterface;
import shared.IO;
import shared.messages.Message;
import shared.messages.MessageHandler;
import shared.messages.MessageType;

import java.net.Socket;

// An individual connection to a client. Handles all of its interaction with the server
public class Connection implements ConnectionInterface {
    private final ConnectionHandler connectionHandler;
    private final int id;
    private final IO io;
    private boolean connected;

    // Initializes parameters
    public Connection(Socket socket, ConnectionHandler connectionHandler, int id) {
        this.connectionHandler = connectionHandler;
        this.id = id;
        // Each connection needs an IO (input/output)
        io = new IO(socket, this);
        io.startReceive();
        connected = true;
    }

    // This will pass a message to the IO to be sent across the socket
    @Override
    public void send(Message message) {
        if (connected) { io.send(message); }
    }

    // When IO receives a valid message, decide what to do with it
    @Override
    public void processMessage(Message message) {
        // A null message type means we won't know what to do with it, so ignore it
        if (message.type != null) {
            switch (message.type) {
                case DISCONNECT -> {
                    System.out.println("Client " + id + " Disconnected");
                    connectionHandler.closeConnection(id);
                } case PING_SEND -> {
                    // Creates a message with just a type
                    Message response = MessageHandler.construct(MessageType.PING_RESPONSE);
                    // Sends the message across the socket
                    send(response);
                    System.out.println("Returning Ping To Connection " + id);
                } case PING_RESPONSE -> System.out.println("Connection " + id + " Returned Ping");
                // If there isn't a case for the message type, just print the message to console
                default -> System.out.println(message);
            }
        }
    }

    public int getId() {
        return id;
    }

    public void ioClosed() {
        connectionHandler.closeConnection(id);
    }

    // Closes the connection
    @Override
    public void close() {
        Message shutdownMessage = MessageHandler.construct(MessageType.DISCONNECT);
        send(shutdownMessage);
        connected = false;
        io.disconnect();
        System.out.println("Connection " + id + " Closed");
    }
}
