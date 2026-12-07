package it.corsospring.entità;

import com.fasterxml.jackson.annotation.JsonIgnore;

import it.corsospring.chiaviComposte.PrezziProdottoId;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapsId;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

// Indica che questa classe rappresenta un'entità JPA
@Entity

// Indica il nome della tabella nel database
@Table(name = "prezzi_prodotto")

// Genera automaticamente i getter
@Getter

// Genera automaticamente i setter
@Setter

// Genera un costruttore senza parametri
@NoArgsConstructor

// Genera un costruttore con tutti i parametri
@AllArgsConstructor

// Genera automaticamente il metodo toString()
@ToString
public class PrezziProdotto {

    // Indica che la chiave primaria è composta da più campi
    // I campi che compongono la chiave si trovano nella classe PrezziProdottoId
    @EmbeddedId
    private PrezziProdottoId id;

    // Indica che questa relazione utilizza un campo della chiave composta
    // "codiceProdotto" corrisponde al campo presente in PrezziProdottoId
    @MapsId("codiceProdotto")

    // Indica una relazione molti-a-uno:
    // più record PrezziProdotto possono appartenere allo stesso Prodotto
    @ManyToOne

    // Specifica la colonna che contiene la chiave esterna nel database
    @JoinColumn(name = "codice_prodotto")

    // Evita di includere prodotto nel metodo toString()
    @ToString.Exclude

    // Evita che Jackson includa prodotto nella risposta JSON
    @JsonIgnore

    // Rappresenta il prodotto associato a questo prezzo
    private Prodotto prodotto;

    // Indica la colonna del database che contiene il prezzo
    @Column(name = "prezzo")
    private double prezzo;

    // Indica la colonna del database che contiene l'IVA
    @Column(name = "iva")
    private double iva;
}