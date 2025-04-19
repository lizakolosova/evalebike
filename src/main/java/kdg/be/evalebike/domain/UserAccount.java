package kdg.be.evalebike.domain;


import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
@Entity
@Table(name = "user_accounts")
@Inheritance(strategy = InheritanceType.JOINED)
public class UserAccount {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    private String email;
    private String password;

    //wont be saved in db
    @Transient
    private String Role;

    @Enumerated(EnumType.STRING)
    private UserStatus status;

    public String getRole() {
        // Default role or determine based on class name
        return this.getClass().getSimpleName().toUpperCase();
    }
}
