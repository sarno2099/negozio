package it.corsospring.chiaviComposte;

import java.io.Serializable;
import java.time.LocalDate;

import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Embeddable
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PrezziProdottoId implements Serializable {

    private Integer codiceProdotto;
    private LocalDate dataInizio;
    private LocalDate dataFine;
}// esempio classe chiave composta da tre campi appartenenti alla stessa classe.