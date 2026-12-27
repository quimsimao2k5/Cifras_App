package com.example.cifras;

import android.content.Context;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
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

    // As alterações do utilizador ficam à parte da lista da app, para que uma
    // atualização da lista chegue também a quem já a personalizou.
    private static final String FICHEIRO_ADICIONADAS = "palavrasAdicionadas.txt";
    private static final String FICHEIRO_REMOVIDAS = "palavrasRemovidas.txt";
    // Posição das palavras do utilizador na lista por frequência
    private static final int POSICAO_ADICIONADAS = 1000;

    private final Set<String> palavrasBase = new LinkedHashSet<>(); // da mais para a menos frequente
    private final Set<String> adicionadas = new TreeSet<>();
    private final Set<String> removidas = new TreeSet<>();
    private volatile Set<String> palavrasSemAcentos = new HashSet<>(); // índice usado pelo score
    private volatile int maiorPalavra = 0;
    private Map<Character,Double> letras;
    private final File pasta; // onde ficam as alterações do utilizador (null = não gravar)
    private boolean modificou = false;

    public DetetorPortugues(Context context, String ficheiro){
        this(abreAsset(context, ficheiro), context.getApplicationContext().getFilesDir());
    }

    public DetetorPortugues(InputStream inputStream){
        this(inputStream, null);
    }

    DetetorPortugues(InputStream inputStream, File pasta){
        this.init();
        this.pasta = pasta;
        lePalavras(inputStream, this.palavrasBase);
        if (pasta != null) {
            lePalavras(abreFicheiro(new File(pasta, FICHEIRO_ADICIONADAS)), this.adicionadas);
            lePalavras(abreFicheiro(new File(pasta, FICHEIRO_REMOVIDAS)), this.removidas);
        }
        this.atualizaIndice();
    }

    private static InputStream abreAsset(Context context, String ficheiro){
        try {
            return context.getAssets().open(ficheiro);
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    private static InputStream abreFicheiro(File ficheiro){
        try {
            return ficheiro.exists() ? new FileInputStream(ficheiro) : null;
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    private void init(){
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

    private static void lePalavras(InputStream inputStream, Collection<String> destino) {
        if (inputStream == null) return;
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8))) {
            String linha;
            while ((linha = reader.readLine()) != null) {
                String palavra = linha.trim().toLowerCase();
                if (!palavra.isEmpty()) destino.add(palavra);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static void gravaPalavras(File ficheiro, Collection<String> palavras) throws IOException {
        try (Writer writer = new OutputStreamWriter(new FileOutputStream(ficheiro), StandardCharsets.UTF_8)) {
            for (String pal : palavras) writer.write(pal + "\n");
        }
    }

    /** Grava as palavras que o utilizador adicionou ou removeu, se houver alterações. */
    public void updateFicheiro(){
        if (!this.modificou || this.pasta == null) return;
        try {
            gravaPalavras(new File(this.pasta, FICHEIRO_ADICIONADAS), this.adicionadas);
            gravaPalavras(new File(this.pasta, FICHEIRO_REMOVIDAS), this.removidas);
        } catch (IOException e) {
            throw new RuntimeException(e);
        } finally {
            this.modificou = false;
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

    public synchronized void addPalavra(String pal){
        this.modificou = true;
        for (String p : this.separaPalavras(pal)) {
            this.removidas.remove(p);
            if (!this.palavrasBase.contains(p)) this.adicionadas.add(p);
        }
        this.atualizaIndice();
    }

    public synchronized void removePalavra(String pal){
        this.modificou = true;
        for (String p : this.separaPalavras(pal)) {
            this.adicionadas.remove(p);
            if (this.palavrasBase.contains(p)) this.removidas.add(p);
        }
        this.atualizaIndice();
    }

    public boolean ePalavraPortuguesa(String palavra) {
        String p = palavra.toLowerCase();
        return this.adicionadas.contains(p) || (this.palavrasBase.contains(p) && !this.removidas.contains(p));
    }

    /** Palavras que o utilizador acrescentou à lista da app. */
    public synchronized List<String> palavrasAdicionadas(){
        return new ArrayList<>(this.adicionadas);
    }

    /** Palavras da lista da app que o utilizador removeu. */
    public synchronized List<String> palavrasRemovidas(){
        return new ArrayList<>(this.removidas);
    }

    /** Todas as palavras conhecidas, da mais para a menos frequente. */
    public synchronized List<String> palavrasPorFrequencia(){
        List<String> todas = new ArrayList<>(this.palavrasBase);
        todas.removeAll(this.removidas);
        todas.addAll(Math.min(POSICAO_ADICIONADAS, todas.size()), this.adicionadas);
        return todas;
    }

    /** Passa a minúsculas e tira os acentos: "Coração" fica "coracao". */
    static String semAcentos(String texto){
        StringBuilder sb = new StringBuilder(texto.length());
        for (char c : texto.toLowerCase().toCharArray()) {
            switch (c) {
                case 'á': case 'à': case 'â': case 'ã': case 'ä': sb.append('a'); break;
                case 'é': case 'è': case 'ê': case 'ë': sb.append('e'); break;
                case 'í': case 'ì': case 'î': case 'ï': sb.append('i'); break;
                case 'ó': case 'ò': case 'ô': case 'õ': case 'ö': sb.append('o'); break;
                case 'ú': case 'ù': case 'û': case 'ü': sb.append('u'); break;
                case 'ç': sb.append('c'); break;
                case 'ñ': sb.append('n'); break;
                default:
                    // Ignora acentos escritos como carácter separado
                    if (c < '\u0300' || c > '\u036f') sb.append(c);
            }
        }
        return sb.toString();
    }

    private void atualizaIndice(){
        Set<String> indice = new HashSet<>();
        int maior = 0;
        for (String p : this.palavrasPorFrequencia()) {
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
