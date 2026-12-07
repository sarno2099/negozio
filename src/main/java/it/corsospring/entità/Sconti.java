package it.corsospring.entità;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinColumns;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.SequenceGenerator;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class Sconti {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "sconti_generator")
    @SequenceGenerator(
        name = "sconti_generator",
        sequenceName = "seq_sconti",
        allocationSize = 1
    )
    
 // NUMERIC(5,0) nel DB. Integer (non int) per gestire null;
 // Integer (non BigDecimal) perché resta più semplice da usare a differenza di BigDecimal.
 // columnDefinition evita il conflitto numeric/integer nella validazione Hibernate.
    //con columnDefinition diciamo a Hibernate di non preoccuparsi anche se abbiamo Integer
    @Column(name = "codice_sconto", columnDefinition = "numeric(5,0)")
    private Integer codiceSconto;

    @ManyToOne(optional = true)
    @JoinColumns({
        @JoinColumn(name = "codice_carta", referencedColumnName = "codice_carta")
        })
    private CartaFedelta cartaFedelta;

    @Column(name = "data_inizio")
    private LocalDate dataInizio;

    @Column(name = "data_fine")
    private LocalDate dataFine;
    
    //BigDecimal viene accettato come tipo numeric da Hibernate quando va a fare la mappatura.
    @Column(name = "sconto")
    private BigDecimal sconto;
}