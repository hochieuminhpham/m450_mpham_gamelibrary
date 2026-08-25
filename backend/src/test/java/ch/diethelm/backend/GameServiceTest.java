package ch.diethelm.backend;

import ch.diethelm.backend.model.Game;
import ch.diethelm.backend.repository.GameRepository;
import ch.diethelm.backend.service.GameService;
import org.glassfish.jaxb.core.v2.model.core.ID;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.Arrays;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

import static org.mockito.Mockito.*;

@SpringBootTest
@ExtendWith(MockitoExtension.class)
class GameServiceTest {

    @Mock
    private GameRepository gameRepository;

    @InjectMocks
    private GameService gameService;

    private Game sampleGame;

    @BeforeEach
    void setUp() {
        sampleGame = new Game();
        sampleGame.setTitle("Test Title");
        sampleGame.setDescription("Test Description");
        sampleGame.setImageUrl("http://example.com/image.png");
    }

    @Test
    void getAllGames_ReturnsListFromRepository() {
        List<Game> expectedGames = Arrays.asList(sampleGame, new Game());
        when(gameRepository.findAll()).thenReturn(expectedGames);

        List<Game> actualGames = gameService.getAllGames();

        Assertions.assertEquals(2, actualGames.size());
        verify(gameRepository, times(1)).findAll();
    }

    @Test
    void getGameById_ExistingId_ReturnsGame() {

        Long id = new Long(1);

        when(gameRepository.findById(id)).thenReturn(Optional.of(sampleGame));

        Game result = gameService.getGameById(id);

        Assertions.assertNotNull(result);
        Assertions.assertEquals("Test Title", result.getTitle());
        verify(gameRepository, times(1)).findById(1L);
    }

    @Test
    void getGameById_NonExistingId_ThrowsException() {

        Long id = new Long(99);

        when(gameRepository.findById(id)).thenReturn(Optional.empty());

        Assertions.assertThrows(NoSuchElementException.class, () -> gameService.getGameById(99L));
        verify(gameRepository, times(1)).findById(id);
    }

    @Test
    void createGame_CallsSaveAndReturnsSavedGame() {
        when(gameRepository.save(any(Game.class))).thenReturn(sampleGame);

        Game result = gameService.createGame(sampleGame);

        Assertions.assertNotNull(result);
        Assertions.assertEquals("Test Title", result.getTitle());
        verify(gameRepository, times(1)).save(sampleGame);
    }



}
