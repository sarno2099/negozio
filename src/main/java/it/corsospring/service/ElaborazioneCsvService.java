
package it.corsospring.service;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import it.corsospring.entità.Cliente;
import it.corsospring.repository.ClienteRepository;

@Service
public class ElaborazioneCsvService {

	private static final Logger logger = LoggerFactory.getLogger(ElaborazioneCsvService.class);

	private final ClienteRepository clienteRepository;

	private static final Path TEMPORANEA = Path.of("C:/Users/sarno/Desktop/import/clienti/TEMPORANEA");

	private static final Path SUCCESSO = Path.of("C:/Users/sarno/Desktop/import/clienti/SUCCESSO");

	private static final Path SCARTO = Path.of("C:/Users/sarno/Desktop/import/clienti/SCARTO");

	private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

	public ElaborazioneCsvService(ClienteRepository clienteRepository) {
		this.clienteRepository = clienteRepository;
	}

	// Lettura e validazione del CSV
	public List<Cliente> leggiFile(Path percorso) throws IOException {

		List<Cliente> clienti = new ArrayList<>();

		try (BufferedReader reader = Files.newBufferedReader(percorso, StandardCharsets.UTF_8)) {

			String intestazione = reader.readLine();

			if (intestazione == null) {
				throw new IllegalArgumentException("Il file CSV è vuoto.");
			}

			intestazione = intestazione.replace("\uFEFF", "").trim();

			if (!intestazione.equalsIgnoreCase("nome,cognome,mail,data_nascita")) {
				throw new IllegalArgumentException("Intestazione CSV non valida.");
			}

			String riga;
			int numeroRiga = 1;

			while ((riga = reader.readLine()) != null) {

				numeroRiga++;

				if (riga.trim().isEmpty()) {
					continue;
				}

				String[] dati = riga.split(",", -1);

				if (dati.length != 4) {
					throw new IllegalArgumentException("Numero di colonne non valido alla riga " + numeroRiga);
				}

				String nome = dati[0].trim();
				String cognome = dati[1].trim();
				String email = dati[2].trim();
				String data = dati[3].trim();

				if (nome.isEmpty()) {
					throw new IllegalArgumentException("Nome mancante alla riga " + numeroRiga);
				}

				if (cognome.isEmpty()) {
					throw new IllegalArgumentException("Cognome mancante alla riga " + numeroRiga);
				}

				if (email.isEmpty() || !EMAIL_PATTERN.matcher(email).matches()) {
					throw new IllegalArgumentException("Email non valida alla riga " + numeroRiga);
				}

				LocalDate dataNascita;

				try {
					dataNascita = LocalDate.parse(data);
				} catch (DateTimeParseException e) {
					throw new IllegalArgumentException("Data non valida alla riga " + numeroRiga);
				}

				if (dataNascita.isAfter(LocalDate.now())) {
					throw new IllegalArgumentException("Data di nascita futura alla riga " + numeroRiga);
				}

				Cliente cliente = new Cliente();

				cliente.setNome(nome);
				cliente.setCognome(cognome);
				cliente.setEmail(email);
				cliente.setDataNascita(dataNascita);

				clienti.add(cliente);
			}
		}

		if (clienti.isEmpty()) {
			throw new IllegalArgumentException("Il file non contiene clienti da importare.");
		}

		return clienti;
	}

	// Salvataggio massivo
	public void salvaClienti(List<Cliente> clienti) {

		clienteRepository.saveAll(clienti);
	}

	// Elaborazione completa del CSV
	public void importaCsv(Path fileIngresso) {

		Path fileTemporaneo = null;

		try {

			Files.createDirectories(TEMPORANEA);
			Files.createDirectories(SUCCESSO);
			Files.createDirectories(SCARTO);

			// Spostamento in TEMPORANEA
			fileTemporaneo = TEMPORANEA.resolve(fileIngresso.getFileName());

			Files.move(fileIngresso, fileTemporaneo);

			// Lettura e validazione
			List<Cliente> clienti = leggiFile(fileTemporaneo);

			// Inserimento nel database
			salvaClienti(clienti);

			// Spostamento in SUCCESSO
			Files.move(fileTemporaneo, SUCCESSO.resolve(fileTemporaneo.getFileName()));

			logger.info("File {} elaborato correttamente.", fileTemporaneo.getFileName());

		} catch (Exception e) {

			logger.error("Errore durante l'elaborazione del file {}", fileIngresso.getFileName(), e);

			try {

				if (fileTemporaneo != null && Files.exists(fileTemporaneo)) {

					Files.move(fileTemporaneo, SCARTO.resolve(fileTemporaneo.getFileName()));
				}

			} catch (IOException errore) {

				logger.error("Errore durante lo spostamento in SCARTO", errore);
			}
		}
	}
}
