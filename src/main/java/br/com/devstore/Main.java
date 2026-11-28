package br.com.devstore;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;
import javax.swing.JOptionPane;

public final class Main {
    private static final GerenciadorEstoque ESTOQUE = new GerenciadorEstoque();
    private static final GalpaoEstoque GALPAO = new GalpaoEstoque(3, 4);
    private static final GerenciadorArquivo ARQUIVO = GerenciadorArquivo.padrao();

    private Main() {
    }

    public static void main(String[] args) {
        try {
            ARQUIVO.carregar(ESTOQUE);
        } catch (IOException | CodigoInvalidoException exception) {
            JOptionPane.showMessageDialog(null,
                    "Não foi possível carregar o estoque: " + exception.getMessage(),
                    "Erro de inicialização", JOptionPane.ERROR_MESSAGE);
            return;
        }

        boolean executando = true;
        while (executando) {
            String opcao = JOptionPane.showInputDialog(null,
                    "DEVSTORE — Gestão de Estoque e Vendas\n\n"
                    + "1. Cadastrar produto\n"
                    + "2. Buscar produto por código\n"
                    + "3. Listar produtos\n"
                    + "4. Ordenar por preço (Bubble Sort)\n"
                    + "5. Ordenar por nome (Selection Sort)\n"
                    + "6. Registrar venda\n"
                    + "7. Registrar entrada de estoque\n"
                    + "8. Remover produto\n"
                    + "9. Alocar produto no galpão\n"
                    + "10. Exibir mapa do galpão\n"
                    + "0. Sair",
                    "DevStore", JOptionPane.QUESTION_MESSAGE);
            if (opcao == null || "0".equals(opcao.trim())) {
                executando = false;
                continue;
            }
            try {
                executarOpcao(Integer.parseInt(opcao.trim()));
            } catch (IOException exception) {
                JOptionPane.showMessageDialog(null,
                        "Os dados foram alterados nesta execução, mas não foi possível "
                        + "salvá-los no arquivo: " + exception.getMessage(),
                        "Falha ao salvar", JOptionPane.ERROR_MESSAGE);
            } catch (CodigoInvalidoException | EstoqueEsgotadoException
                     | IllegalArgumentException | IllegalStateException
                     | ArithmeticException exception) {
                JOptionPane.showMessageDialog(null, exception.getMessage(),
                        "Não foi possível concluir", JOptionPane.WARNING_MESSAGE);
            }
        }
    }

    private static void executarOpcao(int opcao)
            throws CodigoInvalidoException, EstoqueEsgotadoException, IOException {
        switch (opcao) {
            case 1:
                cadastrarProduto();
                break;
            case 2:
                buscarProduto();
                break;
            case 3:
                exibirProdutos(ESTOQUE.getProdutos());
                break;
            case 4:
                exibirProdutos(ESTOQUE.getProdutos());
                ESTOQUE.ordenarEstoquePorPreco();
                exibirProdutos(ESTOQUE.getProdutos());
                break;
            case 5:
                exibirProdutos(ESTOQUE.getProdutos());
                ESTOQUE.ordenarEstoquePorNome();
                exibirProdutos(ESTOQUE.getProdutos());
                break;
            case 6:
                registrarVenda();
                break;
            case 7:
                registrarEntrada();
                break;
            case 8:
                removerProduto();
                break;
            case 9:
                alocarNoGalpao();
                break;
            case 10:
                GALPAO.exibirMapaGalpao();
                JOptionPane.showMessageDialog(null,
                        "O mapa do galpão foi exibido no console do VS Code.");
                break;
            default:
                JOptionPane.showMessageDialog(null, "Opção inválida.");
        }
    }

    private static void cadastrarProduto() throws CodigoInvalidoException, IOException {
        String[] tipos = {"Eletrônico", "Vestuário"};
        int tipo = JOptionPane.showOptionDialog(null, "Selecione o tipo do produto:",
                "Novo produto", JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE,
                null, tipos, tipos[0]);
        if (tipo < 0) {
            return;
        }

        Integer codigo = solicitarInteiro("Código:");
        String nome = solicitarTexto("Nome:");
        BigDecimal preco = solicitarPreco("Preço base (ex.: 99,90):");
        Integer quantidade = solicitarInteiro("Quantidade inicial:");
        if (codigo == null || nome == null || preco == null || quantidade == null) {
            return;
        }

        Produto produto;
        if (tipo == 0) {
            Integer garantia = solicitarInteiro("Garantia em meses:");
            if (garantia == null) {
                return;
            }
            produto = new Eletronico(codigo, nome, preco, quantidade, garantia);
        } else {
            String tamanho = solicitarTexto("Tamanho:");
            String material = solicitarTexto("Material:");
            if (tamanho == null || material == null) {
                return;
            }
            Vestuario vestuario = new Vestuario(codigo, nome, preco, quantidade, tamanho, material);
            Integer desconto = solicitarInteiro("Desconto promocional inicial (0 a 100%):");
            if (desconto == null) {
                return;
            }
            vestuario.aplicarCupomDesconto(desconto);
            produto = vestuario;
        }

        ESTOQUE.adicionarProduto(produto);
        salvarEstoque();
        JOptionPane.showMessageDialog(null, "Produto cadastrado.\n" + produto.gerarNotaFiscal());
    }

    private static void buscarProduto() throws CodigoInvalidoException {
        Integer codigo = solicitarInteiro("Código do produto:");
        if (codigo == null) {
            return;
        }
        Produto produto = ESTOQUE.buscarProdutoPorCodigo(codigo);
        String detalhes = "Código: " + produto.getCodigo()
                + "\nNome: " + produto.getNome()
                + "\nTipo: " + produto.getClass().getSimpleName()
                + "\nEstoque: " + produto.getQuantidade()
                + "\nPreço base: R$ " + produto.getPrecoBase().toPlainString()
                + "\nPreço final: R$ " + produto.calcularPrecoFinal().toPlainString();
        if (produto instanceof Vestuario) {
            Vestuario vestuario = (Vestuario) produto;
            detalhes += "\nTamanho: " + vestuario.getTamanho()
                    + "\nMaterial: " + vestuario.getMaterial();
        } else if (produto instanceof Eletronico) {
            Eletronico eletronico = (Eletronico) produto;
            detalhes += "\nGarantia: " + eletronico.getMesesGarantia() + " meses";
        }
        JOptionPane.showMessageDialog(null, detalhes, "Produto", JOptionPane.INFORMATION_MESSAGE);
    }

    private static void registrarVenda()
            throws CodigoInvalidoException, EstoqueEsgotadoException, IOException {
        Integer codigo = solicitarInteiro("Código do produto:");
        Integer quantidade = solicitarInteiro("Quantidade vendida:");
        if (codigo == null || quantidade == null) {
            return;
        }
        Produto produto = ESTOQUE.buscarProdutoPorCodigo(codigo);
        ESTOQUE.registrarVenda(codigo, quantidade);
        salvarEstoque();
        JOptionPane.showMessageDialog(null, "Venda registrada.\n"
                + produto.gerarNotaFiscal() + "\nQuantidade: " + quantidade
                + "\nTotal: R$ " + produto.calcularPrecoFinal()
                        .multiply(BigDecimal.valueOf(quantidade)).toPlainString());
    }

    private static void registrarEntrada() throws CodigoInvalidoException, IOException {
        Integer codigo = solicitarInteiro("Código do produto:");
        Integer quantidade = solicitarInteiro("Quantidade recebida:");
        if (codigo == null || quantidade == null) {
            return;
        }
        ESTOQUE.buscarProdutoPorCodigo(codigo).adicionarEstoque(quantidade);
        salvarEstoque();
        JOptionPane.showMessageDialog(null, "Entrada de estoque registrada.");
    }

    private static void removerProduto() throws CodigoInvalidoException, IOException {
        Integer codigo = solicitarInteiro("Código do produto a remover:");
        if (codigo == null) {
            return;
        }
        ESTOQUE.removerProdutoPorCodigo(codigo);
        GALPAO.removerProduto(codigo);
        salvarEstoque();
        JOptionPane.showMessageDialog(null, "Produto removido.");
    }

    private static void alocarNoGalpao() throws CodigoInvalidoException {
        Integer codigo = solicitarInteiro("Código do produto:");
        Integer corredor = solicitarInteiro("Corredor (1 a 3):");
        Integer prateleira = solicitarInteiro("Prateleira (1 a 4):");
        if (codigo == null || corredor == null || prateleira == null) {
            return;
        }
        GALPAO.alocarProduto(ESTOQUE.buscarProdutoPorCodigo(codigo), corredor - 1, prateleira - 1);
        JOptionPane.showMessageDialog(null, "Produto alocado no galpão.");
    }

    private static void exibirProdutos(List<Produto> produtos) {
        if (produtos.isEmpty()) {
            JOptionPane.showMessageDialog(null, "Nenhum produto cadastrado.");
            return;
        }
        StringBuilder lista = new StringBuilder();
        Produto[] vetorProdutos = produtos.toArray(new Produto[0]);
        for (Produto produto : vetorProdutos) {
            lista.append(produto.getCodigo()).append(" | ")
                    .append(produto.gerarNotaFiscal())
                    .append(" | Preço base: R$ ").append(produto.getPrecoBase().toPlainString())
                    .append(" | Estoque: ").append(produto.getQuantidade())
                    .append(System.lineSeparator());
        }
        JOptionPane.showMessageDialog(null, lista.toString(), "Estoque",
                JOptionPane.INFORMATION_MESSAGE);
    }

    private static void salvarEstoque() throws IOException {
        ARQUIVO.salvar(ESTOQUE);
    }

    private static String solicitarTexto(String mensagem) {
        String valor = JOptionPane.showInputDialog(null, mensagem);
        return valor == null ? null : valor.trim();
    }

    private static Integer solicitarInteiro(String mensagem) {
        String valor = solicitarTexto(mensagem);
        if (valor == null) {
            return null;
        }
        return Integer.valueOf(valor);
    }

    private static BigDecimal solicitarPreco(String mensagem) {
        String valor = solicitarTexto(mensagem);
        if (valor == null) {
            return null;
        }
        return new BigDecimal(valor.replace(',', '.'));
    }
}
