package kdg.be.evalebike.controller.viewmodels;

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
