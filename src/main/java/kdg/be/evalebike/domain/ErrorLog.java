package kdg.be.evalebike.domain;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "error_logs") // Ensure the table name matches your database
public class ErrorLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    @Column(name = "description")
    private String description;

    @Column(name = "error_date")
    private LocalDateTime errorDate;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bench_id", referencedColumnName = "id")
    private Bench bench; // Link the error to a specific bench
}