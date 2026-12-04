package service;

import java.util.ArrayList;
import java.util.List;

import model.Bomboniere;

public class CatalogoService {

    public List<Bomboniere> getCardapioBomboniere() {
    List<Bomboniere> itens = new ArrayList<>();
    
    // Exemplo de instanciação dos itens já prontos para venda
    itens.add(new Bomboniere("Pipoca Pequena", 18.00, false,1));
    itens.add(new Bomboniere("Pipoca Média", 24.00, false,1));
    itens.add(new Bomboniere("Pipoca Grande", 30.00, false, 1));
    itens.add(new Bomboniere("Refrigerante 500ml", 12.00, false, 1));
    itens.add(new Bomboniere("Combo Casal (2 Pipocas G + 2 Refris)", 65.00, true,1));
    
    return itens;
}
    
}
