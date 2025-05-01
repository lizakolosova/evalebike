package kdg.be.evalebike.domain;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name="locations")
public class Location {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;
    @Column(name = "shop_name")
    private String shopName;
    @Column(name = "address")
    private String address;
    @Column(name = "zipcode")
    private String zipcode;
    @Column(name = "city")
    private String city;

    @OneToMany(mappedBy ="location", fetch = FetchType.LAZY)
    private List<Bench> benches;

    @OneToMany(fetch = FetchType.LAZY, mappedBy = "location")
    private List<Technician> technicians;


    @OneToMany(mappedBy = "location", fetch = FetchType.LAZY)
    private List<AdminLocation> adminLocations;
}
