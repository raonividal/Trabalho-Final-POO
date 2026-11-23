package view;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import model.Sessao;

public class TelaBomboniere extends JPanel {

    private JanelaPrincipal janela;

    //Guarda os os dados da TelaCLiente
    private Sessao sessaoAtual;
    private ArrayList<int[]> coordenadasPoltronas;
    private String textoPoltronas;
    private double valorIngressos;

    //Componentes visuais 
    private JTextArea areaCarrinho;
    private JLabel lblTotalGeral;

    //Lista de produtos disponiveis
    private ArrayList<ItemLanche> catalogo = new ArrayList<>();
    private ArrayList<JLabel> labelsQuantidade = new ArrayList<>();

    public TelaBomboniere (JanelaPrincipal janela) {
        this.janela = janela;

        setLayout(new BorderLayout(15, 15));
        setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));

        inicializarCatalogo();

        
    }
}