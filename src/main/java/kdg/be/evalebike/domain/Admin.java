package kdg.be.evalebike.domain;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.SecureRandom;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;


@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name="admin")
public class Admin {


    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @Column(name = "surname")
    private String surname;
    @Column(name = "username")
    private String username;
    @Column(name = "password")
    private String password;
    @Column(name = "phone")
    private String phoneNumber;
    @Column(name = "createdDate")
    private LocalDate createdDate;

    public static List<Admin> admins = new ArrayList<>();
    public Admin(String username, String surname, String pass, String phoneNumber){
        this.username=username;
        this.surname=surname;
        this.phoneNumber=phoneNumber;
        this.createdDate = LocalDate.now();
        PasswordHandler handler = PasswordHandler.instance;
        this.password=handler.hashPassword(pass, handler.generateSalt());
        admins.add(this);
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

    public void setId(Long id) {
        this.id = id;
    }

    public Long getId() {
        return id;
    }

    public String getPassword(){
        return this.password;
    }

    @Override
    public String toString() {
        return "ADMIN (username=" + this.username + ", surname=" + this.surname + ", phone= " + this.phoneNumber+")";
    }
}
