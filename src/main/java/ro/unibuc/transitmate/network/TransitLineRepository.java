package ro.unibuc.transitmate.network;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TransitLineRepository extends JpaRepository<TransitLine, Long> {

    List<TransitLine> findAllByOrderByNumberAsc();

    boolean existsByNumberIgnoreCase(String number);

    Optional<TransitLine> findByNumberIgnoreCase(String number);
}
