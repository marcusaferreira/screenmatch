package br.com.alura.screenmatch.infra.jpa.repository;

import br.com.alura.screenmatch.infra.jpa.orm.EpisodioORMEntity;
import br.com.alura.screenmatch.infra.jpa.orm.SerieORMEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;


public interface EpisodioORMRepository extends JpaRepository<EpisodioORMEntity, Long> {
    List<EpisodioORMEntity> findAllBySerie(SerieORMEntity serieORM);

    @Query("SELECT e FROM EpisodioORMEntity e WHERE e.serie.titulo = :serie ORDER BY e.avaliacao DESC limit 5")
    List<EpisodioORMEntity> top5EpisodiosPorSerieEAvaliacao(String serie);

    Collection<EpisodioORMEntity> findAllBySerieTituloAndDataLancamentoAfter(String titulo, LocalDate dataLancamento);
}
