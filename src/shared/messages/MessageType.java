package shared.messages;

// These are the types of messages that can be sent between the client and server.
// The client and server must have synced MessageTypes in the exact same order as each other
public enum MessageType {
    DISCONNECT,
    PING_SEND,
    PING_RESPONSE;

    // Unlike c++, Java doesn't store enumerators as ascending
    // integers starting from zero. Thus, we have to do crap like this
    public static MessageType fromInt(int x) {
        return switch (x) {
            case 0 -> DISCONNECT;
            case 1 -> PING_SEND;
            case 2 -> PING_RESPONSE;
            default -> null;
        };
    }
}
