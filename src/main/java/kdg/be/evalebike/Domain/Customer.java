package kdg.be.evalebike.Domain;


import jakarta.persistence.Entity;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;


@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
public class Customer   {
    private Integer id;
    private String surname;
    private String username;
    private String password;
    private Integer phoneNumber;
    private LocalDate createdDate;
}
