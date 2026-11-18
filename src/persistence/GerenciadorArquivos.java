package persistence;

import java.io.*;

public class GerenciadorArquivos {

    public static void salvar(Object dados, String enderecoArquivo) {

        // Cria o folder onde os arquivos vão ser armazenas (caso não exista)
        new File("bancoDeDados").mkdirs();

        

        try (
            //Cria um ARQUIVO .dat com o mesmo nome passado no parametro da funcao (endereco arquivo)
            FileOutputStream arquivo = new FileOutputStream(enderecoArquivo); 

            //Conecta o escritor de dados (que escrevera em bits) ao arquivo gerado anteriormente 
            ObjectOutputStream gravador = new ObjectOutputStream(arquivo)
            
            ) 
            
            {
                //Pega o objeto que precisa ser salvo e neste passo, apos as verificacoes do try, e salva atraves da conexao que foi feita acima no arquivo 
                gravador.writeObject(dados);
        }

        catch (IOException erro) {
            System.err.println("Erro ao salvar arquivo em " + enderecoArquivo + ": " + erro.getMessage());
        }
    }

    public static Object carregar (String enderecoArquivo) {

        //Inicia o arquivo para o endereco do parametro
        File arquivo = new File(enderecoArquivo);

        //Verifica se o arquivo existe, se existir ele faz a leitura
        if (!arquivo.exists()) {
            return null;
        }

        try (

            //Abre o arquivo ja existente passado no parametro do metodo 
            FileInputStream arquivosExistentes = new FileInputStream(arquivo);

            //Conecta o leitor de dados ao arquivo aberto anteriormente
            ObjectInputStream leitor = new ObjectInputStream(arquivosExistentes)
        )

        {
            //Le o arquivo, remonta o Array que foi salvo anteriormente e retorna 
            return leitor.readObject();
        }

        catch (IOException | ClassNotFoundException error) {

            //Caso tenha erro, detecta e imprime a mensagem de erro
            System.err.println("Erro ao carregar: " + error.getMessage());
            return null;
        }
    }

}