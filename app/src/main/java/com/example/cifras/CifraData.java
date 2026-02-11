package com.example.cifras;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CifraData extends Cifra {
    public CifraData() {
        super();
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

    private Map<String, Character> geraTabelaData(String mil, String cen, String dez, String uni) {
        Map<String, Character> tabela = new HashMap<String, Character>();
        List<String> listaNum = new ArrayList<String>(Arrays.asList(mil,cen,dez,uni));
        List<Character> letras = List.of('A','B','C','D','E','F','G','H','I','J','K','L','M','N','O','P','Q','R','S','T','U','V','W','X','Y','Z','0','1','2','3','4','5','6','7','8','9');
        int ind = 0;
        for (String num:listaNum){
            for (int i =1;i<10;i++){
                if (ind >= letras.size()){
                    break;
                }
                tabela.put(num + i,letras.get(ind++));
            }
            //ultima coluna de cada linha
            if (ind >= letras.size()){
                break;
            }
            tabela.put(num+"0",letras.get(ind++));
        }
        return tabela;
    }

    @Override
    public String decifra(String[] dados){
        String[] ano = dados[1].split("");
        if (ano.length != 4){
            return "Ano Inválido";
        }
        List<String> pares = this.extrairParesComReplace(dados[0]);
        Map<String, Character> tabelaData = this.geraTabelaData(ano[0],ano[1],ano[2],ano[3]);
        return pares.stream()
                .map(p->String.valueOf(tabelaData.getOrDefault(p,'&')))
                .collect(java.util.stream.Collectors.joining());
    }
}
