package kdg.be.evalebike.controller.DTO;

public record CustomerBikeDTO(

     String customerName,
     String customerSurname,
     String customerEmail,
     String customerPhone,
     String customerPassword,
     String bikeBrand,
     String motorType,
     String visualInspection

){}
