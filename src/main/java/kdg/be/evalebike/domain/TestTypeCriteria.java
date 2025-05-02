package kdg.be.evalebike.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
@Table(name = "test_type_criterias", uniqueConstraints = {@UniqueConstraint(columnNames = {"test_type_id", "test_criteria_id"})})
public class TestTypeCriteria {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "test_type_id", referencedColumnName = "id")
    private BikeTestType bikeTestType;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "test_criteria_id", referencedColumnName = "id")
    private BikeTestCriteria bikeTestCriteria;
}
