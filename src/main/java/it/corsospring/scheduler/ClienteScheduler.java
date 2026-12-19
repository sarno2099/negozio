
package it.corsospring.scheduler;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.stream.Stream;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import it.corsospring.entità.Cliente;
import it.corsospring.service.ElaborazioneCsvService;

@Component
public class ClienteScheduler {

    private final ElaborazioneCsvService elaborazioneCsvService;

    public ClienteScheduler(ElaborazioneCsvService elaborazioneCsvService) {
        this.elaborazioneCsvService = elaborazioneCsvService;
    }

    @Scheduled(fixedDelay = 10000)
    public void controllaFile() {

        String percorsoIngresso =
            "C:\\Users\\sarno\\Desktop\\import\\clienti\\INGRESSO";

        String percorsoTemporanea =
            "C:\\Users\\sarno\\Desktop\\import\\clienti\\TEMPORANEA";

        String percorsoSuccesso =
            "C:\\Users\\sarno\\Desktop\\import\\clienti\\SUCCESSO";

        String percorsoScarto =
            "C:\\Users\\sarno\\Desktop\\import\\clienti\\SCARTO";

        try (Stream<Path> files = Files.list(Paths.get(percorsoIngresso))) {

            files.filter(Files::isRegularFile)
                 .filter(file -> file.toString().toLowerCase().endsWith(".csv"))
                 .forEach(file -> {

                     Path destinazione = Paths.get(
                         percorsoTemporanea,
                         file.getFileName().toString()
                     );

                     try {

                         // Spostamento in TEMPORANEA
                         Files.move(file, destinazione);

                         System.out.println("File spostato in TEMPORANEA: "
                             + file.getFileName());

                         // Lettura del CSV
                         List<Cliente> clienti =
                             elaborazioneCsvService.leggiFile(destinazione);

                         System.out.println("Clienti letti: " + clienti.size());

                         // Salvataggio nel database
                         elaborazioneCsvService.salvaClienti(clienti);

                         System.out.println(
                             "Clienti salvati correttamente nel database"
                         );

                         // Spostamento in SUCCESSO
                         Path fileSuccesso = Paths.get(
                             percorsoSuccesso,
                             destinazione.getFileName().toString()
                         );

                         Files.move(destinazione, fileSuccesso);

                         System.out.println("File spostato in SUCCESSO");

                     } catch (Exception e) {

                         System.out.println("Errore durante l'elaborazione");
                         e.printStackTrace();

                         // Spostamento in SCARTO
                         try {

                             if (Files.exists(destinazione)) {

                                 Path fileScarto = Paths.get(
                                     percorsoScarto,
                                     destinazione.getFileName().toString()
                                 );

                                 Files.move(destinazione, fileScarto);

                                 System.out.println("File spostato in SCARTO");
                             }

                         } catch (IOException erroreSpostamento) {
                             erroreSpostamento.printStackTrace();
                         }
                     }
                 });

        } catch (IOException e) {
            System.out.println("Errore nel controllo della cartella INGRESSO");
            e.printStackTrace();
        }
    }
}
