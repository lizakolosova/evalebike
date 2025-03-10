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
@Table(name = "test_results")
public class BikeTestResult {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    @Column(name = "value")
    private String value;//Why String you ask?
// Because we have resultType in test_criteria,
// so it will change according to that

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "test_criteria_id", referencedColumnName = "id")
    private BikeTestCriteria bikeTestCriteria;
}