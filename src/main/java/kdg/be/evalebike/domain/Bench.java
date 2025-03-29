package kdg.be.evalebike.domain;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;
import java.util.Set;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "benches")
public class Bench {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    @Column(name = "is_active")
    private boolean isActive;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "location_id", referencedColumnName = "id")
    private Location location;

    @OneToMany(mappedBy = "bench", fetch = FetchType.LAZY)
    private Set<Bike> bikes;

    //org.hibernate.loader.MultipleBagFetchException: cannot simultaneously fetch multiple bags: [kdg.be.evalebike.domain.Bench.bikeTestTypes, kdg.be.evalebike.domain.Bench.bikes], List->Set

    @OneToMany(mappedBy = "bench", fetch = FetchType.LAZY)
    private Set<BikeTestType> bikeTestTypes;

    @OneToMany(mappedBy = "bench", fetch = FetchType.LAZY)
    private List<TechnicianBench> technicianBenches;
}
