package kdg.be.evalebike.domain;


import jakarta.persistence.Entity;
import jakarta.persistence.Id;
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

    @Id
    private Integer id;
    //etc etc
    private String surname;
    private String username;
    private String password;
    private Integer phoneNumber;
    private LocalDate createdDate;
}
