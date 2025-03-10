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

    @Column(name = "result_type")
    private String resultType;

    @Column(name = "units")
    private String units;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "test_type_id", referencedColumnName = "id")
    private BikeTestType bikeTestType;

    @OneToMany(mappedBy = "bikeTestCriteria", fetch = FetchType.LAZY) // Always put fetch lazy guys
    private List<TestTypeCriteria> testTypeCriteria;
}
