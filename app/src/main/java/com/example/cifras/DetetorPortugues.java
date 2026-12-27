package com.example.cifras;

import android.content.Context;
import java.io.BufferedReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

public class DetetorPortugues {

    // Cada letra explicada por uma palavra vale UNIDADE; a popularidade das letras
    // (no máximo 1463 por letra) soma menos de 1% disso, por isso só desempata.
    private static final long UNIDADE = 150_000;
    // Letras "por explicar" somadas a todos os textos, para que um texto curto
    // não ganhe só por conter uma palavra por acaso (ex: "PORR" no Passa Melros).
    private static final int DESCONTO_TEXTO_CURTO = 5;

    private Set<String> palavras;
    private Set<String> palavrasSemAcentos = new HashSet<>(); // índice usado pelo score
    private int maiorPalavra = 0;
    private Map<Character,Double> letras;
    private String ficheiro;
    private Boolean modificou = false;
    private Context context;

    public DetetorPortugues(Context context, String ficheiro){
        this.init();
        this.context = context.getApplicationContext();
        this.ficheiro = ficheiro;
        try {
            // Tentar ler do armazenamento interno primeiro
            java.io.File internalFile = new java.io.File(this.context.getFilesDir(), this.ficheiro);
            if (internalFile.exists()) {
                this.carregarDicionario(new java.io.FileInputStream(internalFile));
            } else {
                // Primeira vez: ler dos assets
                InputStream is = this.context.getAssets().open(this.ficheiro);
                this.carregarDicionario(is);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public DetetorPortugues(InputStream inputStream){
        this.init();
        this.carregarDicionario(inputStream);
    }

    private void init(){
        this.palavras = new TreeSet<>();
        this.letras = new HashMap<>();
        this.letras.put('a',14.63);
        this.letras.put('b',1.04);
        this.letras.put('c',3.88);
        this.letras.put('d',4.99);
        this.letras.put('e',12.57);
        this.letras.put('f',1.02);
        this.letras.put('g',1.30);
        this.letras.put('h',1.28);
        this.letras.put('i',6.18);
        this.letras.put('j',0.40);
        this.letras.put('k',0.02);
        this.letras.put('l',2.78);
        this.letras.put('m',4.74);
        this.letras.put('n',5.05);
        this.letras.put('o',10.73);
        this.letras.put('p',2.52);
        this.letras.put('q',1.20);
        this.letras.put('r',6.53);
        this.letras.put('s',7.81);
        this.letras.put('t',4.34);
        this.letras.put('u',4.63);
        this.letras.put('v',1.67);
        this.letras.put('w',0.01);
        this.letras.put('x',0.21);
        this.letras.put('y',0.01);
        this.letras.put('z',0.47);
    }

    public void carregarDicionario(InputStream inputStream) {
        if (inputStream == null) return;
        try {
            BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream));
            String linha;
            while ((linha = reader.readLine()) != null) {
                palavras.add(linha.trim().toLowerCase());
            }
            reader.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
        this.atualizaIndice();
    }

    public void updateFicheiro(){
        if(this.modificou) {
            try {
                java.io.File internalFile = new java.io.File(this.context.getFilesDir(), this.ficheiro);
                FileWriter writer = new FileWriter(internalFile, false);
                for (String pal : this.palavras)
                    writer.write(pal + "\n");
                writer.close();
            } catch (IOException e) {
                throw new RuntimeException(e);
            } finally {
                this.modificou = false;
            }
        }
    }

    /** Separa o texto por espaços e remove tudo o que não for letra. */
    private List<String> separaPalavras(String texto){
        List<String> resultado = new ArrayList<>();
        for (String p : texto.toLowerCase().split("\\s+")) {
            String limpa = p.replaceAll("[^a-záàâãéèêíïóôõöúçñ]", "");
            if (!limpa.isEmpty()) resultado.add(limpa);
        }
        return resultado;
    }

    public void addPalavra(String pal){
        this.modificou=true;
        this.palavras.addAll(this.separaPalavras(pal));
        this.atualizaIndice();
    }

    public void removePalavra(String pal){
        this.modificou=true;
        this.separaPalavras(pal).forEach(this.palavras::remove);
        this.atualizaIndice();
    }

    public boolean ePalavraPortuguesa(String palavra) {
        if (palavras.isEmpty()) return false;
        return palavras.contains(palavra.toLowerCase());
    }

    private static String semAcentos(String texto){
        String minusculas = texto.toLowerCase();
        for (int i = 0; i < minusculas.length(); i++) {
            if (minusculas.charAt(i) > 127) {
                return Normalizer.normalize(minusculas, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
            }
        }
        return minusculas;
    }

    private void atualizaIndice(){
        Set<String> indice = new HashSet<>();
        int maior = 0;
        for (String p : this.palavras) {
            // Palavras de uma letra não provam nada: qualquer texto as contém
            if (p.length() < 2) continue;
            String limpa = semAcentos(p);
            indice.add(limpa);
            maior = Math.max(maior, limpa.length());
        }
        this.palavrasSemAcentos = indice;
        this.maiorPalavra = maior;
    }

    /**
     * Divide o texto na melhor combinação de palavras conhecidas, sem sobreposições.
     * Cada palavra vale (letras - 1): várias palavras somam, mas uma palavra longa
     * vale mais do que as mesmas letras partidas em palavras curtas.
     */
    private long pontosPalavra(String palavra){
        int n = palavra.length();
        long[] melhor = new long[n + 1]; // melhor[i] = máximo para as primeiras i letras
        long popularidade = 0;
        for (int i = 1; i <= n; i++) {
            popularidade += Math.round(this.letras.get(palavra.charAt(i - 1)) * 100);
            melhor[i] = melhor[i - 1];
            for (int j = Math.max(0, i - this.maiorPalavra); j <= i - 2; j++) {
                long pontos = melhor[j] + (i - j - 1) * UNIDADE;
                if (pontos > melhor[i] && this.palavrasSemAcentos.contains(palavra.substring(j, i))) {
                    melhor[i] = pontos;
                }
            }
        }
        return melhor[n] + popularidade;
    }

    /**
     * Avalia o quanto o texto parece português, de 0 a cerca de 1, em proporção
     * do seu comprimento. Ignora acentos, maiúsculas e pontuação.
     */
    public double ratingFrase(String texto) {
        String limpo = semAcentos(texto);
        long pontos = 0;
        int total = 0;
        int inicio = -1;
        for (int i = 0; i <= limpo.length(); i++) {
            char c = i < limpo.length() ? limpo.charAt(i) : ' ';
            if (c >= 'a' && c <= 'z') {
                if (inicio < 0) inicio = i;
                total++;
                continue;
            }
            if (inicio >= 0) {
                pontos += this.pontosPalavra(limpo.substring(inicio, i));
                inicio = -1;
            }
            // Números e '&' (símbolo por decifrar) contam como texto por explicar
            if (Character.isDigit(c) || c == '&') total++;
        }
        return total == 0 ? 0 : (double) pontos / (UNIDADE * (total + DESCONTO_TEXTO_CURTO));
    }

}
