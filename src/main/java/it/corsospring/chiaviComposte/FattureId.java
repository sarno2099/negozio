
package it.corsospring.chiaviComposte;

import java.io.Serializable;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Embeddable
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
public class FattureId implements Serializable {

    @Column(name = "anno", columnDefinition = "numeric(5,0)")
    private Integer anno;

    @Column(name = "progressivo", columnDefinition = "numeric(5,0)")
    private Integer progressivo;
}
