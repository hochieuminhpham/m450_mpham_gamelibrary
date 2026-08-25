package ch.diethelm.backend;

import ch.diethelm.backend.model.Game;
import ch.diethelm.backend.repository.GameRepository;
import ch.diethelm.backend.service.GameService;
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



}
