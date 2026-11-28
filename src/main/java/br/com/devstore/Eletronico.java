package br.com.devstore;

import java.math.BigDecimal;
import java.math.RoundingMode;

public final class Eletronico extends Produto {
    private static final BigDecimal TAXA_IMPORTACAO = new BigDecimal("0.15");
    private final int mesesGarantia;

    public Eletronico(int codigo, String nome, BigDecimal precoBase, int quantidade,
                      int mesesGarantia) throws CodigoInvalidoException {
        super(codigo, nome, precoBase, quantidade);
        if (mesesGarantia <= 0) {
            throw new CodigoInvalidoException("A garantia deve ser maior que zero meses.");
        }
        this.mesesGarantia = mesesGarantia;
    }

    @Override
    public BigDecimal calcularPrecoFinal() {
        return getPrecoBase().multiply(BigDecimal.ONE.add(TAXA_IMPORTACAO))
                .setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public String gerarNotaFiscal() {
        return "Eletrônico: " + getNome() + " | Garantia: " + mesesGarantia
                + " meses | Preço unitário: R$ " + calcularPrecoFinal().toPlainString();
    }

    public int getMesesGarantia() {
        return mesesGarantia;
    }
}
