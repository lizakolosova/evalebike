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
@Table(name = "error_logs")
public class ErrorLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false)
    private String description;

    @Column(name = "error_date", nullable = false)
    private LocalDateTime errorDate;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bench_id")
    private Bench bench;

    @Column(nullable = false)
    private String severity = "MEDIUM"; // CRITICAL, HIGH, MEDIUM, LOW

    @Column(nullable = false)
    private String status = "NEW"; // NEW, IN_PROGRESS, RESOLVED

    @Column(length = 1000)
    private String details;

    @Column(name = "resolution_notes", length = 1000)
    private String resolutionNotes;

    // Add these helper methods
    public boolean isResolved() {
        return "RESOLVED".equals(status);
    }

}