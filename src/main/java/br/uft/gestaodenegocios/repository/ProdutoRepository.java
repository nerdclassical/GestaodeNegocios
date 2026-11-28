package br.uft.gestaodenegocios.repository;

import br.uft.gestaodenegocios.domain.Produto;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ProdutoRepository extends JpaRepository<Produto, Long> {
    List<Produto> findByAtivoTrueOrderByNomeAsc();
    List<Produto> findByAtivoTrue();
    List<Produto> findAllByOrderByIdAsc();
    List<Produto> findByAtivoTrueAndNomeContainingIgnoreCaseOrderByNomeAsc(String termo);
}
