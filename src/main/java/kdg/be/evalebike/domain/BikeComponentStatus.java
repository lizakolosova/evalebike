package kdg.be.evalebike.domain;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "bike_component_statuses")
public class BikeComponentStatus {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    private BikeFunctionalCheck check;

    @Enumerated(EnumType.STRING)
    private BikeComponent component;

    @Enumerated(EnumType.STRING)
    private FunctionalStatus status;

}

