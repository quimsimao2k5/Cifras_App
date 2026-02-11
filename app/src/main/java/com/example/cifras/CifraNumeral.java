package com.example.cifras;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CifraNumeral extends Cifra {

    private String chave;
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

    protected Map<String,Character> geraTabelaNumeral(){
        int chave = Integer.parseInt(this.chave);
        int limite = chave+26;
        char inicio = 'A';
        Map<String,Character> tabela = new HashMap<String, Character>();
        for (int i = chave; i <limite ; i++,inicio = (char)(inicio+1)) {
            String keyM = "";
            if (i<10){
                keyM = "0"+i;
            }
            else {
                keyM = ""+i;
            }
            tabela.put(keyM,inicio);
        }
        return tabela;
    }

    @Override
    public String decifra(String[] dados) {
        if (dados.length>1){
            this.chave=!dados[1].isEmpty()?dados[1]:"1";
        }
        else {
            this.chave = "1";
        }
        Map<String,Character> tabela = this.geraTabelaNumeral();
        List<String> pares = this.extrairParesComReplace(dados[0]);
        return pares.stream()
                .map(p -> String.valueOf(tabela.getOrDefault(p, '&')))
                .collect(java.util.stream.Collectors.joining());
    }
}
