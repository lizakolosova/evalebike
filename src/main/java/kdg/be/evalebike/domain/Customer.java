package kdg.be.evalebike.domain;


import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;


@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name="customers")
@DiscriminatorValue("CUSTOMER")
@PrimaryKeyJoinColumn(name = "id")
public class Customer extends UserAccount {

    @Column(name = "name")
    private String name;

    @Column(name = "surname")
    private String surname;

    @Column(name = "phone_number")
    private String phoneNumber;

    @Column(name = "created_date")
    private LocalDate createdDate = LocalDate.now();

    @OneToMany(mappedBy ="customer", fetch = FetchType.LAZY)
    private List<CustomerTechnician> customerTechnicians;

    @OneToMany(mappedBy = "customer", fetch = FetchType.LAZY, cascade = CascadeType.REMOVE, orphanRemoval = true)
    private List<Bike> bikes;

    public void addBike(Bike b){
        if(this.bikes==null)this.bikes=new ArrayList<>();
        b.setCustomer(this);
        this.bikes.add(b);
    }

    @Override
    public String toString() {
        return "CUSTOMER (name=" + this.name + ", surname=" + this.surname + ", phone=" + this.phoneNumber + ")";
    }
}

