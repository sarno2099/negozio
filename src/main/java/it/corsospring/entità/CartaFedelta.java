package it.corsospring.entità;

import java.math.BigDecimal;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.SequenceGenerator;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CartaFedelta {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "carta_generator")
    @SequenceGenerator(name = "carta_generator", sequenceName = "seq_carta_fedelta", allocationSize = 1)
    @Column(name = "codice_carta" , columnDefinition = "numeric(5,0)")
    private Integer codiceCarta;

    @OneToOne
    @JoinColumn(name = "codice_cliente", columnDefinition = "numeric(5,0)")
    private Cliente cliente;

    @Column(name = "punti", columnDefinition = "numeric(5,0)")
    private Integer punti;

    @JsonIgnore
    @OneToMany(mappedBy = "cartaFedelta")
    private List<Sconti> sconti;
}