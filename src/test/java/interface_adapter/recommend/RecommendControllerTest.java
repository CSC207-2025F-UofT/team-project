package interface_adapter.recommend;

import org.junit.jupiter.api.Test;
import use_case.recommend.RecommendInputData;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;

class RecommendControllerTest {

    @Test
    void executePassesSelectionsToInteractorUnchanged() {
        AtomicReference<RecommendInputData> received = new AtomicReference<>();
        RecommendController controller = new RecommendController(received::set);

        controller.execute(List.of("coffee", "hiking"), "outdoor",
                "less than 30 min", "free");

        RecommendInputData data = received.get();
        assertEquals(List.of("coffee", "hiking"), data.getInterests());
        assertEquals("outdoor", data.getActivityType());
        assertEquals("less than 30 min", data.getAvailableTime());
        assertEquals("free", data.getBudget());
    }

    @Test
    void executeCallsInteractorExactlyOnce() {
        AtomicInteger calls = new AtomicInteger();
        RecommendController controller = new RecommendController(input -> calls.incrementAndGet());

        controller.execute(List.of(), "either", "more than an hour", "more than 50 CAD");

        assertEquals(1, calls.get());
    }
}
