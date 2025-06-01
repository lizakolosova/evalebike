package kdg.be.evalebike.webapi.dto.bike;

import kdg.be.evalebike.domain.Bike;
import kdg.be.evalebike.domain.BikeComponentStatus;
import kdg.be.evalebike.domain.BikeFunctionalCheck;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class FunctionalCheckMapper {
    public static BikeFunctionalCheck fromDto(FunctionalCheckRequestDTO dto, Bike bike) {
        BikeFunctionalCheck check = new BikeFunctionalCheck();
        check.setBike(bike);
        check.setCheckDate(LocalDateTime.now());

        List<BikeComponentStatus> statuses = dto.componentStatuses().entrySet().stream()
                .map(entry -> {
                    BikeComponentStatus status = new BikeComponentStatus();
                    status.setCheck(check);
                    status.setComponent(entry.getKey());
                    status.setStatus(entry.getValue());
                    return status;
                })
                .collect(Collectors.toList());

        check.setComponentStatuses(statuses);
        return check;
    }
}



