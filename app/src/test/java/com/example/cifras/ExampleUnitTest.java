package com.example.cifras;

import org.junit.Test;

import static org.junit.Assert.*;

import java.sql.Array;

/**
 * Example local unit tests, one test per cifra.
 */
public class ExampleUnitTest {

    @Test
    public void cifraAlfaInvertido_decifra_notEmpty() throws Exception {
        CifraAlfaInvertido ai = new CifraAlfaInvertido();
        assertEquals("BOAs", ai.decifra(new String[]{"YLZh"}));
    }

    @Test
    public void cifraAlfaTrans_decifra_notEmpty() throws Exception {
        CifraAlfaTrans at = new CifraAlfaTrans();
        assertEquals("ESCUTA", at.decifra(new String[]{"HVFXWD", "d"}));
    }

    @Test
    public void cifraCarangueijo_decifra_notEmpty() throws Exception {
        CifraCarangueijo cr = new CifraCarangueijo();
        assertEquals("Botas", cr.decifra(new String[]{"satoB"}));
    }

    @Test
    public void cifraPassaMelros_decifra_notEmpty() throws Exception {
        CifraPassaMelros pm = new CifraPassaMelros();
        assertEquals("ESCUTA", pm.decifra(new String[]{"EKHSQMCIKUXXTCSAAP", "2"}));
        assertEquals("SOU DE LCC", pm.decifra(new String[]{"SMOORRURR DPZEBT LXQCYLCMP","2"}));
    }

    @Test
    public void cifraRomanoArabe_decifra_notEmpty() throws Exception {
        CifraRomanoArabe ra = new CifraRomanoArabe();
        assertEquals("BOAS", ra.decifra(new String[]{"1 IV I 15"}));
    }

    @Test
    public void cifraData_decifra_returnsBOAS() throws Exception {
        CifraData data = new CifraData();
        assertNotEquals("BOAS", data.decifra(new String[]{"12 95 11 199", "1932"}));
    }

    @Test
    public void cifraMetades() throws Exception {
        Cifra met = new CifraMetades();
        assertEquals("SEMPREALERTAS", met.decifra(new String[]{"SMRAETSEPELRA"}));
    }

    @Test
    public void cifraNumeral() throws Exception {
        Cifra num = new CifraNumeral();
        assertEquals("SEMPREALERTA", num.decifra(new String[]{"190513161805011205182001","1"}));
    }

    @Test
    public void cifraCaracol() throws Exception {
        Cifra car = new CifraCaracol();
        assertEquals("PIROCAOBEMGROSSO", car.decifra(new String[]{"PRGMIOOERSSBOCAO"}));
    }

    @Test
    public void cifraPalavraChave() throws Exception{
        Cifra pc = new CifraPalavraChave();
        assertEquals("SOU FELIZ",pc.decifra(new String[]{"AKB WMTZI","NO TECOREE"}));
    }

    @Test
    public void cifraVertical() throws Exception{
        Cifra vt1 = new CifraVertical();
        Cifra vt2 = new CifraVertical();
        assertEquals("A CONSTRUÇÃO PARTIU",vt1.decifra(new String[]{"A NRÃOOTÇCSU RUAIPT","3","C"}));
        assertEquals("NO TECOREE EM CADA PIONEIRO",vt2.decifra(new String[]{"NO TCREEOE EM CDAA POERINIO","2","B"}));
    }

    @Test
    public void cifraHorizontal() throws Exception{
        Cifra vt1 = new CifraHorizontal();
        Cifra vt2 = new CifraHorizontal();
        Cifra ht3 = new CifraHorizontal();
        assertEquals("TECOREE",vt1.decifra(new String[]{"CETEROE","3","E"}));
        assertEquals("FUNDAMENTOS_CRIPTOGRAFICOS",vt2.decifra(new String[]{"DNUFNEMA_SOTPIRCRGOTCIFASO","4","E"}));
        assertEquals("OS BOIS",ht3.decifra(new String[]{"SO IOBS","3","E"}));
    }

    @Test
    public void testeMagic() throws Exception{
        java.io.InputStream inputStream = new java.io.FileInputStream("src/main/assets/palavrasTugas.txt");
        DetetorPortugues detetor = new DetetorPortugues(inputStream);
        Model model = new Model(detetor);
        assertEquals("A CONSTRUÇÃO PARTIU // Vertical Chave: 3C",model.bestWord("A NRÃOOTÇCSU RUAIPT"));
        assertEquals("OS BOIS // Horizontal Chave: 3E",model.bestWord("SO IOBS"));
        assertEquals("PIROCAOBEMGROSSO // Caracol",model.bestWord("PRGMIOOERSSBOCAO"));
        assertEquals("SEMPREALERTA // Numeral",model.bestWord("190513161805011205182001"));
        assertEquals("BOAs // Alfabeto Invertido",model.bestWord("YLZh"));
        assertEquals("ESCUTA // Passa Melros Chave: 2", model.bestWord("EKHSQMCIKUXXTCSAAP"));
        assertEquals("Botas // Carangueijo", model.bestWord("satoB"));

    }
}