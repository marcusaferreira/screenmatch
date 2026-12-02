package br.com.alura.screenmatch.infra.jpa.repository;

import br.com.alura.screenmatch.infra.jpa.orm.EpisodioORMEntity;
import br.com.alura.screenmatch.infra.jpa.orm.SerieORMEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;


public interface EpisodioORMRepository extends JpaRepository<EpisodioORMEntity, Long> {
    List<EpisodioORMEntity> findAllBySerie(SerieORMEntity serieORM);
}
