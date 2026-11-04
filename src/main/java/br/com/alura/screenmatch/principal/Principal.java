package br.com.alura.screenmatch.principal;

import br.com.alura.screenmatch.infra.jpa.orm.EpisodioORMEntity;
import br.com.alura.screenmatch.infra.jpa.orm.SerieORMEntity;
import br.com.alura.screenmatch.infra.jpa.repository.EpisodioORMRepository;
import br.com.alura.screenmatch.infra.jpa.repository.SerieORMRepository;
import br.com.alura.screenmatch.model.DadosSerie;
import br.com.alura.screenmatch.model.DadosTemporada;
import br.com.alura.screenmatch.model.Episodio;
import br.com.alura.screenmatch.model.Serie;
import br.com.alura.screenmatch.service.ConsumoAPI;
import br.com.alura.screenmatch.service.ConverteDados;
import org.jspecify.annotations.Nullable;

import java.util.*;
import java.util.logging.Logger;
import java.util.stream.Collectors;

public class Principal {

    private final Scanner leitura = new Scanner(System.in);
    private final ConsumoAPI consumoAPI = new ConsumoAPI();
    private final ConverteDados conversor = new ConverteDados();

    private static final String OMDB_API_URL = "http://www.omdbapi.com/";
    private static final Logger logger = Logger.getLogger(Principal.class.getName());
    private final @Nullable String omdbApiKey;

    Serie serie = null;

    private final SerieORMRepository serieORMRepository;
    private final EpisodioORMRepository episodioORMRepository;

    public Principal(@Nullable String omdbApiKey, SerieORMRepository serieORMRepository, EpisodioORMRepository episodioORMRepository) {
        this.omdbApiKey = omdbApiKey;
        this.serieORMRepository = serieORMRepository;
        this.episodioORMRepository = episodioORMRepository;
    }

    public void exibeMenu() {
        IO.println("Bem-vindo ao ScreenMatch!");

        List<Serie> series = new ArrayList<>();
        List<Episodio> episodios = new ArrayList<>();

        var itemMenu = 0;
        do {
            IO.println("");
            IO.println("Menu:");
            IO.println("1 - Buscar Série");
            IO.println("2 - Listar Séries");
            IO.println("3 - Selecionar Série");
            IO.println("4 - Buscar Episódios");
            IO.println("5 - Exibir episódios");
            IO.println("6 - Exibir episódios com melhor avaliação");
            IO.println("7 - Exibir episódios a partir de uma data");
            IO.println("8 - Exibir estatísticas da série");
            IO.println("0 - Sair");
            try {
                itemMenu = leitura.nextInt();
            } catch (InputMismatchException _) {
                logger.warning("Entrada inválida. Por favor, digite um número.");
                leitura.nextLine(); // Limpa o buffer do scanner
                continue; // Volta para o início do loop
            }
            leitura.nextLine(); // Limpa o buffer do scanner

            switch (itemMenu) {
                case 1 -> buscarDadosSeriesNaWeb(series);
                case 2 -> listarSeries(series);
                case 3 -> selecionarSerie(series);
                case 4 -> buscarEpisodios(episodios);
                case 5 -> exibirEpisodios(episodios);
                case 6 -> exibirTop5EpisodiosPorAvaliacao(episodios);
                case 7 -> exibirEpisodiosAPartirDaDataInformada(episodios);
                case 8 -> exibirEstatisticas(episodios);
                case 0 -> IO.println("Saindo...");
                default -> logger.warning("Opção inválida. Tente novamente.");
            }
        } while (itemMenu != 0);

    }

    private void selecionarSerie(List<Serie> series) {
        if (series.isEmpty()) {
            logger.warning("Nenhuma série encontrada. Buscando séries na base de dados local...");
            listarSeries(series);
        }

        IO.println("Selecione a série desejada:");
        for (int i = 0; i < series.size(); i++) {
            IO.println((i + 1) + " - " + series.get(i));
        }

        int opcaoSerie = leitura.nextInt();
        leitura.nextLine(); // Limpa o buffer do scanner

        if (opcaoSerie < 1 || opcaoSerie > series.size()) {
            logger.warning("Opção inválida. Retornando ao menu principal.");
            return;
        }

        serie = series.get(opcaoSerie - 1);
        IO.println("Série selecionada: " + serie.getTitulo());
    }

    private void listarSeries(List<Serie> series) {
        series.clear();
        List<Serie> seriesORM = serieORMRepository.findAll().stream()
                .map(SerieORMEntity::toSerie)
                .toList();

        IO.println("");
        IO.println("Séries buscadas:");
        seriesORM.forEach(serie -> IO.println(serie.toString()));
        series.addAll(seriesORM);
    }

    private void buscarDadosSeriesNaWeb(List<Serie> series) {
        IO.println("Digite o nome da série para buscar informações sobre ela:");
        String nomeSerie = leitura.nextLine();

        var json = consumoAPI.obterDados(OMDB_API_URL + "?t=" + nomeSerie.replace(" ", "+") + "&apikey=" + omdbApiKey);
        IO.println(json);

        DadosSerie dadosSerie = conversor.obterDados(json, DadosSerie.class);
        Serie serieEncontrada = new Serie(dadosSerie);

        IO.println(" Série encontrada: ".concat(serieEncontrada.toString()));

        var serieORM = new SerieORMEntity(serieEncontrada);
        serieORMRepository.save(serieORM);
        series.add(serieEncontrada);
    }

    private void exibirEstatisticas(List<Episodio> episodios) {
        DoubleSummaryStatistics est = episodios.stream()
                .filter(e -> e.getAvaliacao() > 0.0)
                .collect(Collectors.summarizingDouble(Episodio::getAvaliacao));
        IO.println("");
        IO.println("Estatísticas da série:");
        IO.println("Média de avaliação: " + est.getAverage());
        IO.println("Maior avaliação: " + est.getMax());
        IO.println("Menor avaliação: " + est.getMin());
        IO.println("Total de episódios: " + est.getCount());
    }

    private void exibirEpisodiosAPartirDaDataInformada(List<Episodio> episodios) {
        if (validarSerieSelecionadaEEpisodiosPreenchidos(episodios)) return;

        IO.println("");
        IO.println("Digite uma data (no formato YYYY-MM-DD) para exibir os episódios lançados a partir dela:");
        String dataInput = leitura.nextLine();
        episodios.stream()
                .filter(episodio -> episodio.getDataLancamento() != null && episodio.getDataLancamento().isAfter(java.time.LocalDate.parse(dataInput)))
                .sorted(Comparator.comparing(Episodio::getDataLancamento))
                .forEach(IO::println);
    }

    private void exibirTop5EpisodiosPorAvaliacao(List<Episodio> episodios) {
        if (validarSerieSelecionadaEEpisodiosPreenchidos(episodios)) return;

        IO.println("");
        IO.println("Top 5 episódios com melhor avaliação:");
        episodios.stream()
                .sorted(Comparator.comparing(Episodio::getAvaliacao).reversed())
                .limit(5).forEach(episodio -> IO.println(episodio.toString()));
    }

    private void buscarEpisodios(List<Episodio> episodios) {
        if (naoTemSerieSelecionada()) return;

        List<DadosTemporada> temporadas = new ArrayList<>();
        List<EpisodioORMEntity> episodiosORM;

        var serieORM = serieORMRepository.findByTitulo(serie.getTitulo());

        episodiosORM = episodioORMRepository.findAllBySerie(serieORM);

        if (episodiosORM.isEmpty()) {
            buscarEpisodiosNaWeb(temporadas, episodiosORM, serieORM);
        }

        episodios.clear();
        episodios.addAll(episodiosORM.stream()
                .map(EpisodioORMEntity::toEpisodio)
                .toList());
    }

    private void buscarEpisodiosNaWeb(List<DadosTemporada> temporadas, List<EpisodioORMEntity> episodiosORM, SerieORMEntity serieORM) {
        String json;
        for (int i = 1; i <= serie.getTotalDeTemporadas(); i++) {
            json = consumoAPI.obterDados(OMDB_API_URL + "?t=" + serie.getTitulo().replace(" ", "+") + "&Season=" + i + "&apikey=" + omdbApiKey);
            var temporada = conversor.obterDados(json, DadosTemporada.class);
            temporadas.add(temporada);
        }

        episodiosORM.addAll(temporadas.stream()
                .map(dadosTemporada -> dadosTemporada.episodios().stream()
                        .map(dadosEpisodio -> new EpisodioORMEntity(serieORM, dadosTemporada.numero(), dadosEpisodio)).toList())
                .flatMap(List::stream).toList());

        episodioORMRepository.saveAll(episodiosORM);
    }

    private void exibirEpisodios(List<Episodio> episodios) {
        if (validarSerieSelecionadaEEpisodiosPreenchidos(episodios)) return;

        IO.println("");
        IO.println("Episódios da série:");
        episodios.forEach(episodio -> IO.println(episodio.toString()));
    }

    private boolean validarSerieSelecionadaEEpisodiosPreenchidos(List<Episodio> episodios) {
        if (naoTemSerieSelecionada()) return true;
        verificarEpisodiosVaziosCasoVeradeBuscar(episodios);
        return false;
    }

    private void verificarEpisodiosVaziosCasoVeradeBuscar(List<Episodio> episodios) {
        if (episodios.isEmpty()) {
            buscarEpisodios(episodios);
        }
    }

    private boolean naoTemSerieSelecionada() {
        if (serie == null) {
            logger.warning("Nenhuma série selecionada.");
            return true;
        }
        return false;
    }
}
