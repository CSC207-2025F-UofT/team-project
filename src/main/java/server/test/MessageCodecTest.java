package server.test;

import org.junit.jupiter.api.Test;
import server.Message;
import server.MessageCodec;
import server.MessageType;

import static org.junit.jupiter.api.Assertions.*;

public class MessageCodecTest {

    @Test
    void messageEncodeAndDecodeForEmptyPayload() {
        Message original = new Message(MessageType.MATCH_FOUND, "");
        Message result = MessageCodec.decodeMessage(MessageCodec.encodeMessage(original));

        assertEquals(original.getType(), result.getType(), "New message has same type");
        assertEquals(original.getPayload(), result.getPayload(), "New message has same payload");
    }

    @Test
    void messageEncodeAndDecodeForNonemptyPayload() {
        Message original = new Message(MessageType.MATCH_FOUND, "yo what's up");
        Message result = MessageCodec.decodeMessage(MessageCodec.encodeMessage(original));

        assertEquals(original.getType(), result.getType(), "New message has same type");
        assertEquals(original.getPayload(), result.getPayload(), "New message has same payload");
    }
}

