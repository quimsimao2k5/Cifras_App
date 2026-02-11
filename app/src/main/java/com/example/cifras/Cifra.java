package com.example.cifras;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

public abstract class Cifra {

    public Cifra(){}

    protected Map<Character,Character> geraTabela(){
        return new HashMap<>();
    }

    public abstract String decifra(String[] dados);
}
