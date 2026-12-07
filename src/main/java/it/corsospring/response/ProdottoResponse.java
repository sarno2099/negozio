package it.corsospring.response;

import java.util.List;

import it.corsospring.entità.Prodotto;
import lombok.Data;

@Data
public class ProdottoResponse extends BaseResponse{
	private List<Prodotto> prodotti;
	private Prodotto prodotto;
	
	
	
}
