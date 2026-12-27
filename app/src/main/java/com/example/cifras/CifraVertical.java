package com.example.cifras;

import java.util.ArrayList;
import java.util.List;

public class CifraVertical extends Cifra implements Chaveiro{

    public CifraVertical() {
        super();
    }

    @Override
    public String decifra(DadosCifra dados) {
        StringBuilder tudo = new StringBuilder();
        String[] frase = dados.getMensagem().split(" ");
        String dir = dados.getDirecao().toUpperCase();
        int chave = 0;
        try {
            chave = Integer.parseInt(dados.getChave());//numero de linhas
        } catch (NumberFormatException e){
            return "Chave deve ser número";
        }
        for (String palavra : frase) {
            // Espaços seguidos geram palavras vazias: mantém o espaço e avança
            if (palavra.isEmpty()) {
                tudo.append(' ');
                continue;
            }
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
        for (String palavra:mensagem){
            if (palavra.isEmpty()) {
                cifrada.append(' ');
                continue;
            }
            StringBuilder aux = new StringBuilder(palavra);
            int sobra = palavra.length() % chave;
            String[] firstPart;
            String[] lastPart;
            if (sobra>0) {
                firstPart = aux.substring(0,palavra.length()-sobra).split("");
                lastPart = aux.substring(palavra.length()-sobra).split("");
            } else {
                firstPart = aux.substring(0,palavra.length()-chave).split("");
                lastPart = aux.substring(palavra.length()-chave).split("");
            }
            int step;
            int inicio;
            int end;
            if (dir.equals("C")){
                inicio = chave-1;
                step = -1;
                end = -1;
                int i = 0;
                int j = lastPart.length-1;
                while(i<j){
                    String temp = lastPart[i];
                    lastPart[i++] = lastPart[j];
                    lastPart[j--] = temp;
                }
            } else if (dir.equals("B")) {
                step = 1;
                inicio=0;
                end = chave;
            } else {
                return "Direção deve ser C (cima) ou B (baixo)";
            }
            for (int i = inicio; i != end ; i+=step) {
                for (int j = i; j < firstPart.length; j+=chave) {
                    cifrada.append(firstPart[j]);
                }
                for (int j = 0; j < lastPart.length; j++) {
                    if (!lastPart[j].equals("-1")){
                        cifrada.append(lastPart[j]);
                        lastPart[j] = "-1";
                        break;
                    }
                }
            }
            cifrada.append(" ");
        }
        cifrada.setLength(cifrada.length()-1);
        return cifrada.toString();
    }
}
