package shared;

import shared.messages.Message;
import shared.messages.MessageHandler;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.Socket;
import java.util.ArrayList;

public class IO {
    private final ConnectionInterface connection;
    private InputStream in;
    private OutputStream out;
    private boolean inOpen;
    private boolean disabled;

    public IO(Socket socket, ConnectionInterface connection) {
        this.connection = connection;
        inOpen = false;
        disabled = false;

        try {
            // An output stream is for sending data through the socket
            out = socket.getOutputStream();
        } catch (IOException e) {
            System.out.println("Error fetching socket output stream!");
            e.printStackTrace();
        }

        try {
            // An input stream is for receiving data through the socket
            in = socket.getInputStream();
        } catch (IOException e) {
            System.out.println("Error fetching socket input stream!");
            e.printStackTrace();
        }
    }

    // Loop reading messages until connection is closed or errored
    public void startReceive() {
        // This is done in a different thread to prevent blocking the ConnectionHandler
        Thread inThread = new Thread(() -> {
            inOpen = true;
            ArrayList<Integer> receivedData = new ArrayList<>();
            while (inOpen) {
                if (!disabled) {
                    // Try and receive data from the socket. Will be empty if no data available
                    // We pass in an existing ArrayList to avoid creating a new one each loop
                    // (The ArrayList is updated inside receive())
                    receive(receivedData);

                    // If you actually received data, process it
                    if (!receivedData.isEmpty()) {
                        // Turns the received data into something usable
                        Message message = MessageHandler.decode(receivedData);
                        connection.processMessage(message);
                        // We have to clear the list after we are done processing the data in it
                        receivedData.clear();
                    }
                }
            }
        });
        // Remember, always start your threads
        inThread.start();
    }

    // Reads from the InputStream to see if there is data sent from the socket
    private void receive(ArrayList<Integer> receivedData) {
        int data = -1;
        try {
            // Semicolon is the delimiter I chose. Basically, it denotes the end of a message
            while (data != ';') {
                data = in.read();
                if (data != ';') {
                    receivedData.add(data);
                }
            }
        } catch (IOException e) {
            if (inOpen) {
                System.out.println("Error in Connection's IO!");
                connection.ioClosed();
                e.printStackTrace();
            }
        }
    }

    // Sends data through the socket via the OutputStream
    public void send(Message message) {
        if (!disabled) {
            try {
                // We must first turn the data into something the OutputStream can send
                out.write(MessageHandler.encode(message));
            } catch (IOException e) {
                System.out.println("Error sending message!");
                e.printStackTrace();
            }
        }
    }

    public void disable() {
        disabled = true;
    }

    public void enable() {
        disabled = false;
    }

    // Disconnects the IO from the socket
    public void disconnect() {
        try {
            // Close all streams
            inOpen = false;
            if (in != null) {in.close();}
            if (out != null) {out.close();}
        } catch (IOException e) {
            System.out.println("Error disconnecting Client IO!");
            e.printStackTrace();
        }
    }
}