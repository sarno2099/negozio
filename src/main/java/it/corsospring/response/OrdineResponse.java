package it.corsospring.response;

import java.util.List;

import it.corsospring.entità.Ordine;
import lombok.Data;

@Data
public class OrdineResponse extends BaseResponse{
	private List<Ordine> ordini;
	private Ordine ordine;
	

}
