package br.com.lanche.repositories;

import br.com.lanche.interfaces.LancheRepository;
import br.com.lanche.models.Lanche;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.sql.SQLOutput;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class LancheRepositoryFirebase implements LancheRepository {
    private List<Lanche> lanches = new ArrayList<>();

    public List<Lanche> buscarTodos() {
        return lanches;
    }

    public Lanche buscarPorId(int id) {
        Optional<Lanche> lanche = this.lanches.stream()
                .filter(l -> l.getId() == id)
                .findFirst();

        return lanche.orElse(null);
    }

    public void adicionar(Lanche lanche) {
        try {
            File pasta = new File("imagensLanche");
            if (!pasta.exists()) {
                pasta.mkdir();
            }

            String destinoDaImagem = "imagensLanche/" + lanche.getId() + ".jpg";

            Files.copy(
                    new File(lanche.getCaminhoImagem()).toPath(),
                    new File(destinoDaImagem).toPath(),
                    StandardCopyOption.REPLACE_EXISTING
            );

            lanche.setCaminhoImagem(destinoDaImagem);

            lanches.add(lanche);

            // Basicamente serve pra tratar erros de entrada e saida e mostra informacoes uteis para o programador
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void excluir(int id) {
        Lanche lancheParaApagar = buscarPorId(id);

        if (lancheParaApagar != null) {
            File imagem = new File(lancheParaApagar.getCaminhoImagem());
            if (imagem.exists()) {
                if (!imagem.delete()) {
                    System.out.println("Erro ao excluir a immagem: " + imagem.getPath());
                }
            }

            lanches.remove(lancheParaApagar);
            System.out.println("O lanche foi apagado com sucesso (Id " + id + ")");
        } else {
            System.out.println("Nenhum lanche foi encontrado com esse Id: " + id);
        }
    }

    public void atualizar(int id, Lanche lancheNovo) {
        Lanche lancheEncontrado = buscarPorId(id);

        if (lancheEncontrado != null) {
            try {
                File pasta = new File("imagensLanche");
                if (!pasta.exists()) {
                    pasta.mkdir();
                }

                String destinoDaImagem = "imagensLanche/" + id + ".jpg";

                File imagemAntiga = new File(lancheEncontrado.getCaminhoImagem());
                if (imagemAntiga.exists()) {
                    imagemAntiga.delete();
                }

                Files.copy(
                        new File(lancheNovo.getCaminhoImagem()).toPath(),
                        new File(destinoDaImagem).toPath(),
                        StandardCopyOption.REPLACE_EXISTING
                );

                lancheEncontrado.setNome(lancheNovo.getNome());
                lancheEncontrado.setPreco(lancheNovo.getPreco());
                lancheEncontrado.setCaminhoImagem(destinoDaImagem);

                System.out.println("Lanche atualizado! (Id " + id + ")");

            } catch (IOException e) {
                e.printStackTrace();
            }
        } else {
            System.out.println("Nenhum lanche encontrado com esse Id: " + id);
        }
    }
}
