package kdg.be.evalebike.domain;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.util.List;


@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name="technicians")
@DiscriminatorValue("TECHNICIAN") // Optional when using JOINED strategy
@PrimaryKeyJoinColumn(name = "id")
public class Technician extends UserAccount {


    @Column(name = "name")
    private String name;

    @Column(name = "surname")
    private String surname;

    @Column(name = "phone_number")
    private String phoneNumber;

    @Column(name = "created_date")
    private LocalDate createdDate = LocalDate.now();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "admin_id", referencedColumnName = "id", nullable = true, foreignKey = @ForeignKey(ConstraintMode.NO_CONSTRAINT))
    private Admin admin;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "location_id", referencedColumnName = "id", foreignKey = @ForeignKey(ConstraintMode.NO_CONSTRAINT), nullable = true)
    private Location location;

    @OneToMany(mappedBy ="technician", fetch = FetchType.LAZY)
    private List<Customer> customers;

    @OneToMany(mappedBy = "technician", fetch = FetchType.LAZY)
    private List<TechnicianBench> technicianBenches;
}
