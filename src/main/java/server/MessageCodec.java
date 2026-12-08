package server;

public class MessageCodec {

    public static String encodeMessage(Message message) {
        if (message.getPayload().isEmpty()) {
            return message.getType().name();
        } else {
            return message.getType().name() + " " + message.getPayload();
        }
    }

    public static Message decodeMessage(String line) {
        int space = line.indexOf(" ");

        if (space == -1) {
            return new Message(MessageType.valueOf(line), "");
        } else {
            return new Message(MessageType.valueOf(line.substring(0, space)), line.substring(space+1));
        }
    }
}
