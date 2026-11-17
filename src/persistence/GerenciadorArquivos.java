package persistence;

import java.io.*;

public class GerenciadorArquivos {

    public static void salvar(Object dados, String enderecoArquivo) {

        new File("dados").mkdirs();

    }

}