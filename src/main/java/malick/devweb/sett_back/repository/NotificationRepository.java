package malick.devweb.sett_back.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import malick.devweb.sett_back.entity.Notification;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {
}
