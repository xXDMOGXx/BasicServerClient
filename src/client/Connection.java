package client;

import shared.ConnectionInterface;
import shared.IO;
import shared.messages.Message;
import shared.messages.MessageHandler;
import shared.messages.MessageType;

import java.net.Socket;

public class Connection implements ConnectionInterface {
    private final IO io;
    private boolean connected;

    // Initializes parameters
    public Connection(Socket socket) {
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

    // Well I mean, we want to actually do stuff when we receive messages, right?
    @Override
    public void processMessage(Message message) {
        // A null message type means we won't know what to do with it, so ignore it
        if (message.type != null) {
            switch (message.type) {
                case DISCONNECT -> {
                    System.out.println("Server Forced Disconnection");
                    // Just shutdown whenever the server disconnects the client
                    io.disable();
                    close();
                } case PING_SEND -> {
                    // Creates a message with just a type
                    Message response = MessageHandler.construct(MessageType.PING_RESPONSE);
                    // Sends the message across the socket
                    send(response);
                    System.out.println("Returning Server Ping");
                } case PING_RESPONSE -> System.out.println("Server Ping Returned");
                // If there isn't a case for the message type, just print the message to console
                default -> System.out.println(message);
            }
        }
    }

    public void ioClosed() {
        close();
    }

    // Closes the connection
    @Override
    public void close() {
        Message shutdownMessage = MessageHandler.construct(MessageType.DISCONNECT);
        send(shutdownMessage);
        connected = false;
        io.disconnect();
        System.out.println("Connection Closed");
        System.out.println("Connection Must Be Reset");
    }
}
