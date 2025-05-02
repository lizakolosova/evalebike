package kdg.be.evalebike.controller.viewmodel;

import java.time.LocalDate;

public record TechnicianViewModel(
         Integer id,
         String name,
         String surname,
         String username,
         Integer phoneNumber,
         String email,
         LocalDate createdDate,
         Integer numberOfCustomers,
         Integer numberOfTechnicianBenches
) {

}
