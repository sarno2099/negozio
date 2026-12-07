package it.corsospring.entità;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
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
public class Prodotto {
	
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "prodotto_generator")
    @SequenceGenerator(
        name = "prodotto_generator", // Nome del generatore JPA
        sequenceName = "seq_prodotto", // Nome della sequenza nel DB
        allocationSize = 1 // Hibernate richiede un identificativo alla volta
    )
    @Column(name = "codice_prodotto", columnDefinition = "numeric(5,0)")
    private Integer codiceProdotto;

    @Column(name = "descrizione")
    private String descrizione;

    @ManyToOne
    @JoinColumn(name = "codice_reparto", columnDefinition = "numeric(5,0)")
    private Reparto reparto;

    @Column(name = "quantita", columnDefinition = "numeric(5,0)")
    private Integer quantita;
}