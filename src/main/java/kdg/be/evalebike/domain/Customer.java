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
@Table(name="customers") //guys tables should be plural
@DiscriminatorValue("CUSTOMER") // Optional when using JOINED strategy
@PrimaryKeyJoinColumn(name = "id")
public class Customer extends UserAccount {

    @Column(name = "name")
    private String name;

    @Column(name = "surname")
    private String surname;

    @Column(name = "phone_number")//guys column names should be in lower case
    private String phoneNumber;

    @Column(name = "created_date")
    private LocalDate createdDate = LocalDate.now();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "technician_id", referencedColumnName = "id",foreignKey = @ForeignKey(ConstraintMode.NO_CONSTRAINT))
    private Technician technician;

    @OneToMany(mappedBy = "customer", fetch = FetchType.LAZY)
    private List<Bike> bikes;

    public void addBike(Bike b){
        if(this.bikes==null)this.bikes=new ArrayList<>();
        b.setCustomer(this);
        this.bikes.add(b);
    }

    public Bike getLastBike(){
        if(this.bikes == null || this.bikes.isEmpty())return null;
        return this.bikes.get(bikes.toArray().length - 1);
    }

    @Override
    public String toString() {
        return "CUSTOMER (name=" + this.name + ", surname=" + this.surname + ", phone=" + this.phoneNumber + ")";
    }
}

