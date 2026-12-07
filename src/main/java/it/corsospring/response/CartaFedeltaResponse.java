package it.corsospring.response;

import java.util.List;

import it.corsospring.entità.CartaFedelta;
import lombok.Data;
@Data
public class CartaFedeltaResponse extends BaseResponse{
	private List<CartaFedelta> carteFedelta;
	private CartaFedelta cartaFedelta;

}
