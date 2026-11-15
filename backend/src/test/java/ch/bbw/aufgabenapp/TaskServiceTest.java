package ch.bbw.aufgabenapp;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

import static ch.bbw.aufgabenapp.TaskBuilder.TODAY;
import static ch.bbw.aufgabenapp.TaskBuilder.aTask;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TaskServiceTest {

    private static final Clock CLOCK = Clock.fixed(
            TODAY.atTime(12, 0).atZone(ZoneId.of("Europe/Zurich")).toInstant(),
            ZoneId.of("Europe/Zurich"));

    @Mock TaskRepository repository;
    @Mock NotificationSender sender;
    @Spy Clock clock = CLOCK;

    @InjectMocks TaskService service;

    @Test
    void create_validTask_returnsIdFromRepository() {
        Task task = aTask().build();
        when(repository.save(task)).thenReturn(42L);
        long id = service.create(task);
        assertEquals(42L, id);
        verify(repository).save(task);
    }

    @Test
    void remindDue_nothingDue_sendsNothing() {
        when(repository.findDueOn(TODAY)).thenReturn(List.of());
        assertEquals(0, service.remindDue("andrea@example.org"));
        verifyNoInteractions(sender);
    }

    @Test
    void complete_unknownId_throwsAndNothingUpdated() {
        when(repository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(NoSuchElementException.class, () -> service.complete(99L));
        verify(repository, never()).update(anyLong(), any());
    }

    @Test
    void complete_alreadyDone_throwsAndNothingUpdated() {
        Task doneTask = aTask().done(true).build();
        when(repository.findById(5L)).thenReturn(Optional.of(doneTask));
        assertThrows(IllegalStateException.class, () -> service.complete(5L));
        verify(repository, never()).update(anyLong(), any());
    }

    @Test
    void remindDue_databaseDown_throwsAndSendsNothing() {
        when(repository.findDueOn(any(LocalDate.class))).thenThrow(new IllegalStateException("Datenbank nicht erreichbar"));
        assertThrows(IllegalStateException.class, () -> service.remindDue("andrea@example.org"));
        verifyNoInteractions(sender);
    }

    @Test
    void complete_openTask_savesCopyMarkedAsDone() {
        Task openTask = aTask().withTitle("Altpapier").withPriority(2).done(false).build();
        when(repository.findById(7L)).thenReturn(Optional.of(openTask));

        service.complete(7L);

        ArgumentCaptor<Task> captor = ArgumentCaptor.forClass(Task.class);
        verify(repository).update(eq(7L), captor.capture());
        Task saved = captor.getValue();
        assertEquals(true, saved.done());
        assertEquals("Altpapier", saved.title());
        assertEquals(2, saved.priority());
    }

    @Test
    void remindDue_messageContainsTitle() {
        Task dueTask = aTask().withTitle("Steuern").done(false).build();
        when(repository.findDueOn(TODAY)).thenReturn(List.of(dueTask));

        service.remindDue("andrea@example.org");

        ArgumentCaptor<String> captor = ArgumentCaptor.forClass(String.class);
        verify(sender).send(eq("andrea@example.org"), captor.capture());
        assertEquals("Erinnerung: «Steuern» ist heute fällig", captor.getValue());
    }

    @Test
    void remindDue_sendsOneMessagePerOpenTask() {
        Task open1 = aTask().done(false).build();
        Task done1 = aTask().done(true).build();
        Task open2 = aTask().done(false).build();

        when(repository.findDueOn(TODAY)).thenReturn(List.of(open1, done1, open2));

        int sentCount = service.remindDue("andrea@example.org");

        assertEquals(2, sentCount);
        verify(sender, times(2)).send(eq("andrea@example.org"), any());
    }

    @ParameterizedTest(name = "Ungültige Aufgabe: Titel=''{0}'', Prio={1}, Offset={2}")
    @CsvSource({
            "'', 3, 1",
            "'Normal', 0, 1",
            "'Normal', 6, 1",
            "'Normal', 3, -1"
    })
    void create_invalidTask_isRejectedAndNothingSaved(String title, int priority, int daysOffset) {
        LocalDate dueDate = TODAY.plusDays(daysOffset);
        Task invalidTask = new Task(title, priority, dueDate, false);

        assertThrows(IllegalArgumentException.class, () -> service.create(invalidTask));
        verifyNoInteractions(repository, sender);
    }
}