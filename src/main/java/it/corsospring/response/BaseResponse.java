package it.corsospring.response;

import lombok.Data;

@Data
public class BaseResponse {
	private boolean esitoPositivo;
	private String messaggio;
	
	public BaseResponse() {
		this.esitoPositivo = true;
		this.messaggio = "";
	}
	
	
}
