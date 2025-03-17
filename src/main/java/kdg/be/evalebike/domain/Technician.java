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
@DiscriminatorValue("TECHNICIAN") // Optional when using JOINED strategy
@PrimaryKeyJoinColumn(name = "id") // Uses the same primary key as User
public class Technician extends User {

    @Column(name = "name")
    private String name;

    @Column(name = "surname")
    private String surname;

    @Column(name = "phone_number")
    private String phoneNumber;

    @Column(name = "created_date")
    private LocalDate createdDate;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "admin_id", referencedColumnName = "id")
    private Admin admin;

    @OneToMany(mappedBy ="technician", fetch = FetchType.LAZY)
    private List<Customer> customers;

    @OneToMany(mappedBy = "technician", fetch = FetchType.LAZY)
    private List<TechnicianBench> technicianBenches;
}
