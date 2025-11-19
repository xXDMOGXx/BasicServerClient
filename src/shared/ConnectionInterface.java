package shared;

import shared.messages.Message;

public interface ConnectionInterface {
    // This will pass a message to the IO to be sent across the socket
    void send(Message message);
    // When IO receives a valid message, decide what to do with it
    void processMessage(Message message);
    // Called whenever the IO is forced to close itself and must notify the connection
    void ioClosed();
    // Closes the connection
    void close();
}
