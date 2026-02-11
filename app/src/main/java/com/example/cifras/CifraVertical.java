package com.example.cifras;

import java.util.ArrayList;
import java.util.List;

public class CifraVertical extends Cifra {

    public CifraVertical() {
        super();
    }

    @Override
    public String decifra(String[] dados) {
        StringBuilder tudo = new StringBuilder();
        String[] frase = dados[0].split(" ");
        String dir = dados[2].toUpperCase();
        int chave = 0;
        try {
            chave = Integer.parseInt(dados[1]);//numero de linhas
        } catch (NumberFormatException e){
            return "Chave deve ser número";
        }
        for (String palavra : frase) {
            String[] mensagem = palavra.split("");
            int tamanho = mensagem.length;
            int dim = tamanho / chave;//numero de colunas
            int res = tamanho % chave;
            List<Integer> linhas = new ArrayList<>(chave);
            linhas.addAll(java.util.Collections.nCopies(chave, dim));
            if (dir.equals("C")) {
                for (int i = 0; i < chave; i++) {
                    if (res > 0) {
                        linhas.set(i, linhas.get(i) + 1);
                        res--;
                    } else break;
                }
            } else {
                for (int i = 0; i < chave; i++) {
                    if (i == 0) {
                        linhas.set(i, 0);
                    } else if (res > 0) {
                        linhas.set(i, linhas.get(i) + 1);
                        res--;
                    } else break;
                }
            }
            int cap = 0;
            StringBuilder sb = new StringBuilder();
            if (dir.equals("C")) {
                while (cap < tamanho) {
                    int k = tamanho - linhas.get(chave - 1);
                    if (k < tamanho) {
                        for (int i = 1; i <= chave; i++) {
                            if (i != 1) {
                                k = k - linhas.get(chave - i);
                            }
                            sb.append(mensagem[k]);
                            mensagem[k] = "-1";
                        }
                        linhas.set(chave - 1, linhas.get(chave - 1) - 1);
                    } else {
                        for (int i = tamanho - 1; i >= 0; i--) {
                            if (!mensagem[i].equals("-1")) {
                                sb.append(mensagem[i]);
                                mensagem[i] = "-1";
                            }
                        }
                    }
                    cap = sb.length();
                }
                tudo.append(sb.append(' ').toString());
            } else if (dir.equals("B")) {
                while (cap < tamanho) {
                    int k = linhas.get(0);
                    if (k >= 0 && k < dim) {
                        for (int i = 0; i < chave; i++) {
                            if (i != 0) {
                                k += linhas.get(i);
                            }
                            sb.append(mensagem[k]);
                            mensagem[k] = "-1";
                        }
                        linhas.set(0, linhas.get(0) + 1);
                    } else {
                        for (int i = 0; i < tamanho; i++) {
                            if (!mensagem[i].equals("-1")) {
                                sb.append(mensagem[i]);
                                mensagem[i] = "-1";
                            }
                        }
                    }
                    cap = sb.length();
                }
                tudo.append(sb.append(' ').toString());
            } else return "Direção Inválida";
        }
        tudo.setLength(tudo.length() - 1);
        return tudo.toString();
    }
}
