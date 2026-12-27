package com.example.cifras;

import android.content.Context;
import java.io.BufferedReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

public class DetetorPortugues {

    private Set<String> palavras;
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
    }

    public void removePalavra(String pal){
        this.modificou=true;
        this.separaPalavras(pal).forEach(this.palavras::remove);
    }

    public boolean ePalavraPortuguesa(String palavra) {
        if (palavras.isEmpty()) return false;
        return palavras.contains(palavra.toLowerCase());
    }

    public String[] esuperPalavra(String palavra){
        if (palavra == null || palavra.isEmpty()) return new String[0];

        String[] counter = new String[2];
        counter[0]="0";
        counter[1]="xxx";
        String alvo = palavra.toLowerCase();
        int tamanho = alvo.length();

        for (int i = 0; i < tamanho; i++) {
            for (int j = i+1; j <=tamanho ; j++) {
                String substring = alvo.substring(i,j);
                if (this.ePalavraPortuguesa(substring)){
                    int max = Math.max(Integer.parseInt(counter[0]),substring.length());
                    if (max == substring.length()){
                        counter[0]=Integer.toString(max);
                        counter[1]=substring;
                    }
                }
            }
        }
        return counter;
    }

    private double simpleRating(String palavra){
        return Arrays.stream(palavra.split(""))
                .mapToDouble(l -> this.letras.getOrDefault(l.toLowerCase().charAt(0),0.0))
                .sum();
    }

    private double ratingPalavra(String word){
        if (ePalavraPortuguesa(word)){
            return word.length()*this.simpleRating(word);
        }
        else {
            String[] best = this.esuperPalavra(word);
            return this.simpleRating(best[1]) * Integer.parseInt(best[0]);
        }
    }

    public double ratingFrase(String texto) {
        String[] words = texto.split("\\s+");
        List<String> wordsCorrigidas = new ArrayList<>();

        for (String p : words) {
            String palavraLimpa = p.replaceAll("[^a-zA-ZáàâãéèêíïóôõöúçñÁÀÂÃÉÈÊÍÏÓÔÕÖÚÇÑ&]", "");
            if(!palavraLimpa.isEmpty()){
                wordsCorrigidas.add(palavraLimpa);
            }
        }
        return wordsCorrigidas.stream().mapToDouble(this::ratingPalavra).sum();
    }

}