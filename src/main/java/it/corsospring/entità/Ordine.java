package it.corsospring.entità;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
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
public class Ordine {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "ordine_generator")
    @SequenceGenerator(
        name = "ordine_generator", // Nome del generatore JPA
        sequenceName = "seq_ordine", // Nome della sequenza nel DB
        allocationSize = 1 // Hibernate richiede un identificativo alla volta
    )
    @Column(name = "codice_ordine", columnDefinition = "numeric(5,0)")
    private Integer codiceOrdine;

    @ManyToOne
    @JoinColumn(name = "codice_cliente", columnDefinition = "numeric(5,0)")
    private Cliente cliente;

    @Column(name = "data_ordine")
    private LocalDate dataOrdine;

    @Column(name = "totale_ordine_calcolato")
    private BigDecimal totaleOrdineCalcolato;
    
    @Column(name = "fatturato")
    private boolean fattura;
    
    @OneToMany(mappedBy = "ordine")
    @ToString.Exclude
    @JsonIgnore
    private List<DettaglioOrdine> dettagli;
}
