package kdg.be.evalebike.repository;

import kdg.be.evalebike.domain.BikeTestExecution;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BikeTestExecutionRepository extends JpaRepository<BikeTestExecution, Integer> {

    @Query("SELECT bte FROM BikeTestExecution bte " +
            "JOIN FETCH bte.testType " +
            "JOIN FETCH bte.testResults " +
            "WHERE bte.id = :id")
    BikeTestExecution findByIdWithDetails(@Param("id") Integer id);
    @Query("SELECT bte FROM BikeTestExecution bte " +
            "JOIN FETCH bte.testType " +
            "JOIN FETCH bte.testResults")
    List<BikeTestExecution> findExecutions();

    @Query("SELECT te FROM BikeTestExecution te " +
            "JOIN FETCH te.bike b " +
            "JOIN FETCH b.customer c " +
            "WHERE te.id = :id")
    BikeTestExecution findByIdWithBikeAndCustomer(@Param("id") Integer id);

    @Query("SELECT te FROM BikeTestExecution te " +
            "JOIN FETCH te.bike b " +
            "JOIN FETCH b.customer c")
    List<BikeTestExecution> findAllWithBikeAndCustomer();

    @Query("SELECT bte FROM BikeTestExecution bte " +
            "JOIN FETCH bte.testType tt " +
            "JOIN FETCH bte.bike b " +
            "WHERE b.id = :bikeId")
    List<BikeTestExecution> findByBikeIdWithTestType(@Param("bikeId") Integer bikeId);

    @Query("""
           SELECT bte
           FROM BikeTestExecution bte
           LEFT JOIN FETCH bte.testType
           LEFT JOIN FETCH bte.testResults tr
           LEFT JOIN FETCH tr.bikeTestCriteria
            WHERE bte.id = :id
           ORDER BY tr.timestamp
           """)
    BikeTestExecution findByIdWithTestResults(@Param("id") Integer id);

    BikeTestExecution findFirstByBike_Customer_Technician_IdOrderByExecutedAtDesc(int technicianId);

}
