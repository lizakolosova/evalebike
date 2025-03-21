package kdg.be.evalebike.webapi.dto.bench;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class BenchDto {
    private Integer id;
    private boolean isActive;
    private String locationCity;

    public BenchDto(Integer id, boolean isActive, String locationCity) {
        this.id = id;
        this.isActive = isActive;
        this.locationCity = locationCity;
    }
}
