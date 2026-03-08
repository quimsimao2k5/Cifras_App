package com.example.cifras;

import java.util.ArrayList;
import java.util.List;

public class CifraHorizontal extends Cifra implements Chaveiro{

    public CifraHorizontal() {
        super();
    }

    @Override
    public String decifra(DadosCifra dados) {
        StringBuilder tudo = new StringBuilder();
        int chave = Integer.parseInt(dados.getChave());
        String dir = dados.getDirecao().toUpperCase();
        String[] frase = dados.getMensagem().split(" ");
        for (String pal:frase){
            String[] palArr = ("1"+pal).split("");
            StringBuilder sb = new StringBuilder();
            int dim = pal.length()/chave;
            int res = pal.length()%chave;
            List<Integer> linhas = new ArrayList<>(java.util.Collections.nCopies(dim, chave));
            if (res>0){
                linhas.add(res);
            }
            if (dir.equals("D")){
                sb.append(pal);
            } else if (dir.equals("E")) {
                int k =0;
                for (int i = 0; i < linhas.size(); i++) {
                    int inf = k;
                    k+= linhas.get(i);
                    int sup = k;
                    while (inf<sup){
                        sb.append(palArr[sup]);
                        sup--;
                    }
                }
            } else sb.append("");
            tudo.append(sb.append(' ').toString());
        }
        tudo.setLength(tudo.length() - 1);
        return tudo.toString();
    }

    @Override
    public String cifra(DadosCifra dados) {
        int chave;
        try {
            chave = Integer.parseInt(dados.getChave());
        } catch (NumberFormatException e) {
            return "Chave deve ser um número";
        }
        String[] mensagem = dados.getMensagem().split(" ");
        StringBuilder cifrada = new StringBuilder();
        String dir = dados.getDirecao().toUpperCase();
        if (dir.equals("D"))return dados.getMensagem();
        else if (dir.equals("E")) {
            for(String palavra:mensagem){
                StringBuilder aux = new StringBuilder(palavra);
                int end = palavra.length() - (palavra.length() % chave);
                String[] firstPart = aux.substring(0, end).split("");
                String[] lastPart = aux.substring(end).split("");
                for (int i = chave-1; i < firstPart.length; i+=chave) {
                    for (int j = 0; j < chave; j++) {
                        cifrada.append(firstPart[i-j]);
                    }
                }
                for (int i = lastPart.length-1; i >= 0; i--) {
                    cifrada.append(lastPart[i]);
                }
                cifrada.append(" ");
            }
            cifrada.setLength(cifrada.length()-1);
            return cifrada.toString();
        } else return "";
    }
}
