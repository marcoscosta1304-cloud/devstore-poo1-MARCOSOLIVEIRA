package br.com.devstore;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class GerenciadorEstoque {
    private final ArrayList<Produto> produtos = new ArrayList<Produto>();

    public void adicionarProduto(Produto produto) throws CodigoInvalidoException {
        if (produto == null) {
            throw new CodigoInvalidoException("Não é possível cadastrar um produto vazio.");
        }
        for (Produto atual : produtos) {
            if (atual.getCodigo() == produto.getCodigo()) {
                throw new CodigoInvalidoException("Já existe um produto com o código "
                        + produto.getCodigo() + ".");
            }
        }
        produtos.add(produto);
    }

    public Produto buscarProdutoPorCodigo(int codigo) throws CodigoInvalidoException {
        for (Produto produto : produtos) {
            if (produto.getCodigo() == codigo) {
                return produto;
            }
        }
        throw new CodigoInvalidoException("Produto com código " + codigo + " não encontrado.");
    }

    public void removerProdutoPorCodigo(int codigo) throws CodigoInvalidoException {
        Produto produto = buscarProdutoPorCodigo(codigo);
        produtos.remove(produto);
    }

    public void registrarVenda(int codigo, int quantidade)
            throws CodigoInvalidoException, EstoqueEsgotadoException {
        buscarProdutoPorCodigo(codigo).baixarEstoque(quantidade);
    }

    public List<Produto> getProdutos() {
        return Collections.unmodifiableList(new ArrayList<Produto>(produtos));
    }

    public int contarProdutos() {
        return produtos.size();
    }

    public void ordenarEstoquePorPreco() {
        for (int i = 0; i < produtos.size() - 1; i++) {
            for (int j = 0; j < produtos.size() - 1 - i; j++) {
                if (produtos.get(j).getPrecoBase().compareTo(
                        produtos.get(j + 1).getPrecoBase()) > 0) {
                    Collections.swap(produtos, j, j + 1);
                }
            }
        }
    }

    public void ordenarEstoquePorNome() {
        for (int i = 0; i < produtos.size() - 1; i++) {
            int menor = i;
            for (int j = i + 1; j < produtos.size(); j++) {
                if (produtos.get(j).getNome().compareToIgnoreCase(
                        produtos.get(menor).getNome()) < 0) {
                    menor = j;
                }
            }
            if (menor != i) {
                Collections.swap(produtos, i, menor);
            }
        }
    }
}
