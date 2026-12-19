
package it.corsospring.controller;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/clienti")
public class ClienteCsvController {

	private final Path cartellaIngresso = Paths.get("C:\\Users\\sarno\\Desktop\\import\\clienti\\INGRESSO");

	public ClienteCsvController() throws IOException {
		Files.createDirectories(cartellaIngresso);
	}

	@PostMapping(value = "/importa-csv", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	public ResponseEntity<String> importaCsv(@RequestPart("file") MultipartFile file) {

		try {

			// Controllo file mancante o vuoto
			if (file == null || file.isEmpty()) {
				return ResponseEntity.badRequest().body("ERRORE: File vuoto o mancante");
			}

			// Controllo nome del file
			if (file.getOriginalFilename() == null) {
				return ResponseEntity.badRequest().body("ERRORE: Nome del file mancante");
			}

			String nomeFile = Paths.get(file.getOriginalFilename()).getFileName().toString();

			// Controllo estensione CSV
			if (!nomeFile.toLowerCase().endsWith(".csv")) {
				return ResponseEntity.badRequest().body("ERRORE: Il file deve essere CSV");
			}

			// Percorso di destinazione
			Path destinazione = cartellaIngresso.resolve(nomeFile);

			// Evita di sovrascrivere un file già presente
			if (Files.exists(destinazione)) {
				return ResponseEntity.status(HttpStatus.CONFLICT).body("ERRORE: Esiste già un file con questo nome");
			}

			// Copia del file nella cartella INGRESSO
			Files.copy(file.getInputStream(), destinazione);

			return ResponseEntity.status(HttpStatus.ACCEPTED)
					.body("File caricato correttamente. In attesa di elaborazione.");

		} catch (IOException e) {

			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
					.body("ERRORE: Problema durante il caricamento del file");
		}
	}
}
