package com.example.cifras;

import java.util.HashMap;
import java.util.Map;

public class CifraAlfaTrans extends Cifra implements Chaveiro {

    private String chave;
    public CifraAlfaTrans() {
        super();this.chave="";
    }

    @Override
    protected Map<Character,Character> geraTabela(){
        String chave = this.chave;
        char deslocChar = (chave != null && !chave.isEmpty()) ? chave.charAt(0) : 'a';
        int mov;
        if (Character.isUpperCase(deslocChar)) {
            mov = deslocChar - 'A';
        } else if (Character.isLowerCase(deslocChar)) {
            mov = deslocChar - 'a';
        } else {
            mov = 0;
        }

        Map<Character,Character> tabela = new HashMap<>();

        for (char ch = 'A'; ch <= 'Z'; ch++) {
            int idx = ch - 'A';
            int novo = (idx - mov + 26) % 26;
            tabela.put(ch, (char) (novo + 'A'));
        }

        for (char ch = 'a'; ch <= 'z'; ch++) {
            int idx = ch - 'a';
            int novo = (idx - mov + 26) % 26;
            tabela.put(ch, (char) (novo + 'a'));
        }
        return tabela;
    }

    @Override
    public String decifra(DadosCifra dados) {
        this.chave=dados.getChave();
        Map<Character,Character> tabela = this.geraTabela();
        String mensagem = dados.getMensagem();
        if (mensagem == null || mensagem.isEmpty()) return "";

        StringBuilder sb = new StringBuilder(mensagem.length());
        for (char ch : mensagem.toCharArray()) {
            sb.append(tabela.getOrDefault(ch,ch));
        }
        return sb.toString();
    }

    @Override
    public String cifra(DadosCifra dados) {
        this.chave=dados.getChave();
        Map<Character,Character> tabela = this.geraTabelaCifra();
        String mensagem = dados.getMensagem();
        if (mensagem == null || mensagem.isEmpty()) return "";

        StringBuilder sb = new StringBuilder(mensagem.length());
        for (char ch : mensagem.toCharArray()) {
            sb.append(tabela.getOrDefault(ch,ch));
        }
        return sb.toString();
    }

    private Map<Character, Character> geraTabelaCifra() {
        String chave = this.chave;
        char deslocChar = (chave != null && !chave.isEmpty()) ? chave.charAt(0) : 'a';
        int mov;
        if (Character.isUpperCase(deslocChar)) {
            mov = deslocChar - 'A';
        } else if (Character.isLowerCase(deslocChar)) {
            mov = deslocChar - 'a';
        } else {
            mov = 0;
        }

        Map<Character,Character> tabela = new HashMap<>();

        for (char ch = 'A'; ch <= 'Z'; ch++) {
            int idx = ch - 'A';
            int novo = (idx + mov) % 26;
            tabela.put(ch, (char) (novo + 'A'));
        }

        for (char ch = 'a'; ch <= 'z'; ch++) {
            int idx = ch - 'a';
            int novo = (idx + mov) % 26;
            tabela.put(ch, (char) (novo + 'a'));
        }
        return tabela;
    }
}
