package ch.bbw.aufgabenapp;
import static org.junit.jupiter.api.Assertions.assertEquals;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class TodayListTest {
    private static final LocalDate TODAY = LocalDate.of(2026, 10, 27);
    private final TodayList todayList = new TodayList();
    @Test
    void openTaskDueToday_isShown() {
        Task task = new Task("Einkaufen", 2, TODAY, false);
        assertEquals(TodayList.Placement.SHOWN,
                todayList.placementFor(task, TODAY));
    }
    @Test
    void openTaskWithHighPriority_isPinned() {
        Task task = new Task("Prüfung lernen", 5, TODAY.plusDays(3), false);
        assertEquals(TodayList.Placement.PINNED,
                todayList.placementFor(task, TODAY));
    }

    @ParameterizedTest(name = "{0}: erledigt={1}, +{2} Tage, Prio {3} -> {4}")
    @CsvSource({
            "R1, true,  0, 4, HIDDEN",
            "R2, true,  0, 3, HIDDEN",
            "R3, true,  1, 4, HIDDEN",
            "R4, true,  1, 3, HIDDEN",
            "R5, false, 0, 4, PINNED",
            "R6, false, 0, 3, SHOWN",
            "R7, false, 1, 4, PINNED",
            "R8, false, 1, 3, HIDDEN"
    })
    void placement_followsDecisionTable(String rule, boolean done,
                                        int dueInDays, int priority, TodayList.Placement expected) {
        LocalDate dueDate = TODAY.plusDays(dueInDays);
        Task task = new Task("Testaufgabe", priority, dueDate, done);
        assertEquals(expected, todayList.placementFor(task, TODAY));
    }
}