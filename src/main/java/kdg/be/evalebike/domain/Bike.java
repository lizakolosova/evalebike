package kdg.be.evalebike.domain;


import jakarta.persistence.Entity;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Entity
public class Bike {
    private Long id;
    private String bikeBrand;
    private String bikeDescription;

}
