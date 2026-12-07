
package it.corsospring.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import it.corsospring.service.FattureService;

@RestController
@RequestMapping("/api/fatture")
public class FattureController {

	@Autowired
	private FattureService fattureService;

	@GetMapping("/ordine/{codiceOrdine}")
	public ResponseEntity<byte[]> scaricaFattura(@PathVariable Integer codiceOrdine) {

		byte[] pdf = fattureService.generaORecuperaFattura(codiceOrdine);

		return ResponseEntity.ok().contentType(MediaType.APPLICATION_PDF)
				.header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=fattura_" + codiceOrdine + ".pdf")
				.body(pdf);
	}
}
