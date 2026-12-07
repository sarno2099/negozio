package it.corsospring.entità;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "utenti")
@Getter
@Setter
@NoArgsConstructor
public class Utenti{

    @Id
    @Column(name = "utenza")
    private String utenza;

    @Column(name = "password")
    private String password;
}