package kdg.be.evalebike.domain;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;


@Getter
@Setter
@NoArgsConstructor
@Entity
@ToString
@AllArgsConstructor
@Table(name="admins")
@DiscriminatorValue("ADMIN") // Optional when using JOINED strategy
@PrimaryKeyJoinColumn(name = "id") // Uses the same primary key as User
public class Admin extends UserAccount {


    @Column(name = "name")
    private String name;

    @Column(name = "surname")
    private String surname;

    @Column(name = "phone_number")
    private String phoneNumber;

    @Column(name = "created_date")
    private LocalDate createdDate;

    @OneToMany(mappedBy = "admin",  fetch = FetchType.LAZY)
    private List<Technician> technicians;


    @OneToMany(mappedBy = "admin", fetch = FetchType.LAZY)
    private List<AdminLocation> adminLocations;

    public static List<Admin> admins = new ArrayList<>();
}
