package com.studenthelper.repository;

import com.studenthelper.model.Hostel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface HostelRepository extends JpaRepository<Hostel, Long> {
    List<Hostel> findByCity(String city);
    List<Hostel> findByAdminId(Long adminId);
    List<Hostel> findByCityAndStatus(String city, Hostel.HostelStatus status);
}
