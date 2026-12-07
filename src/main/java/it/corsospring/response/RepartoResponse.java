package it.corsospring.response;

import java.util.List;

import it.corsospring.entità.Reparto;
import lombok.Data;
@Data //generiamo anche il costruttore con tutti gli argomenti
public class RepartoResponse extends BaseResponse{
	private List<Reparto> reparti;
	private Reparto reparto;
}
