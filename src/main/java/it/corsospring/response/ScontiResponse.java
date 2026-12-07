package it.corsospring.response;

import java.util.List;

import it.corsospring.entità.Sconti;
import lombok.Data;

@Data
public class ScontiResponse extends BaseResponse{
	private List<Sconti> Sconti;
	private Sconti sconto;

}
