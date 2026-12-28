package br.com.alura.screenmatch.principal;

import br.com.alura.screenmatch.infra.jpa.orm.EpisodioORMEntity;
import br.com.alura.screenmatch.infra.jpa.orm.SerieORMEntity;
import br.com.alura.screenmatch.infra.jpa.repository.EpisodioORMRepository;
import br.com.alura.screenmatch.infra.jpa.repository.SerieORMRepository;
import br.com.alura.screenmatch.model.*;
import br.com.alura.screenmatch.service.ConsumoAPI;
import br.com.alura.screenmatch.service.ConverteDados;
import org.jspecify.annotations.Nullable;

import java.time.LocalDate;
import java.util.*;
import java.util.logging.Logger;
import java.util.stream.Collectors;

public class Principal {

    private final Scanner leitura = new Scanner(System.in);
    private final ConsumoAPI consumoAPI = new ConsumoAPI();
    private final ConverteDados conversor = new ConverteDados();

    private static final String OMDB_API_URL = "https://www.omdbapi.com/";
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
            IO.println("4 - Buscar Série por Título");
            IO.println("5 - Buscar Série por ator");
            IO.println("6 - Top 5 Séries com melhor avaliação");
            IO.println("7 - Buscar Séries por Categoria");
            IO.println("8 - Buscar Séris por número de temporadas e avaliação mínima");
            IO.println("9 - Buscar Episódios por trecho do título");
            IO.println("10 - Buscar Top 5 episódios com melhor avaliação");
            IO.println("11 - Buscar episódios da série por data de lançamento");
            IO.println("12 - Exibir estatísticas da série");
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
                case 4 -> buscarSeriePorTitulo();
                case 5 -> buscarSeriePorAtor();
                case 6 -> buscarTop5SeriesPorAvaliacao();
                case 7 -> buscarSeriesPorCategoria();
                case 8 -> buscarSeriesPorNumeroDeTemporadasEAvaiacaoMinima();
                case 9 -> buscarEpisodiosPorTrechoDoTitulo();
                case 10 -> buscarTop5EpisodiosPorAvaliacao();
                case 11 -> buscarEpisodiosPorDataDeLancamento();
                case 12 -> exibirEstatisticas();
                case 0 -> IO.println("Saindo...");
                default -> logger.warning("Opção inválida. Tente novamente.");
            }
        } while (itemMenu != 0);

    }

    private void buscarEpisodiosPorDataDeLancamento() {
        if (naoTemSerieSelecionada()) {
            buscarSeriePorTitulo();
            if (serie != null) {
                buscarEpisodiosPorDataDeLancamento();
            }
        }else {
            IO.println("Digite uma data (no formato YYYY-MM-DD) para exibir os episódios lançados a partir dela:");
            String dataInput = leitura.nextLine();
            if (dataInput.isBlank()) {
                logger.warning("Data inválida. Por favor, tente novamente.");
                return;
            }
            if (dataInput.length() != 10 || !dataInput.matches("\\d{4}-\\d{2}-\\d{2}")) {
                logger.warning("Data inválida. Por favor, tente novamente.");
                return;
            }

            List<Episodio> episodios = episodioORMRepository.findAllBySerieTituloAndDataLancamentoAfter(serie.getTitulo(), LocalDate.parse(dataInput))
                    .stream()
                    .map(EpisodioORMEntity::toEpisodio)
                    .toList();
            if (episodios.isEmpty()) {
                if (!episodioORMRepository.findAllBySerie(serieORMRepository.findByTitulo(serie.getTitulo())).isEmpty()) {
                    logger.warning("Nenhum episódio encontrado para a data informada.");
                    return;
                }
                logger.warning("Nenhum episódio encontrado para a série selecionada.");
                logger.info("Deseja buscar dados na web? (S/N)");
                String resposta = leitura.nextLine();
                if (resposta.equalsIgnoreCase("S")) {
                    buscarEpisodios(new ArrayList<>());
                    buscarEpisodiosPorDataDeLancamento(); // Chama o método novamente após buscar os episódios
                }
            } else {
                IO.println("Episódios lançados a partir de " + dataInput + " da série " + serie.getTitulo() + ":");
                episodios.forEach(episodio -> IO.println(episodio.toString()));
            }
        }
    }

    private void buscarTop5EpisodiosPorAvaliacao() {
        if (naoTemSerieSelecionada()) {
            buscarSeriePorTitulo();
            buscarTop5EpisodiosPorAvaliacao(); // Chama o método novamente após selecionar a série
        }else {
            List <Episodio> episodios = episodioORMRepository.top5EpisodiosPorSerieEAvaliacao(serie.getTitulo())
                    .stream()
                    .map(EpisodioORMEntity::toEpisodio)
                    .toList();
            if (episodios.isEmpty()) {
                logger.warning("Nenhum episódio encontrado para a série selecionada.");
                logger.info("Deseja buscar dados na web? (S/N)");
                String resposta = leitura.nextLine();
                if (resposta.equalsIgnoreCase("S")) {
                    buscarEpisodios(new ArrayList<>());
                    buscarTop5EpisodiosPorAvaliacao(); // Chama o método novamente após buscar os episódios
                }
            } else {
                IO.println("Top 5 episódios com melhor avaliação da série " + serie.getTitulo() + ":");
                episodios.forEach(episodio -> IO.println(episodio.toString()));
            }
        }
    }

    private void buscarEpisodiosPorTrechoDoTitulo() {
        IO.println("Digite um trecho do título do episódio que deseja buscar:");
        String trechoTitulo = leitura.nextLine();
        List<Episodio> episodiosEncontrados = serieORMRepository.searchByTituloEpisodioContainingIgnoreCase(trechoTitulo)
                .stream()
                .map(EpisodioORMEntity::toEpisodio)
                .toList();

        if (episodiosEncontrados.isEmpty()) {
            logger.warning("Nenhum episódio encontrado com o trecho do título informado.");
        } else {
            IO.println("Episódios encontrados:");
            episodiosEncontrados.forEach(episodio -> IO.println(episodio.toString()));
        }

    }

    private void buscarSeriesPorNumeroDeTemporadasEAvaiacaoMinima() {
        IO.println("Digite o número máximo de temporadas que deseja buscar:");
        int numeroDeTemporadas;
        double avaliacaoMinima;
        try {
            numeroDeTemporadas = leitura.nextInt();
            IO.println("Digite a avaliação mínima que deseja filtrar:");
            avaliacaoMinima = leitura.nextDouble();
        } catch (InputMismatchException e) {
            logger.warning("Entrada inválida. Por favor, digite valores numéricos.");
            leitura.nextLine();
            return;
        }
        leitura.nextLine(); // Limpa o buffer do scanner
        List<Serie> series = serieORMRepository.searchByTemporadasAndAvaliacao(numeroDeTemporadas, avaliacaoMinima)
                .stream()
                .map(SerieORMEntity::toSerie)
                .toList();
        if (series.isEmpty()) {
            logger.warning("Nenhuma série encontrada com os critérios informados.");
        } else {
            IO.println("Séries encontradas:");
            series.forEach(serie -> IO.println(serie.getTitulo() + " - Temporadas: " + serie.getTotalDeTemporadas() + " - Avaliação: " + serie.getAvaliacao()));
        }
    }

    private void buscarSeriesPorCategoria() {
        IO.println("Digite a categoria que deseja buscar:");
        String categoriaInput = leitura.nextLine();
        try {
            Categoria categoria = Categoria.fromCategoriaExibicao(categoriaInput);
            List<Serie> seriesPorCategoria = serieORMRepository.findByGenerosContaining(categoria)
                    .stream()
                    .map(SerieORMEntity::toSerie)
                    .toList();
            if (seriesPorCategoria.isEmpty()) {
                logger.warning("Nenhuma série encontrada para a categoria informada.");
            } else {
                IO.println("Séries encontradas:");
                seriesPorCategoria.forEach(serie -> IO.println(serie.toString()));
            }
        } catch (IllegalArgumentException e) {
            logger.warning("Categoria inválida. Por favor, tente novamente.");
        }
    }

    private void buscarTop5SeriesPorAvaliacao() {
        List<Serie> top5Series = serieORMRepository.findTop5ByOrderByAvaliacaoDesc()
                .stream()
                .map(SerieORMEntity::toSerie)
                .toList();
        if (top5Series.isEmpty()) {
            logger.warning("Nenhuma série encontrada.");
        } else {
            IO.println("Top 5 Séries com melhor avaliação:");
            top5Series.forEach(serie -> IO.println(serie.getTitulo() + " - Avaliação: " + serie.getAvaliacao()));
        }
    }

    private void buscarSeriePorAtor() {
        IO.println("Digite o nome do ator que deseja buscar:");
        String ator = leitura.nextLine();
        IO.println("Qual a nota mínima que deseja filtrar? (Digite 0 para não filtrar por nota)");
        double notaMinima = leitura.nextDouble();
        leitura.nextLine(); // Limpa o buffer do scanner
        List<Serie> seriesPorAtor = serieORMRepository.findByAtoresContainingIgnoreCaseAndAvaliacaoGreaterThanEqual(ator, notaMinima).stream()
                .map(SerieORMEntity::toSerie)
                .toList();
        if (seriesPorAtor.isEmpty()) {
            logger.warning("Nenhuma série encontrada com o ator informado.");
        } else {
            IO.println("Séries encontradas:");
            seriesPorAtor.forEach(serie -> IO.println(serie.toString()));
        }
    }

    private void buscarSeriePorTitulo() {
        IO.println("Digite o título da série que deseja buscar:");
        String titulo = leitura.nextLine();
        Serie serieEncontrada = serieORMRepository.findByTituloContainingIgnoreCase(titulo).map(SerieORMEntity::toSerie).orElse(null);
        if (serieEncontrada == null) {
            logger.warning("Nenhuma série encontrada com o título informado.");
        } else {
            IO.println("Série encontrada:");
            IO.println(serieEncontrada.toString());
            serie = serieEncontrada; // Atualiza a série selecionada
        }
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

    private void exibirEstatisticas() {
        if (naoTemSerieSelecionada()) {
            logger.warning("Nenhuma série selecionada. Por favor, selecione uma série primeiro.");
            return;
        }
        List<Episodio> episodios = episodioORMRepository.findAllBySerie(serieORMRepository.findByTitulo(serie.getTitulo()))
                .stream()
                .map(EpisodioORMEntity::toEpisodio)
                .toList();
        if (episodios.isEmpty()) {
            logger.warning("Nenhum episódio encontrado para a série selecionada.");
            logger.info("Deseja buscar dados na web? (S/N)");
            String resposta = leitura.nextLine();
            if (resposta.equalsIgnoreCase("S")) {
                buscarEpisodios(new ArrayList<>());
                exibirEstatisticas(); // Chama o método novamente após buscar os episódios
            }
            return;
        }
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
