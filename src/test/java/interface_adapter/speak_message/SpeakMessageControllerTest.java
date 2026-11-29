package interface_adapter.speak_message;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SpeakMessageControllerTest {

    @Test
    void speakRunsTheUseCaseOnTheWorkerNotTheCallingThread() {
        int[] calls = {0};
        List<Runnable> queued = new ArrayList<>();
        SpeakMessageController controller =
                new SpeakMessageController(() -> calls[0]++, queued::add);

        controller.speak();

        assertEquals(0, calls[0]);
        assertEquals(1, queued.size());

        queued.get(0).run();

        assertEquals(1, calls[0]);
    }
}