package com.example.cifras;

import android.content.Context;
import android.view.Display;

import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

public class Model {
    private static Model instance;

    private Map<String,Cifra> cifras;
    public Set<String> chaveiros;

    private static final String SEPARADOR = " // "; // entre a mensagem e a cifra usada, no botão mágico

    private DetetorPortugues detetor;
    private Anagrama anagrama;

    public static Model getInstance(Context context) {
        if (instance == null) {
            instance = new Model(context);
        }
        return instance;
    }

    public static Model getInstance() {
        return instance;
    }

    public Model(Context context){
        this.detetor = new DetetorPortugues(context,"palavrasTugas.txt");
        this.init();
    }

    public Model(DetetorPortugues det){
        this.detetor=det;
        this.init();
    }

    private void init(){
        this.cifras = new HashMap<>();
        this.anagrama = new Anagrama(detetor);
        this.cifras.put("Anagrama", this.anagrama);
        this.cifras.put("Alfabeto Invertido",new CifraAlfaInvertido());
        this.cifras.put("Alfabeto Transposto", new CifraAlfaTrans());
        this.cifras.put("Caracol", new CifraCaracol());
        this.cifras.put("Caranguejo", new CifraCarangueijo());
        this.cifras.put("Data", new CifraData());
        this.cifras.put("Horizontal", new CifraHorizontal());
        this.cifras.put("Metades", new CifraMetades());
        this.cifras.put("Numeral", new CifraNumeral());
        this.cifras.put("Palavra Chave", new CifraPalavraChave());
        this.cifras.put("Passa Melros", new CifraPassaMelros());
        this.cifras.put("Romano Árabe", new CifraRomanoArabe());
        this.cifras.put("Vertical", new CifraVertical());
        this.chaveiros = new HashSet<>();
        for (Map.Entry<String,Cifra> entry:this.cifras.entrySet()){
            if (entry.getValue() instanceof Chaveiro){
                this.chaveiros.add(entry.getKey());
            }
        }
    }

    public String cifra(DadosCifra dados){
        String tipo = dados.getTipo();
        String mensagem = dados.getMensagem();
        String chave = dados.getChave();
        String direcao = dados.getDirecao();

        Cifra algoritmo = this.cifras.get(tipo);
        if (algoritmo == null || tipo.isEmpty()){
            return "Escolha uma cifra válida";
        } else if (mensagem.isEmpty()) {
            return "Mensagem Vazia";
        } else if (this.chaveiros.contains(tipo) && chave.isEmpty()) {
            return "Chave Vazia";
        } else if ((tipo.equals("Vertical") || tipo.equals("Horizontal")) && direcao.isEmpty()) {
            return "Escolha uma direção";
        }
        DadosCifra dadosLimpos = new DadosCifra(mensagem,chave,direcao);
        return algoritmo.cifra(dadosLimpos);
    }

    public String decifra(DadosCifra dados){
        String tipo = dados.getTipo();
        String mensagem = dados.getMensagem();
        String chave = dados.getChave();
        String direcao = dados.getDirecao();

        Cifra algoritmo = this.cifras.get(tipo);
        if (algoritmo == null || tipo.isEmpty()){
            return "Escolha uma cifra válida";
        } else if (mensagem.isEmpty()) {
            return "Mensagem Vazia";
        } else if (this.chaveiros.contains(tipo) && chave.isEmpty()) {
            return "Chave Vazia";
        } else if ((tipo.equals("Vertical") || tipo.equals("Horizontal")) && direcao.isEmpty()) {
            return "Escolha uma direção";
        }
        DadosCifra dadosLimpos = new DadosCifra(mensagem, chave, direcao);
        return algoritmo.decifra(dadosLimpos);
    }

    /**Retorna {@code true} se o {@code algoritmo}
     * necessitar de chave.
     *
     * @return {@code true} if {@code algoritmo} needs a key, otherwise
     * {@code false}
     *
     * @implNote Numeral cipher has optional key, so it also return {@code true}*/
    public boolean isChaveiro(String algoritmo){
        return (this.chaveiros.contains(algoritmo) || algoritmo.equals("Numeral"));
    }

    public boolean isDirectionable(String algoritmo){
        return (algoritmo.equals("Vertical") ||
                algoritmo.equals("Horizontal"));
    }

    public char direcaoSetas(String algoritmo){
        if (this.isDirectionable(algoritmo)){
            if (algoritmo.equals("Vertical")){
                return 'v';
            } else if (algoritmo.equals("Horizontal")) {
                return 'h';
            }
        }
        return ' ';
    }

    /**
     * Para usar no {@code botão mágico}
     */
    public String bestWord(String mensagem){
        Set<String> algoritmosSimples = new HashSet<>(this.cifras.keySet());
        algoritmosSimples.removeAll(this.chaveiros);
        algoritmosSimples.remove("Caracol");
        algoritmosSimples.remove("Anagrama");
        Set<String> chaveirosNew = new HashSet<>(this.chaveiros);
        chaveirosNew.removeAll(Arrays.asList("Data","Palavra Chave"));
        chaveirosNew.add("Numeral");
        Map<String,Double> ratings= new HashMap<>();
        if (!this.cifras.get("Caracol").decifra(new DadosCifra(mensagem)).equals("Comprimento Inválido.")){
            algoritmosSimples.add("Caracol");
        }
        for (String alg:algoritmosSimples){
            String decifrada = this.cifras.get(alg)
                            .decifra(new DadosCifra(mensagem));
            String key = decifrada + " // " + alg;
            ratings.put(key,this.detetor.ratingFrase(decifrada));
        }
        for (String algCha:chaveirosNew){
            switch (algCha){
                case "Alfabeto Transposto":
                    for (char cl = 'B'; cl<='Z'; cl = (char) (cl+1)){
                        String decifrada = this.cifras.get(algCha).decifra(new DadosCifra(mensagem,Character.toString(cl)));
                        String key = decifrada + " // " + algCha + " Chave: " + cl;
                        ratings.put(key,this.detetor.ratingFrase(decifrada));
                    }
                    break;
                case "Passa Melros":
                    for (int i = 0; i < 6; i++) {
                        String decifrada = this.cifras.get(algCha)
                                .decifra(new DadosCifra(mensagem,Integer.toString(i)));
                        String key = decifrada + " // " + algCha + " Chave: " + i;
                        ratings.put(key,this.detetor.ratingFrase(decifrada));
                    }
                    break;
                case "Numeral":
                    for (int i = 2; i <= 40; i++) {
                        String decifrada = this.cifras.get(algCha)
                                .decifra(new DadosCifra(mensagem,Integer.toString(i)));
                        String key = decifrada + " // " + algCha + " Chave: " + i;
                        ratings.put(key,this.detetor.ratingFrase(decifrada));
                    }
                    break;
                case "Vertical":
                    for (String d:new String[]{"C","B"}){
                        for (int i = 1; i < 6; i++) {
                            String decifrada = this.cifras.get(algCha)
                                    .decifra(new DadosCifra(mensagem,Integer.toString(i),d));
                            if (!decifrada.equals("Direção Inválida") && !decifrada.equals("Chave deve ser número")) {
                                String key = decifrada + " // " + algCha + " Chave: " + i + d;
                                ratings.put(key, this.detetor.ratingFrase(decifrada));
                            }
                        }
                    }
                    break;
                case "Horizontal":
                    for (String d:new String[]{"E","D"}){
                        for (int i = 1; i < 6; i++) {
                            String decifrada = this.cifras.get(algCha)
                                    .decifra(new DadosCifra(mensagem,Integer.toString(i),d));
                            if (!decifrada.equals("Direção Inválida") && !decifrada.equals("Chave deve ser número")) {
                                String key = decifrada + " // " + algCha + " Chave: " + i + d;
                                ratings.put(key, this.detetor.ratingFrase(decifrada));
                            }
                        }
                    }
                    break;
                default:
            }
        }
        return ratings.entrySet().stream()
                .max((e1, e2) -> {
                    int res = e1.getValue().compareTo(e2.getValue());
                    if (res == 0) {
                        return e2.getKey().compareTo(e1.getKey());
                    }
                    return res;
                })
                .map(Map.Entry::getKey)
                .orElse("Nenhuma mensagem decifrada detetada.");

    }

    public void addPal(String pal){
        this.detetor.addPalavra(pal);
    }

    public void removePal(String pal){
        this.detetor.removePalavra(pal);
    }

    public List<String> palavrasAdicionadas(){
        return this.detetor.palavrasAdicionadas();
    }

    public List<String> palavrasRemovidas(){
        return this.detetor.palavrasRemovidas();
    }

    public void setSolucoesAnagrama(int quantas){
        this.anagrama.setMaxSolucoes(quantas);
    }

    /** Passa a mensagem a maiúsculas, sem mexer no nome da cifra que o botão mágico acrescenta. */
    static String emMaiusculas(String resultado){
        int fim = resultado.lastIndexOf(SEPARADOR);
        if (fim < 0) fim = resultado.length();
        return resultado.substring(0, fim).toUpperCase(Locale.ROOT) + resultado.substring(fim);
    }

    public void gravaSetPalavras(){
        this.detetor.updateFicheiro();
    }
}
