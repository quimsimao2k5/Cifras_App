package com.example.cifras;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public class CifraRomanoArabe extends Cifra{

    public static final Map<String, String> VALORES;
    private boolean cifrar = false;

    static {
        Map<String, String> m = new HashMap<>();
        // Vogais: Romano → Letra
        m.put("I", "A");
        m.put("II", "E");
        m.put("III", "I");
        m.put("IV", "O");
        m.put("V", "U");
        // Vogais: Letra → Romano
        m.put("A", "I ");
        m.put("E", "II ");
        m.put("!I", "III ");
        m.put("O", "IV ");
        m.put("U", "V ");
        // Consoantes: Número → Letra
        m.put("1", "B");
        m.put("2", "C");
        m.put("3", "D");
        m.put("4", "F");
        m.put("5", "G");
        m.put("6", "H");
        m.put("7", "J");
        m.put("8", "K");
        m.put("9", "L");
        m.put("10", "M");
        m.put("11", "N");
        m.put("12", "P");
        m.put("13", "Q");
        m.put("14", "R");
        m.put("15", "S");
        m.put("16", "T");
        m.put("17", "V");
        m.put("18", "W");
        m.put("19", "X");
        m.put("20", "Y");
        m.put("21", "Z");
        // Consoantes: Letra → Número
        m.put("B", "1 ");
        m.put("C", "2 ");
        m.put("D", "3 ");
        m.put("F", "4 ");
        m.put("G", "5 ");
        m.put("H", "6 ");
        m.put("J", "7 ");
        m.put("K", "8 ");
        m.put("L", "9 ");
        m.put("M", "10 ");
        m.put("N", "11 ");
        m.put("P", "12 ");
        m.put("Q", "13 ");
        m.put("R", "14 ");
        m.put("S", "15 ");
        m.put("T", "16 ");
        m.put("!V", "17 ");
        m.put("W", "18 ");
        m.put("X", "19 ");
        m.put("Y", "20 ");
        m.put("Z", "21 ");
        VALORES = Collections.unmodifiableMap(m);
    }

    public CifraRomanoArabe() {
        super();
    }
    @Override
    public String decifra(DadosCifra dados) throws NullPointerException{
        String[] mensagem;
        if (!this.cifrar) mensagem = dados.getMensagem().split(" ");
        else mensagem = dados.getMensagem().split("");
        StringBuilder sb = new StringBuilder();
        for (String s:mensagem) {
            sb.append(VALORES.getOrDefault(s.toUpperCase(),s));
        }
        return sb.toString();
    }

    @Override
    public String cifra(DadosCifra dados) {
        String[] mensagem = dados.getMensagem().toUpperCase().split("");
        for (int i = 0; i < mensagem.length ; i++) {
            if (mensagem[i].equals("I") || mensagem[i].equals("V"))
                mensagem[i] = "!"+mensagem[i];
        }
        dados.setMensagem(String.join("",mensagem));
        this.cifrar=true;
        try {
            return this.decifra(dados);
        } finally {
            this.cifrar=false;
        }
    }
}
