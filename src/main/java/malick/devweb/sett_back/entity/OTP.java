package malick.devweb.sett_back.entity;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "otps")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class OTP {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "numero_telephone", nullable = false, length = 15)
    private String numeroTelephone;

    @Column(name = "email", length = 100)
    private String email;

    @Column(name = "code", nullable = false, length = 6)
    private String code;

    @Column(name = "type_otp", nullable = false, length = 20)
    private String typeOtp; // AUTHENTIFICATION, RESET_PASSWORD, VERIFICATION

    @Column(name = "date_expiration", nullable = false)
    private LocalDateTime dateExpiration;

    @Column(name = "est_utilise", nullable = false)
    private Boolean estUtilise = false;

    @Column(name = "date_creation", nullable = false, updatable = false)
    private LocalDateTime dateCreation;

    @Column(name = "nombre_tentatives", nullable = false)
    private Integer nombreTentatives = 0;

    @Column(name = "est_bloque", nullable = false)
    private Boolean estBloque = false;

    @Column(name = "date_blocage")
    private LocalDateTime dateBlocage;

    @Column(name = "metadata", length = 1000)
    private String metadata; // Informations supplémentaires

    // ============================
    // Hooks JPA pour création et mise à jour
    // ============================
    @PrePersist
    protected void onCreate() {
        dateCreation = LocalDateTime.now();
        if (dateExpiration == null) {
            dateExpiration = LocalDateTime.now().plusMinutes(5);
        }
        if (estUtilise == null) estUtilise = false;
        if (estBloque == null) estBloque = false;
        if (nombreTentatives == null) nombreTentatives = 0;
    }

    // ============================
    // Constructeur personnalisé pour prod
    // ============================
    public OTP(String numeroTelephone, String code, String typeOtp, String email, String metadata) {
        this.numeroTelephone = numeroTelephone;
        this.code = code;
        this.typeOtp = typeOtp;
        this.email = email;
        this.metadata = metadata;
        this.dateExpiration = LocalDateTime.now().plusMinutes(5);
        this.estUtilise = false;
        this.estBloque = false;
        this.nombreTentatives = 0;
    }

    public OTP(String numeroTelephone, String code, String typeOtp) {
        this(numeroTelephone, code, typeOtp, null, null);
    }

    // ============================
    // Méthodes métier
    // ============================
    public boolean estValide() {
        return Boolean.FALSE.equals(estUtilise)
                && Boolean.FALSE.equals(estBloque)
                && LocalDateTime.now().isBefore(dateExpiration);
    }

    public void incrementerTentatives() {
        if (estBloque) return;
        this.nombreTentatives++;
        if (this.nombreTentatives >= 3) {
            this.estBloque = true;
            this.dateBlocage = LocalDateTime.now();
        }
    }

    public void marquerCommeUtilise() {
        this.estUtilise = true;
    }
}
