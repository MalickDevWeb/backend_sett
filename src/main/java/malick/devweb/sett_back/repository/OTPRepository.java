package malick.devweb.sett_back.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import malick.devweb.sett_back.entity.OTP;
import java.util.Optional;

@Repository
public interface OTPRepository extends JpaRepository<OTP, Long> {
  Optional<OTP> findByNumeroTelephoneAndCode(String numeroTelephone, String code);

  Optional<OTP> findByNumeroTelephoneAndEstUtilise(String numeroTelephone, Boolean estUtilise);
}
