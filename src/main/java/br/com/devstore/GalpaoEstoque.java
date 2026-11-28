package br.com.devstore;

public final class GalpaoEstoque {
    private final Produto[][] prateleiras;

    public GalpaoEstoque(int corredores, int prateleirasPorCorredor) {
        if (corredores <= 0 || prateleirasPorCorredor <= 0) {
            throw new IllegalArgumentException("O galpão deve ter ao menos um corredor e uma prateleira.");
        }
        this.prateleiras = new Produto[corredores][prateleirasPorCorredor];
    }

    public void alocarProduto(Produto produto, int corredor, int prateleira) {
        if (produto == null) {
            throw new IllegalArgumentException("Informe um produto para alocar.");
        }
        validarPosicao(corredor, prateleira);
        if (prateleiras[corredor][prateleira] != null) {
            throw new IllegalStateException("A posição já está ocupada.");
        }
        prateleiras[corredor][prateleira] = produto;
    }

    public void removerProduto(int codigo) {
        for (int corredor = 0; corredor < prateleiras.length; corredor++) {
            for (int prateleira = 0; prateleira < prateleiras[corredor].length; prateleira++) {
                Produto produto = prateleiras[corredor][prateleira];
                if (produto != null && produto.getCodigo() == codigo) {
                    prateleiras[corredor][prateleira] = null;
                }
            }
        }
    }

    public void exibirMapaGalpao() {
        System.out.print(montarMapaGalpao());
    }

    public String montarMapaGalpao() {
        StringBuilder mapa = new StringBuilder("Mapa do galpão (corredor x prateleira)\n");
        for (int corredor = 0; corredor < prateleiras.length; corredor++) {
            mapa.append("Corredor ").append(corredor + 1).append(": ");
            for (int prateleira = 0; prateleira < prateleiras[corredor].length; prateleira++) {
                Produto produto = prateleiras[corredor][prateleira];
                if (produto == null) {
                    mapa.append("[LIVRE]");
                } else {
                    mapa.append("[OCUPADO: ").append(produto.getNome()).append("]");
                }
                if (prateleira + 1 < prateleiras[corredor].length) {
                    mapa.append(" ");
                }
            }
            mapa.append(System.lineSeparator());
        }
        return mapa.toString();
    }

    private void validarPosicao(int corredor, int prateleira) {
        if (corredor < 0 || corredor >= prateleiras.length
                || prateleira < 0 || prateleira >= prateleiras[corredor].length) {
            throw new IllegalArgumentException("Posição fora dos limites do galpão.");
        }
    }
}
