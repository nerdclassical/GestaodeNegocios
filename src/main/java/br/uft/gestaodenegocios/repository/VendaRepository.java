package br.uft.gestaodenegocios.repository;

import br.uft.gestaodenegocios.domain.StatusVenda;
import br.uft.gestaodenegocios.domain.Venda;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface VendaRepository extends JpaRepository<Venda, Long> {
    List<Venda> findAllByOrderByDataHoraDesc();
    List<Venda> findByStatus(StatusVenda status);
}
