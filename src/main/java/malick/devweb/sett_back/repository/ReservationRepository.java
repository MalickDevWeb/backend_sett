package malick.devweb.sett_back.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import malick.devweb.sett_back.entity.Reservation;

@Repository
public interface ReservationRepository extends JpaRepository<Reservation, java.util.UUID> {
}
