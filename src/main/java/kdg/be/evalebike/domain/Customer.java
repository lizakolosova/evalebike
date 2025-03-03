package kdg.be.evalebike.domain;


import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.cglib.core.Local;

import java.time.LocalDate;


@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name="customer")
public class Customer   {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "surname")
    private String surname;

    @Column(name = "username")
    private String username;

    @Column(name = "password")
    protected String password;

    @Column(name = "phone")
    private String phoneNumber;

    @Column(name = "createdDate")
    private LocalDate createdDate;

    public Customer(String username, String surname, String pass, String phoneNumber) {
        this.username = username;
        this.surname = surname;
        this.phoneNumber = phoneNumber;
        this.createdDate = LocalDate.now();
        PasswordHandler handler = PasswordHandler.instance;
        this.password = handler.hashPassword(pass, handler.generateSalt());
    }

    public String getPassword(){
        return this.password;
    }

    public LocalDate getCreationDate(){
        return this.createdDate;
    }

    public int getID(){
        return this.id;
    }

    public String getPhoneNumber(){
        return this.phoneNumber;
    }

    public String getUsername(){
        return this.username;
    }

    public String getSurname(){
        return this.surname;
    }

    @Override
    public String toString() {
        return "CUSTOMER (username=" + this.username + ", surname=" + this.surname + ", phone=" + this.phoneNumber + ")";
    }


}
