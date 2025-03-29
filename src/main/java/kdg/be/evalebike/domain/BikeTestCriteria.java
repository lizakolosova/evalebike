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
@Table(name = "test_criterias")
public class BikeTestCriteria {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    @Column(name = "criteria")
    private String criteria;

    @Column(name = "units")
    private String units;

    @OneToMany(mappedBy = "bikeTestCriteria", fetch = FetchType.LAZY)
    private List<BikeTestResult> testResults;

    @OneToMany(mappedBy = "bikeTestCriteria", fetch = FetchType.LAZY)
    private List<TestTypeCriteria> testTypeCriteria;
}
