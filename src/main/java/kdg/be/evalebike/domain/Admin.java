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
public class Admin extends User{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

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

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "super_admin_id", referencedColumnName = "id")
    private SuperAdmin superAdmin;

    @OneToMany(mappedBy = "admin", fetch = FetchType.LAZY)
    private List<AdminLocation> adminLocations;

    public static List<Admin> admins = new ArrayList<>();
}
