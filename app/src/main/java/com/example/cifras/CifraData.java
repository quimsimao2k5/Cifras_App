package com.example.cifras;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import kotlin.collections.MapsKt;

public class CifraData extends Cifra implements Chaveiro{
    public CifraData() {
        super();
    }
    private boolean cifra = false;

    private List<String> extrairParesComReplace(String s) {
        String spaced = s.replaceAll("(\\d{2})", "$1 ");
        String[] parts = spaced.trim().split("\\s+");
        List<String> pares = new ArrayList<>();
        for (String p : parts) {
            if (!p.isEmpty()) pares.add(p);
        }
        return pares;
    }
    private Map<String, String> geraTabelaData(String mil, String cen, String dez, String uni) {
        Map<String, String> tabela = new HashMap<>();
        List<String> listaNum = new ArrayList<String>(Arrays.asList(mil,cen,dez,uni));
            List<String> letras = List.of("A","B","C","D","E","F","G","H","I","J","K","L","M","N","O","P","Q","R","S","T","U","V","W","X","Y","Z","0","1","2","3","4","5","6","7","8","9");
        int ind = 0;
        for (String num:listaNum){
            for (int i =1;i<10;i++){
                if (ind >= letras.size()){
                    break;
                }
                tabela.put(letras.get(ind),num+i);
                tabela.put(num + i,letras.get(ind++));
            }
            //ultima coluna de cada linha
            if (ind >= letras.size()){
                break;
            }
            tabela.put(letras.get(ind),num+"0");
            tabela.put(num+"0",letras.get(ind++));
        }
        tabela.put(" "," ");
        return tabela;
    }

    @Override
    public String decifra(DadosCifra dados){
        String[] ano = dados.getChave().split("");
        if (ano.length != 4){
            return "Ano Inválido";
        }
        List<String> pares;
        if (!this.cifra) pares = this.extrairParesComReplace(dados.getMensagem());
        else pares = new ArrayList<>(Arrays.asList(dados.getMensagem().toUpperCase().split("")));
        Map<String, String> tabelaData = this.geraTabelaData(ano[0],ano[1],ano[2],ano[3]);
        return pares.stream()
                .map(p->String.valueOf(tabelaData.getOrDefault(p,"&")))
                .collect(java.util.stream.Collectors.joining());
    }

    @Override
    public String cifra(DadosCifra dados) {
        this.cifra=true;
        try {
            return this.decifra(dados);
        } catch (Exception e) {
            throw new RuntimeException(e);
        } finally {
            this.cifra=false;
        }
    }
}
