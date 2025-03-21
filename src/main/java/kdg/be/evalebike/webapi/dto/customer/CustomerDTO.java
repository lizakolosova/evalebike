package kdg.be.evalebike.webapi.dto.customer;

import kdg.be.evalebike.webapi.dto.bike.BikeResponseDTO;

import java.util.List;

public class CustomerDTO {

    private int id;
    private String customerName;
    private String customerSurname;
    private String customerEmail;
    private String customerPhone;
    private List<BikeResponseDTO> bikes;

    public CustomerDTO(int id, String customerName, String customerSurname, String customerEmail, String customerPhone, List<BikeResponseDTO> bikes) {
        this.id = id;
        this.customerName = customerName;
        this.customerSurname = customerSurname;
        this.customerEmail = customerEmail;
        this.customerPhone = customerPhone;
        this.bikes = bikes;
    }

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
