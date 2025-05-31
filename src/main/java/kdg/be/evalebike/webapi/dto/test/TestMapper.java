package kdg.be.evalebike.webapi.dto.test;

import kdg.be.evalebike.domain.Bike;
import kdg.be.evalebike.repository.BikeRepository;
import org.springframework.stereotype.Component;

import java.util.NoSuchElementException;

@Component
public class TestMapper {

    private final BikeRepository bikeRepository;

    public TestMapper(BikeRepository bikeRepository) {
        this.bikeRepository = bikeRepository;
    }

    public TestRequestDTO toDTO(MinimalTestRequestDTO dto) {
        Bike bike = bikeRepository.findById(dto.bikeId())
                .orElseThrow(() -> new NoSuchElementException("Bike not found with ID: " + dto.bikeId()));

        TestRequestDTO result = new TestRequestDTO();
        result.setBenchId(dto.benchId());
        result.setBikeId(dto.bikeId());
        result.setTestType(dto.testType());
        result.setBatteryCapacity(bike.getBatteryCapacity());
        result.setEngineTorque(bike.getEngineTorque());
        result.setMaxSupport(bike.getMaxSupport());
        result.setEnginePowerMax(bike.getEnginePowerMax());
        result.setEnginePowerNominal(bike.getEnginePowerNominal());
        return result;
    }
}

