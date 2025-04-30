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


    @Override
    public String toString() {
        return "BIKE: " + this.id + " , " + this.motorType + " , " + this.brand + " , " + this.description;
    }
}
