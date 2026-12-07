package it.corsospring.entità;

import java.time.LocalDate;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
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
public class Cliente {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "cliente_generator")
    @SequenceGenerator(
        name = "cliente_generator",
        sequenceName = "seq_cliente",
        allocationSize = 1
    )
    @Column(name = "codice_cliente", columnDefinition = "numeric(5,0)")
    private Integer codiceCliente;

    @Column(name = "cognome")
    private String cognome;

    @Column(name = "nome")
    private String nome;

    @Column(name = "data_nascita")
    private LocalDate dataNascita;

    @Column(name = "mail")
    private String email;

    @OneToOne(mappedBy = "cliente")
    @ToString.Exclude
    @JsonIgnore
    private CartaFedelta cartaFedelta;
    
    @OneToMany(mappedBy = "cliente")
    @ToString.Exclude
    @JsonIgnore
    private List<Ordine> ordini;
}