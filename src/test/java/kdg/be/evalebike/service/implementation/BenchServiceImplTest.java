package kdg.be.evalebike.service.implementation;

import kdg.be.evalebike.TestHelper;
import kdg.be.evalebike.domain.Bench;
import kdg.be.evalebike.exception.BenchAlreadyOccupiedException;
import kdg.be.evalebike.exception.NotFoundException;
import kdg.be.evalebike.repository.BenchRepository;
import kdg.be.evalebike.service.BenchService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
class BenchServiceImplTest {

    @Autowired
    private BenchService sut;

    @Autowired
    private BenchRepository benchRepository;

    @Autowired
    private TestHelper testHelper;


    @BeforeEach
    void tearDown() {
        testHelper.cleanUp();
    }

    @Test
    void shouldOccupyInactiveBench() {
        // Arrange
        Bench bench = new Bench();
        bench.setActive(false);
        bench = benchRepository.save(bench);

        // Act
        Bench occupiedBench = sut.occupyBench(bench.getId());

        // Assert
        assertTrue(occupiedBench.isActive());
        assertEquals(bench.getId(), occupiedBench.getId());
    }

    @Test
    void shouldThrowWhenBenchAlreadyOccupied() {
        // Arrange
        Bench bench = new Bench();
        bench.setActive(true);
        bench = benchRepository.save(bench);
        Bench finalBench = bench;

        // Act
        Executable act = () -> sut.occupyBench(finalBench.getId());

        // Assert
        assertThrows(BenchAlreadyOccupiedException.class, act);
    }

    @Test
    void shouldThrowWhenBenchNotFound() {
        // Arrange
        int nonExistentBenchId = 9999;

        // Act
        Executable act = () -> sut.occupyBench(nonExistentBenchId);

        // Assert
        assertThrows(NotFoundException.class, act);
    }

    @Test
    void shouldReleaseOccupiedBench() {
        // Arrange
        Bench bench = new Bench();
        bench.setActive(true);
        bench = benchRepository.save(bench);

        // Act
        boolean result = sut.releaseBench(bench.getId());

        // Assert
        assertTrue(result);
        Bench updatedBench = benchRepository.findById(bench.getId()).orElseThrow();
        assertFalse(updatedBench.isActive());
    }

    @Test
    void shouldNotReleaseInactiveBench() {
        // Arrange
        Bench bench = new Bench();
        bench.setActive(false);
        bench = benchRepository.save(bench);

        // Act
        boolean result = sut.releaseBench(bench.getId());

        // Assert
        assertFalse(result);
        Bench updatedBench = benchRepository.findById(bench.getId()).orElseThrow();
        assertFalse(updatedBench.isActive());
    }

    @Test
    void shouldThrowWhenReleasingNonExistentBench() {
        // Arrange
        int nonExistentBenchId = 9999;

        // Act
        Executable act = () -> sut.releaseBench(nonExistentBenchId);

        // Assert
        assertThrows(NotFoundException.class, act);
    }

}