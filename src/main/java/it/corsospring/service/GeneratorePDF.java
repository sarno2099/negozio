
package it.corsospring.service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.List;

import org.springframework.stereotype.Component;

import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;

import it.corsospring.entità.DettaglioOrdine;
import it.corsospring.entità.Ordine;

@Component
public class GeneratorePDF {

	public byte[] generaPDF(Ordine ordine, List<DettaglioOrdine> dettagli, Integer anno, Integer progressivo) {

		ByteArrayOutputStream output = new ByteArrayOutputStream();

		Document documento = new Document();

		try {

			PdfWriter.getInstance(documento, output);

			documento.open();

			documento.add(new Paragraph("FATTURA"));

			documento.add(new Paragraph("Numero: " + anno + "/" + progressivo));

			documento.add(new Paragraph(
					"Data fattura: " + ordine.getDataOrdine()));

			documento.add(new Paragraph(" "));

			documento.add(new Paragraph("DATI CLIENTE"));

			documento.add(new Paragraph(
					"Cliente: " + ordine.getCliente().getNome() + " " + ordine.getCliente().getCognome()));

			documento.add(new Paragraph("Codice cliente: " + ordine.getCliente().getCodiceCliente()));

			documento.add(new Paragraph("Email: " + ordine.getCliente().getEmail()));

			documento.add(new Paragraph(" "));

			PdfPTable tabella = new PdfPTable(4);

			tabella.setWidthPercentage(100);

			tabella.addCell(new Phrase("Prodotto"));
			tabella.addCell(new Phrase("Quantità"));
			tabella.addCell(new Phrase("Totale pagato compreso di sconto"));
			tabella.addCell(new Phrase("Codice prodotto "));

			for (DettaglioOrdine dettaglio : dettagli) {

				tabella.addCell(dettaglio.getProdotto().getDescrizione());

				tabella.addCell(dettaglio.getQuantitaOrdinata().toString());

				tabella.addCell(dettaglio.getTotaleRigaCalcolato().toString());

				tabella.addCell(dettaglio.getProdotto().getCodiceProdotto().toString());
			}

			documento.add(tabella);

			documento.add(new Paragraph(" "));

			documento.add(new Paragraph("Totale fattura: " + ordine.getTotaleOrdineCalcolato()));

			documento.close();

			return output.toByteArray();

		} catch (DocumentException e) {

			throw new IllegalStateException("Errore durante la generazione della fattura PDF", e);

		} finally {

			try {
				output.close();
			} catch (IOException e) {
				throw new IllegalStateException("Errore durante la chiusura del PDF", e);
			}
		}
	}
}
