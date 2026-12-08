package ro.unibuc.transitmate.network;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LineStopRepository extends JpaRepository<LineStop, Long> {

    boolean existsByStop_Id(Long stopId);

    List<LineStop> findByStop_Id(Long stopId);
}
