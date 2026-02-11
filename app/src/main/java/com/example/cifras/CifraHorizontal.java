package com.example.cifras;

import java.util.ArrayList;
import java.util.List;

public class CifraHorizontal extends Cifra {

    public CifraHorizontal() {
        super();
    }

    @Override
    public String decifra(String[] dados) {
        StringBuilder tudo = new StringBuilder();
        int chave = Integer.parseInt(dados[1]);
        String dir = dados[2].toUpperCase();
        String[] frase = dados[0].split(" ");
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
}
