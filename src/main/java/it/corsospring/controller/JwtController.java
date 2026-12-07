
package it.corsospring.controller;

import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import it.corsospring.entità.Utenti;
import it.corsospring.repository.UtenteRepository;
import it.corsospring.service.JwtService;

@RestController
@RequestMapping("/api/log")
public class JwtController {

	private final UtenteRepository utenteRepository;
	private final JwtService jwtService;

	public JwtController(UtenteRepository utenteRepository, JwtService jwtService) {
		this.utenteRepository = utenteRepository;
		this.jwtService = jwtService;
	}

	@PostMapping("/login")
	public ResponseEntity<?> login(@RequestBody Utenti utente) {

		Optional<Utenti> utenteDB = utenteRepository.findById(utente.getUtenza());

		if (utenteDB.isEmpty() || !utenteDB.get().getPassword().equals(utente.getPassword())) {

			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Credenziali non valide");
		}

		String token = jwtService.generaToken(utente.getUtenza());

		return ResponseEntity.ok(token);
	}
}
