package kdg.be.evalebike.domain;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "test_executions")
public class BikeTestExecution {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "test_type_id", referencedColumnName = "id")
    private BikeTestType testType;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bike_id", referencedColumnName = "id")
    private Bike bike;

    @OneToMany(mappedBy = "bikeTestExecution", fetch = FetchType.LAZY, cascade = CascadeType.REMOVE, orphanRemoval = true)
    private List<BikeTestResult> testResults;

    @Column(name = "executed_at")
    private LocalDateTime executedAt;

    @Column(name = "external_test_id")
    private String externalTestId;

    @Column(name = "bench_id")
    private Integer benchId;


}
