package kdg.be.evalebike.service.DTO;

import java.util.ArrayList;
import java.util.List;

public class CustomerResponseDTO {

    private int id;
    private String customerName;
    private String customerSurname;
    private String customerEmail;
    private String customerPhone;
    private List<BikeResponseDTO> bikes;

    public CustomerResponseDTO(int id, String customerName, String customerSurname, String customerEmail, String customerPhone, List<BikeResponseDTO> bikes) {
        this.id = id;
        this.customerName = customerName;
        this.customerSurname = customerSurname;
        this.customerEmail = customerEmail;
        this.customerPhone = customerPhone;
        this.bikes = bikes;
    }

    public static CustomerResponseDTO nullDTO(){
        return new CustomerResponseDTO(999999, "Not Found","NULL","NULL","NULL",new ArrayList<>());
    } // bro please it's scary remove it and actually you can use record for dtos it's less code

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public String getCustomerSurname() {
        return customerSurname;
    }

    public void setCustomerSurname(String customerSurname) {
        this.customerSurname = customerSurname;
    }

    public String getCustomerEmail() {
        return customerEmail;
    }

    public void setCustomerEmail(String customerEmail) {
        this.customerEmail = customerEmail;
    }

    public String getCustomerPhone() {
        return customerPhone;
    }

    public void setCustomerPhone(String customerPhone) {
        this.customerPhone = customerPhone;
    }

    public List<BikeResponseDTO> getBikes() {
        return bikes;
    }

    public void setBikes(List<BikeResponseDTO> bikes) {
        this.bikes = bikes;
    }
}
