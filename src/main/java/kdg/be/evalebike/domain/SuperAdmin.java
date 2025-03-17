package kdg.be.evalebike.domain;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;


@Getter
@Setter
@Entity
@Table(name="super_admins")
@DiscriminatorValue("SUPERADMIN") // Optional when using JOINED strategy
@PrimaryKeyJoinColumn(name = "id") // Uses the same primary key as User
public class SuperAdmin extends User {
}
