package it.corsospring.entità;

import java.io.Serializable;
import java.time.LocalDate;

import jakarta.persistence.Embeddable;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Embeddable
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PrezziProdottoId implements Serializable {

    private Integer codiceProdotto;
    private LocalDate dataInizio;
    private LocalDate dataFine;
}