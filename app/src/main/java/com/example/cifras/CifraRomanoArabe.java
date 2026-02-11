package com.example.cifras;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public class CifraRomanoArabe extends Cifra{

    public static final Map<String, Character> VALORES;

    static {
        Map<String, Character> m = new HashMap<>();
        m.put("I", 'A');   // Vogal A
        m.put("II", 'E');  // Vogal E
        m.put("III", 'I'); // Vogal I
        m.put("IV", 'O');  // Vogal O
        m.put("V", 'U');   // Vogal U
        m.put("1", 'B');
        m.put("2", 'C');
        m.put("3", 'D');
        m.put("4", 'F');
        m.put("5", 'G');
        m.put("6", 'H');
        m.put("7", 'J');
        m.put("8", 'K');
        m.put("9", 'L');
        m.put("10", 'M');
        m.put("11", 'N');
        m.put("12", 'P');
        m.put("13", 'Q');
        m.put("14", 'R');
        m.put("15", 'S');
        m.put("16", 'T');
        m.put("17", 'V');
        m.put("18", 'W');
        m.put("19", 'X');
        m.put("20", 'Y');
        m.put("21", 'Z');
        VALORES = Collections.unmodifiableMap(m);
    }
    public CifraRomanoArabe() {
        super();
    }
    @Override
    public String decifra(String[] dados) throws NullPointerException{
        String[] mensagem = dados[0].split(" ");
        StringBuilder sb = new StringBuilder();
        for (String s:mensagem) {
            sb.append(VALORES.getOrDefault(s.toUpperCase(),'&'));
        }
        return sb.toString();
    }
}
