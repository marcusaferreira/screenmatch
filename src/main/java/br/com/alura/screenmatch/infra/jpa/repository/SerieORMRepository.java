package br.com.alura.screenmatch.infra.jpa.repository;

import br.com.alura.screenmatch.infra.jpa.orm.EpisodioORMEntity;
import br.com.alura.screenmatch.infra.jpa.orm.SerieORMEntity;
import br.com.alura.screenmatch.model.Categoria;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface SerieORMRepository extends JpaRepository<SerieORMEntity, Integer> {
        SerieORMEntity findByTitulo(String titulo);

    Optional<SerieORMEntity> findByTituloContainingIgnoreCase(String titulo);

    List<SerieORMEntity> findByAtoresContainingIgnoreCaseAndAvaliacaoGreaterThanEqual(String ator, Double notaMinima);

    List<SerieORMEntity> findTop5ByOrderByAvaliacaoDesc();

    List<SerieORMEntity> findByGenerosContaining(Categoria categoria);

    @Query("SELECT s FROM SerieORMEntity s WHERE s.totalDeTemporadas <= :temporadas AND s.avaliacao >= :avaliacao order by s.avaliacao desc")
    List<SerieORMEntity> searchByTemporadasAndAvaliacao(Integer temporadas, Double avaliacao);

    @Query("select e FROM SerieORMEntity s JOIN s.episodios e WHERE e.titulo ILIKE CONCAT('%', :trechoTitulo, '%')")
    List<EpisodioORMEntity> searchByTituloEpisodioContainingIgnoreCase(String trechoTitulo);
}
