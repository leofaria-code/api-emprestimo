package code.leofaria.config;

import io.smallrye.config.ConfigMapping;

/**
 * Configurações técnicas para o sistema de empréstimo.
 * Contém apenas configurações de infraestrutura, não regras de negócio.
 */
@ConfigMapping(prefix = "emprestimo")
public interface EmprestimoConfig {

    /**
     * Configurações de sistema Price (técnicas)
     */
    SistemaPrice sistemaPrice();

    interface SistemaPrice {
        /**
         * Método de arredondamento para sistema Price
         */
        String metodoArredondamento();

        /**
         * Precisão para cálculos financeiros
         */
        int precisaoCalculos();
    }
}