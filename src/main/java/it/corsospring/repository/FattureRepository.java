
package it.corsospring.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import it.corsospring.chiaviComposte.FattureId;
import it.corsospring.entità.Fatture;

public interface FattureRepository extends JpaRepository<Fatture, FattureId> {

    Optional<Fatture> findByOrdine_CodiceOrdine(Integer codiceOrdine);

    @Query("""
        SELECT COALESCE(MAX(f.id.progressivo), 0) + 1
        FROM Fatture f
        WHERE f.id.anno = :anno
    """)
    Integer prossimoProgressivo(@Param("anno") Integer anno);
}
