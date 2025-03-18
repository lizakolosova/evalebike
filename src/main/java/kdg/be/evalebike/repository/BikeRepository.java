package kdg.be.evalebike.repository;

import kdg.be.evalebike.domain.Bike;
import kdg.be.evalebike.domain.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BikeRepository extends JpaRepository<Bike, Integer> {

    List<Bike> findByCustomer(Customer customer);

}
