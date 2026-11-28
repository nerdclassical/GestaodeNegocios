package br.uft.gestaodenegocios.config;

import br.uft.gestaodenegocios.domain.Produto;
import br.uft.gestaodenegocios.repository.ProdutoRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import java.math.BigDecimal;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner carregarDadosIniciais(ProdutoRepository produtoRepository) {
        return args -> {
            if (produtoRepository.count() == 0) {
                produtoRepository.save(new Produto("Teclado Mecânico RGB", "Periféricos", new BigDecimal("250.00"), 12));
                produtoRepository.save(new Produto("Mouse Gamer Sem Fio", "Periféricos", new BigDecimal("180.00"), 8));
                produtoRepository.save(new Produto("Monitor 27\" Quad HD", "Monitores", new BigDecimal("1350.00"), 2));

                Produto caboInativo = new Produto("Cabo HDMI 2.1 (Descontinuado)", "Acessórios", new BigDecimal("45.00"), 0);
                caboInativo.inativar();
                produtoRepository.save(caboInativo);
            }
        };
    }
}
