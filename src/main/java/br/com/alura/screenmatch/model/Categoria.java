package br.com.alura.screenmatch.model;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

public enum Categoria {

    COMEDIA("Comedy", "Comédia"),
    DRAMA("Drama", "Drama"),
    AVENTURA("Adventure", "Aventura"),
    FANTASIA("Fantasy", "Fantasia"),
    TERROR("Horror", "Terror"),
    ACAO("Action", "Ação"),
    ROMANCE("Romance", "Romance"),
    SUSPENSE("Thriller", "Suspense"),
    ANIMACAO("Animation", "Animação"),
    DOCUMENTARIO("Documentary", "Documentário"),
    MUSICAL("Musical", "Musical"),
    FICCAO_CIENTIFICA("Science Fiction", "Ficção Científica"),
    GUERRA("War", "Guerra"),
    BIOGRAFIA("Biography", "Biografia"),
    MISTERIO("Mystery", "Mistério"),
    CRIME("Crime", "Crime"),
    HISTORICO("History", "Histórico"),
    WESTERN("Western", "Western"),
    FAMILIA("Family", "Família"),
    MUSICAL_DANCA("Musical & Dance", "Musical & Dança"),
    FILME_NOIR("Film-Noir", "Filme Noir"),
    ESPIONAGEM("Spy", "Espionagem"),
    ESPORTE("Sport", "Esporte"),
    COMEDIA_ROMANTICA("Romantic Comedy", "Comédia Romântica"),
    COMEDIA_DRAMATICA("Dramedy", "Comédia Dramática"),
    COMEDIA_DE_ACAO("Action Comedy", "Comédia de Ação"),
    COMEDIA_DE_AVENTURA("Adventure Comedy", "Comédia de Aventura"),
    COMEDIA_DE_FICCAO_CIENTIFICA("Science Fiction Comedy", "Comédia de Ficção Científica"),
    COMEDIA_DE_TERROR("Horror Comedy", "Comédia de Terror"),
    COMEDIA_DE_MISTERIO("Mystery Comedy", "Comédia de Mistério"),
    COMEDIA_DE_GUERRA("War Comedy", "Comédia de Guerra"),
    COMEDIA_DE_MUSICAL("Musical Comedy", "Comédia Musical"),
    COMEDIA_DE_ANIMACAO("Animation Comedy", "Comédia de Animação"),
    CURTA("Short", "Curta");

    final String categoriaOmdb;
    final String categoriaExibicao;

    Categoria(String categoriaOmdb, String categoriaExibicao) {
        this.categoriaOmdb = categoriaOmdb;
        this.categoriaExibicao = categoriaExibicao;
    }

    public static Categoria fromString(String text) {
        for (Categoria categoria : Categoria.values()) {
            if (categoria.categoriaOmdb.equalsIgnoreCase(text)) {
                return categoria;
            }
        }
        throw new IllegalArgumentException("Nenhuma categoria encontrada para a string fornecida: " + text);
    }

    public static Categoria fromCategoriaExibicao(String text) {
        for (Categoria categoria : Categoria.values()) {
            if (categoria.categoriaExibicao.equalsIgnoreCase(text)) {
                return categoria;
            }
        }
        throw new IllegalArgumentException("Nenhuma categoria encontrada para a string fornecida: " + text);
    }
}


