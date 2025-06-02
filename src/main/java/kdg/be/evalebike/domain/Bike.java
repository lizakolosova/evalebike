package kdg.be.evalebike.domain;


import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;
import java.util.Map;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name="bikes")
public class Bike {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "brand")
    private String brand;

    @Column(name = "motor_type")
    private String motorType;

    @Column(name = "description")
    private String description;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id", referencedColumnName = "id", nullable = false)
    private Customer customer;

    @Column(name = "battery_capacity")
    private Double batteryCapacity;

    @Column(name = "max_support")
    private Double maxSupport;

    @Column(name = "engine_power_max")
    private Double enginePowerMax;

    @Column(name = "engine_power_nominal")
    private Double enginePowerNominal;

    @Column(name = "engine_torque")
    private Double engineTorque;

    @Column(name="vibration_min")
    private Double vibrMin;

    @Column(name="vibration_max")
    private Double vibrMax;

    @ElementCollection
    @CollectionTable(name = "bike_inspection_results", joinColumns = @JoinColumn(name = "bike_id"))
    @MapKeyColumn(name = "inspection_type")
    @Column(name = "inspection_result")
    private Map<String, Integer> inspectionResults;

    @OneToMany(fetch = FetchType.LAZY, mappedBy = "bike", cascade = CascadeType.REMOVE, orphanRemoval = true)
    private List<BikeFunctionalCheck> checks;

    @Override
    public String toString() {
        return "BIKE: " + this.id + " , " + this.motorType + " , " + this.brand + " , " + this.description;
    }

    @OneToMany(mappedBy = "bike", fetch = FetchType.LAZY, cascade = CascadeType.REMOVE, orphanRemoval = true)
    private List<BikeTestExecution> testExecutions;
}
