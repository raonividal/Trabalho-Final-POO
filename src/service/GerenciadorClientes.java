package service;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import model.Cliente;

public class GerenciadorClientes implements Serializable {

    private List<Cliente> listaClientes = new ArrayList<>();


public boolean cadastrarCliente(Cliente cliente){
    return true;
}

public boolean fazerLogin(String email, String senha){
    return true;
}

}
