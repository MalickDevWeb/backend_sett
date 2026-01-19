package malick.devweb.sett_back.dto.reponses;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ReponseMethodePaiement {

    private String code;
    private String nom;
    private BigDecimal frais;
    private BigDecimal montantMin;
    private BigDecimal montantMax;
    private String delaiConfirmation;
    private Boolean actif;
    private String description;
    private String instructions;
}
