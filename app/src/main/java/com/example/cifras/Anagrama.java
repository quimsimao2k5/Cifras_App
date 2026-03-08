package com.example.cifras;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Anagrama extends Cifra{

    private DetetorPortugues detetor;
    private static final String ALFABETO = "abcdefghijklmnopqrstuvwxyz";
    private static final Map<Character, List<Character>> CAMINHOS_VALIDOS = new HashMap<>();
    private static final long MAX_PERMUTACOES = 100000; // Limite para evitar travamento
    private long permutacoesGeradas = 0;

    static {
        CAMINHOS_VALIDOS.put('a', createList("abcdfghjklmnopqrstvwxyz "));
        CAMINHOS_VALIDOS.put('b', createList("aeioulrs"));
        CAMINHOS_VALIDOS.put('c', createList("aeiouhr"));
        CAMINHOS_VALIDOS.put('d', createList("aeiouv"));
        CAMINHOS_VALIDOS.put('e', createList("bcdfghjklmnopqrstvwxyz "));
        CAMINHOS_VALIDOS.put('f', createList("aeiouler"));
        CAMINHOS_VALIDOS.put('g', createList("aeiouler"));
        CAMINHOS_VALIDOS.put('h', createList("aeiou"));
        CAMINHOS_VALIDOS.put('i', createList("bcdfghjklmnopqrstvwxyz "));
        CAMINHOS_VALIDOS.put('j', createList("aeiou"));
        CAMINHOS_VALIDOS.put('l', createList("aeiou "));
        CAMINHOS_VALIDOS.put('m', createList("aeiou "));
        CAMINHOS_VALIDOS.put('n', createList("aeiou "));
        CAMINHOS_VALIDOS.put('o', createList("bcdfghjklmnopqrstvwxyz "));
        CAMINHOS_VALIDOS.put('p', createList("aeioulrs"));
        CAMINHOS_VALIDOS.put('q', createList("u"));
        CAMINHOS_VALIDOS.put('r', createList("aeiouaer "));
        CAMINHOS_VALIDOS.put('s', createList("aeiouaertp "));
        CAMINHOS_VALIDOS.put('t', createList("aeiouaer"));
        CAMINHOS_VALIDOS.put('u', createList("bcdfghjklmnopqrstvwxyz "));
        CAMINHOS_VALIDOS.put('v', createList("aeiouler"));
        CAMINHOS_VALIDOS.put('x', createList("aeiou "));
        CAMINHOS_VALIDOS.put('z', createList("aeiou "));
        CAMINHOS_VALIDOS.put('ç', createList("aeiou"));
        CAMINHOS_VALIDOS.put(' ', createList("bcdfghjklmnopqrstvwxyz"));
    }

    private static List<Character> createList(String chars) {
        List<Character> list = new ArrayList<>();
        for (char c : chars.toCharArray()) {
            list.add(c);
        }
        return list;
    }

    public Anagrama(DetetorPortugues detetor){
        this.detetor = detetor;
    }

    @Override
    public String cifra(DadosCifra dados) {
        List<String> ana = Arrays.asList(dados.getMensagem().toUpperCase().split(""));
        Collections.shuffle(ana);
        return String.join("",ana);
    }

    private boolean isVogal(char letra) {
        return "aeiou".indexOf(Character.toLowerCase(letra)) >= 0;
    }

    private boolean isConsoante(char letra) {
        return !isVogal(letra);
    }

    private List<Character> extensions(List<Character> palavraAtual, List<Character> letras) {
        if (palavraAtual.isEmpty()) {
            return new ArrayList<>(letras);
        }

        List<Character> letrasCopy = new ArrayList<>(letras);
        // Remove as letras que já foram usadas
        for (char letra : palavraAtual) {
            letrasCopy.remove(Character.valueOf(letra));
        }

        // Remoção inteligente baseada na última letra
        char lastLetter = Character.toLowerCase(palavraAtual.get(palavraAtual.size() - 1));

        if (isConsoante(lastLetter)) {
            List<Character> validos = CAMINHOS_VALIDOS.getOrDefault(lastLetter, letrasCopy);
            List<Character> result = new ArrayList<>();
            for (char c : letrasCopy) {
                if (validos.contains(c)) {
                    result.add(c);
                }
            }
            return result;
        } else if (isVogal(lastLetter)) {
            if (palavraAtual.size() >= 2) {
                char penultima = Character.toLowerCase(palavraAtual.get(palavraAtual.size() - 2));
                if (isVogal(penultima)) {
                    List<Character> result = new ArrayList<>();
                    for (char c : letrasCopy) {
                        if (isConsoante(c)) {
                            result.add(c);
                        }
                    }
                    return result;
                }
            }
            if ("aiu".indexOf(lastLetter) >= 0) {
                List<Character> validos = CAMINHOS_VALIDOS.getOrDefault(lastLetter, letrasCopy);
                List<Character> result = new ArrayList<>();
                for (char c : letrasCopy) {
                    if (validos.contains(c)) {
                        result.add(c);
                    }
                }
                return result;
            }
        }
        return letrasCopy;
    }

    private void montador(List<Character> palavraAtual, List<Character> total, Map<String, Double> mapa) {
        // Verificar limite de permutações
        if (permutacoesGeradas > MAX_PERMUTACOES) {
            return;
        }

        if (palavraAtual.size() == total.size()) {
            StringBuilder sb = new StringBuilder();
            for (char c : palavraAtual) {
                sb.append(c);
            }
            String palFinal = sb.toString();
            mapa.put(palFinal, detetor.ratingFrase(palFinal));
            permutacoesGeradas++;
            return;
        }

        List<Character> candidatos = extensions(palavraAtual, total);

        for (char cand : candidatos) {
            palavraAtual.add(cand);
            montador(palavraAtual, total, mapa);
            palavraAtual.remove(palavraAtual.size() - 1);
        }
    }

    private String meuMax(Map<String, Double> dic) {
        String[] result = {"Nada"};
        double maxRating = 0.0;
        List<String> palavras = new ArrayList<>();

        for (Map.Entry<String, Double> entry : dic.entrySet()) {
            if (entry.getValue() > maxRating) {
                maxRating = entry.getValue();
                palavras.clear();
                palavras.add(entry.getKey());
            } else if (entry.getValue() == maxRating) {
                palavras.add(entry.getKey());
            }
        }

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < palavras.size(); i++) {
            if (i > 0) sb.append("--");
            sb.append(palavras.get(i));
        }
        return sb.toString();
    }

    private String patrao(String palTotal) {
        Map<String, Double> d = new HashMap<>();
        // Remove espaços e caracteres especiais, mantendo apenas letras
        String limpo = palTotal.replaceAll("[^a-zA-ZáàâãéèêíïóôõöúçñÁÀÂÃÉÈÊÍÏÓÔÕÖÚÇÑ ]", "").toLowerCase();

        if (limpo.isEmpty()) {
            return "Nada";
        }

        // Resetar contador
        permutacoesGeradas = 0;

        List<Character> letras = new ArrayList<>();
        for (char c : limpo.toCharArray()) {
            letras.add(c);
        }
        montador(new ArrayList<>(), letras, d);
        return meuMax(d);
    }

    @Override
    public String decifra(DadosCifra dados) {
        if (dados == null || dados.getMensagem().isEmpty()) {
            return "";
        }
        if (detetor == null) {
            return "Erro: DetetorPortugues não inicializado";
        }

        String mensagem = dados.getMensagem();

        // todo backtracking multithreading
        if (mensagem.length() > 10) {
            return "Mensagem muito longa para Anagrama (máx 10 caracteres)";
        }

        return patrao(mensagem);
    }
}
