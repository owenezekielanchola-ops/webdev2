package com.example.tasktracker.repository;

import com.example.tasktracker.model.Vaccine;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface VaccineRepository extends JpaRepository<Vaccine, Long> {

    List<Vaccine> findAllByOrderByIdAsc();

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("UPDATE Vaccine v SET v.stockDoses = v.stockDoses - 1 WHERE v.id = :id AND v.stockDoses > 0")
    int decrementStockIfAvailable(@Param("id") Long id);
}
