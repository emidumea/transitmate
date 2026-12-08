package ro.unibuc.transitmate.network;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface StopRepository extends JpaRepository<Stop, Long> {

    List<Stop> findAllByOrderByNameAsc();

    boolean existsByNameIgnoreCase(String name);

    Optional<Stop> findByNameIgnoreCase(String name);
}
