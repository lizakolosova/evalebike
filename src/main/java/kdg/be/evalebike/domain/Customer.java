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
@Table(name="customers") //guys tables should be plural
public class Customer   {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "name")
    private String name;

    @Column(name = "surname")
    private String surname;

    @Column(name = "username")
    private String username;

    @Column(name = "password")
    protected String password;

    @Column(name = "phone_number")//guys column names should be in lower case
    private String phoneNumber;

    @Column(name = "email")
    private String email;

    @Column(name = "created_date")
    private LocalDate createdDate;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "technician_id", referencedColumnName = "id")
    private Technician technician;

    @OneToMany(mappedBy = "customer", fetch = FetchType.LAZY)
    private List<Bike> bikes;

    public Customer(String name, String surname, String username, String pass, String email, String phoneNumber) {
        this.name = name;
        this.username = username;
        this.surname = surname;
        this.phoneNumber = phoneNumber;
        this.email = email;
        this.createdDate = LocalDate.now();
        PasswordHandler handler = PasswordHandler.instance;
        this.password = handler.hashPassword(pass, handler.generateSalt());
    }

    @Override
    public String toString() {
        return "CUSTOMER (username=" + this.username + ", surname=" + this.surname + ", phone=" + this.phoneNumber + ")";
    }
}
