package kdg.be.evalebike.domain;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "test_types")
public class BikeTestType {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    @Column(name = "test_name")
    private String testName;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bench_id", referencedColumnName = "id")
    private Bench bench;

    @OneToMany(mappedBy ="bikeTestType", fetch = FetchType.LAZY)
    private List<TestTypeCriteria> testTypeCriteria;
}
