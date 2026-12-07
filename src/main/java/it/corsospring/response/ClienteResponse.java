package it.corsospring.response;

import java.util.List;

import it.corsospring.entità.Cliente;
import lombok.Data;
@Data
public class ClienteResponse extends BaseResponse{
	private List<Cliente> clienti;
	private Cliente cliente;
}
