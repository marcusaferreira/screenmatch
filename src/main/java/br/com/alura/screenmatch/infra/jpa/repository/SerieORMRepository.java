package br.com.alura.screenmatch.infra.jpa.repository;

import br.com.alura.screenmatch.infra.jpa.orm.SerieORMEntity;
import br.com.alura.screenmatch.model.Categoria;
import br.com.alura.screenmatch.model.Serie;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SerieORMRepository extends JpaRepository<SerieORMEntity, Integer> {
        SerieORMEntity findByTitulo(String titulo);

    Optional<SerieORMEntity> findByTituloContainingIgnoreCase(String titulo);

    List<SerieORMEntity> findByAtoresContainingIgnoreCaseAndAvaliacaoGreaterThanEqual(String ator, Double notaMinima);

    List<SerieORMEntity> findTop5ByOrderByAvaliacaoDesc();

    List<SerieORMEntity> findByGenerosContaining(Categoria categoria);

    List<SerieORMEntity> findByTotalDeTemporadasLessThanEqualAndAvaliacaoGreaterThanEqual(Integer temporada, Double avaliacao);
}
