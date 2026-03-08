package com.example.cifras;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CifraNumeral extends Cifra {

    private String chave;
    private boolean cifrar = false;
    public CifraNumeral() {
        super();this.chave="";
    }

    private List<String> extrairParesComReplace(String s) {
        String spaced = s.replaceAll("(\\d{2})", "$1 ");
        String[] parts = spaced.trim().split("\\s+");
        List<String> pares = new ArrayList<>();
        for (String p : parts) {
            if (!p.isEmpty()) pares.add(p);
        }
        return pares;
    }

    protected Map<String,String> geraTabelaNumeral(){
        int chave = Integer.parseInt(this.chave);
        int limite = chave+26;
        char inicio = 'A';
        Map<String,String> tabela = new HashMap<>();
        for (int i = chave; i <limite ; i++,inicio = (char)(inicio+1)) {
            String keyM = "";
            if (i<10){
                keyM = "0"+i;
            }
            else {
                keyM = ""+i;
            }
            tabela.put(keyM,String.valueOf(inicio));
            tabela.put(String.valueOf(inicio),keyM);
        }
        return tabela;
    }

    @Override
    public String decifra(DadosCifra dados) {
        if (!dados.getChave().isEmpty()){
            this.chave=dados.getChave();
        }
        else {
            this.chave = "1";
        }
        Map<String,String> tabela = this.geraTabelaNumeral();
        List<String> pares;
        if (!this.cifrar) pares = this.extrairParesComReplace(dados.getMensagem());
        else pares = new ArrayList<>(Arrays.asList(dados.getMensagem().split("")));
        return pares.stream()
                .map(p -> String.valueOf(tabela.getOrDefault(p, "&")))
                .collect(java.util.stream.Collectors.joining());
    }

    @Override
    public String cifra(DadosCifra dados) {
        this.cifrar = true;
        try {
            return this.decifra(dados);
        } finally {
            this.cifrar = false;
        }
    }
}
