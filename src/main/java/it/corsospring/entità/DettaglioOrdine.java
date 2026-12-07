package it.corsospring.entità;
import java.math.BigDecimal;

import it.corsospring.chiaviComposte.DettaglioOrdineId;
import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapsId;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Entity
@Table(name = "dettaglio_ordine")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class DettaglioOrdine {

    @EmbeddedId
    private DettaglioOrdineId id;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("codiceOrdine")
    @JoinColumn(name = "codice_ordine", columnDefinition = "numeric(5,0)")
    @ToString.Exclude
    private Ordine ordine;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "codice_prodotto", columnDefinition = "numeric(5,0)")
    @ToString.Exclude
    private Prodotto prodotto;

    @Column(name = "quantita_ordinata", columnDefinition = "numeric(5,0)")
    private Integer quantitaOrdinata;

    @Column(name = "totale_riga_calcolato")
    private BigDecimal totaleRigaCalcolato;
}