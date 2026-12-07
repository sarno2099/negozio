package it.corsospring.entità;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.SequenceGenerator;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Entity // Rappresenta la tabella REPARTO
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class Reparto {
    @Id // Chiave primaria
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "reparto_generator")
    @SequenceGenerator(
        name = "reparto_generator", // Nome del generatore JPA
        sequenceName = "seq_reparto", // Nome della sequenza PostgreSQL
        allocationSize = 1 // Incremento di un identificativo alla volta
    )
    
    @Column(name = "codice_reparto", columnDefinition = "numeric(5,0)")
    private Integer codiceReparto;

    @Column(name = "descrizione")
    private String descrizione;
    
    @JsonIgnore
    @OneToMany(mappedBy = "reparto") // Un reparto può avere molti prodotti
    @ToString.Exclude // Evita ricorsioni nella stampa
    private List<Prodotto> prodotti;
}