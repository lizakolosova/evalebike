package kdg.be.evalebike.domain;


import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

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

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bench_id", referencedColumnName = "id")
    private Bench bench;

    @OneToMany(mappedBy ="bike", fetch = FetchType.LAZY)
    private List<BikeTestExecution> executions;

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

    @Override
    public String toString() {
        return "BIKE: " + this.id + " , " + this.motorType + " , " + this.brand + " , " + this.description;
    }
}
