package kdg.be.evalebike.domain;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;


@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name="admins")
public class Admin {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    @Column(name = "name")
    private String name;

    @Column(name = "surname")
    private String surname;

    @Column(name = "username")
    private String username;

    @Column(name = "password")
    private String password;

    @Column(name = "email")
    private String email;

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
    public Admin(String name, String surname, String username, String email, String phoneNumber, String pass){
        this.name=name;
        this.surname=surname;
        this.username=username;
        this.email=email;
        this.phoneNumber=phoneNumber;
        this.createdDate = LocalDate.now();
        PasswordHandler handler = PasswordHandler.instance;
        this.password=handler.hashPassword(pass, handler.generateSalt());
        admins.add(this);
    }

    @Override
    public String toString() {
        return "ADMIN (username=" + this.username + ", surname=" + this.surname + ", phone= " + this.phoneNumber+")";
    }
}
