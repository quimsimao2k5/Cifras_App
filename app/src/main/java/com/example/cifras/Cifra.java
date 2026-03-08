package com.example.cifras;

import java.util.HashMap;
import java.util.Map;

public abstract class Cifra {

    public Cifra(){}

    protected Map<Character,Character> geraTabela(){
        return new HashMap<>();
    }

    public abstract String decifra(DadosCifra dados);

    public abstract String cifra(DadosCifra dados);
}

/*
Cifras involutivas (cifra que é a sua própria inversa, pela implementação):

Feitas:
AlfaInvertido - Testada
AlfaTrans - Testada
Carangueijo - Testada
Data - Testada
Numeral - Testada
Palavra-Chave - Testada
Romano-Árabe - Testada

Cifras não involutivas:

Feitas:
Anagrama - Testada
Metades - Testada
Passa-Melros - Testada
Caracol - Testada
Vertical - Testada
Horizontal - Testada

TODO Por fazer:
* */