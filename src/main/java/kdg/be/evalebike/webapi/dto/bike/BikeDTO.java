package kdg.be.evalebike.webapi.dto.bike;

import kdg.be.evalebike.domain.Customer;
import kdg.be.evalebike.domain.Bench;

public class BikeDTO {

    private Integer id;
    private String brand;
    private String motorType;
    private String description;
    private Customer customer;

    public BikeDTO(Integer id, String brand, String motorType, String description, Customer customer) {
        this.id = id;
        this.brand = brand;
        this.motorType = motorType;
        this.description = description;
        this.customer = customer;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getBrand() {
        return brand;
    }

    public void setBrand(String brand) {
        this.brand = brand;
    }

    public String getMotorType() {
        return motorType;
    }

    public void setMotorType(String motorType) {
        this.motorType = motorType;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Customer getCustomer() {
        return customer;
    }

    public void setCustomer(Customer customer) {
        this.customer = customer;
    }

}
