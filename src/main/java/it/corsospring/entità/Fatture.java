
package it.corsospring.entità;

import java.time.LocalDate;

import it.corsospring.chiaviComposte.FattureId;
import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Entity
@Table(name = "fatture")
@Getter
@Setter
@NoArgsConstructor
@ToString
public class Fatture {

    @EmbeddedId
    private FattureId id;

    @Column(name = "data_fatture")
    private LocalDate dataFattura;

    @OneToOne
    @JoinColumn(name = "codice_ordine", unique = true)
    @ToString.Exclude
    private Ordine ordine;

    @Column(name = "file", columnDefinition = "bytea", nullable = false)
    private byte[] file;
}
