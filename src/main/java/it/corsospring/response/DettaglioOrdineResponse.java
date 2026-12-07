package it.corsospring.response;

import java.util.List;

import it.corsospring.entità.DettaglioOrdine;
import lombok.Data;

@Data
public class DettaglioOrdineResponse extends BaseResponse {

    private List<DettaglioOrdine> dettagliOrdine;

    private DettaglioOrdine dettaglioOrdine;
}