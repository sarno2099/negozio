package it.corsospring.response;

import java.util.List;

import it.corsospring.entità.PrezziProdotto;
import lombok.Data;

@Data
public class PrezziProdottoResponse extends BaseResponse {

    private List<PrezziProdotto> prezziProdottoList;

    private PrezziProdotto prezziProdotto;
}