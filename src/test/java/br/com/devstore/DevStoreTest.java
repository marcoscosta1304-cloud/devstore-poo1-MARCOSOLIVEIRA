package br.com.devstore;

import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;

public final class DevStoreTest {
    public static void main(String[] args) throws Exception {
        validatesProductTypesAndPolymorphicPrices();
        findsRemovesAndSortsProducts();
        validatesSalesAndWarehousePositions();
        persistsAndReconstructsProducts();
        System.out.println("Todos os testes passaram.");
    }

    private static void validatesProductTypesAndPolymorphicPrices() throws Exception {
        Produto vestuario = new Vestuario(1, "Camiseta", new BigDecimal("100.00"), 5,
                "M", "Algodão");
        ((Promocional) vestuario).aplicarCupomDesconto(20);
        check(vestuario.calcularPrecoFinal().compareTo(new BigDecimal("80.00")) == 0,
                "O vestuário deve aplicar o desconto promocional.");

        Produto eletronico = new Eletronico(2, "Fone", new BigDecimal("100.00"), 3, 12);
        check(eletronico.calcularPrecoFinal().compareTo(new BigDecimal("115.00")) == 0,
                "O eletrônico deve incluir a taxa de importação.");
        check(vestuario.gerarNotaFiscal().contains("Camiseta"),
                "A nota deve conter o produto vendido.");

        expect(CodigoInvalidoException.class, new CheckedAction() {
            @Override
            public void run() throws Exception {
                new Eletronico(0, "Inválido", new BigDecimal("10.00"), 1, 12);
            }
        });
    }

    private static void findsRemovesAndSortsProducts() throws Exception {
        GerenciadorEstoque estoque = new GerenciadorEstoque();
        Produto zebra = new Eletronico(1, "Zebra", new BigDecimal("30.00"), 1, 12);
        Produto alfa = new Vestuario(2, "Alfa", new BigDecimal("10.00"), 2, "P", "Lã");
        Produto meio = new Eletronico(3, "Meio", new BigDecimal("20.00"), 1, 6);
        estoque.adicionarProduto(zebra);
        estoque.adicionarProduto(alfa);
        estoque.adicionarProduto(meio);
        check(estoque.buscarProdutoPorCodigo(2) == alfa, "A busca deve retornar o produto pelo código.");

        estoque.ordenarEstoquePorPreco();
        check(estoque.getProdutos().get(0) == alfa
                        && estoque.getProdutos().get(2) == zebra,
                "Bubble Sort deve ordenar por preço base crescente.");
        estoque.ordenarEstoquePorNome();
        check("Alfa".equals(estoque.getProdutos().get(0).getNome())
                        && "Zebra".equals(estoque.getProdutos().get(2).getNome()),
                "Selection Sort deve ordenar por nome.");

        estoque.removerProdutoPorCodigo(3);
        check(estoque.contarProdutos() == 2, "A remoção deve atualizar o tamanho da coleção.");
        expect(CodigoInvalidoException.class, new CheckedAction() {
            @Override
            public void run() throws Exception {
                estoque.buscarProdutoPorCodigo(99);
            }
        });
    }

    private static void validatesSalesAndWarehousePositions() throws Exception {
        GerenciadorEstoque estoque = new GerenciadorEstoque();
        Produto produto = new Eletronico(1, "Mouse", new BigDecimal("50.00"), 2, 12);
        estoque.adicionarProduto(produto);
        estoque.registrarVenda(1, 1);
        check(produto.getQuantidade() == 1, "A venda deve baixar o estoque.");
        expect(EstoqueEsgotadoException.class, new CheckedAction() {
            @Override
            public void run() throws Exception {
                estoque.registrarVenda(1, 2);
            }
        });
        check(produto.getQuantidade() == 1, "Venda recusada não deve alterar o estoque.");

        GalpaoEstoque galpao = new GalpaoEstoque(2, 2);
        galpao.alocarProduto(produto, 0, 0);
        check(galpao.montarMapaGalpao().contains("[OCUPADO: Mouse]")
                        && galpao.montarMapaGalpao().contains("[LIVRE]"),
                "O mapa deve mostrar posições ocupadas e livres.");
        expect(IllegalStateException.class, new CheckedAction() {
            @Override
            public void run() {
                galpao.alocarProduto(produto, 0, 0);
            }
        });
        galpao.removerProduto(produto.getCodigo());
        check(galpao.montarMapaGalpao().contains("[LIVRE]"),
                "Remover um produto também deve liberar suas posições no galpão.");
    }

    private static void persistsAndReconstructsProducts() throws Exception {
        Path directory = Files.createTempDirectory("devstore-test");
        Path file = directory.resolve("estoque_devstore.txt");
        try {
            GerenciadorEstoque estoque = new GerenciadorEstoque();
            Vestuario vestuario = new Vestuario(1, "Blusa lã", new BigDecimal("75.90"),
                    4, "G", "Lã merino");
            vestuario.aplicarCupomDesconto(15);
            estoque.adicionarProduto(vestuario);
            estoque.adicionarProduto(new Eletronico(2, "Teclado", new BigDecimal("125.00"),
                    3, 24));

            GerenciadorArquivo arquivo = new GerenciadorArquivo(file);
            arquivo.salvar(estoque);
            GerenciadorEstoque restaurado = new GerenciadorEstoque();
            arquivo.carregar(restaurado);

            check(restaurado.contarProdutos() == 2, "A leitura deve reconstruir todos os produtos.");
            check(restaurado.buscarProdutoPorCodigo(1) instanceof Vestuario,
                    "A persistência deve preservar o subtipo e a herança.");
            Vestuario recuperado = (Vestuario) restaurado.buscarProdutoPorCodigo(1);
            check("Lã merino".equals(recuperado.getMaterial())
                            && recuperado.getDescontoPromocional().compareTo(
                                    new BigDecimal("15.00")) == 0,
                    "A persistência deve preservar atributos e desconto.");
            check(restaurado.buscarProdutoPorCodigo(2) instanceof Eletronico,
                    "A persistência deve reconstruir eletrônicos.");
        } finally {
            Files.deleteIfExists(file);
            Files.deleteIfExists(directory);
        }
    }

    private static void expect(Class<? extends Throwable> expected, CheckedAction action)
            throws Exception {
        try {
            action.run();
        } catch (Throwable actual) {
            if (expected.isInstance(actual)) {
                return;
            }
            throw new AssertionError("Esperada " + expected.getSimpleName()
                    + ", recebida " + actual.getClass().getSimpleName(), actual);
        }
        throw new AssertionError("Esperada exceção " + expected.getSimpleName());
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    private interface CheckedAction {
        void run() throws Exception;
    }
}
