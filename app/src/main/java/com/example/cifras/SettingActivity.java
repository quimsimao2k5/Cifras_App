package com.example.cifras;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.appcompat.widget.Toolbar;

import com.google.android.material.button.MaterialButtonToggleGroup;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.switchmaterial.SwitchMaterial;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.List;
import java.util.function.Consumer;

public class SettingActivity extends AppCompatActivity {

    private Model model;
    private Button addButton;
    private Button removeButton;
    private TextInputLayout palavraAdd;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        model = Model.getInstance(this);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        addButton = findViewById(R.id.btnAdicionar);
        removeButton = findViewById(R.id.btnRemover);
        palavraAdd = findViewById(R.id.palavraSet);

        //opcoes
        Preferencias preferencias = new Preferencias(this);
        this.ligaSwitch(R.id.switchAnimacao, preferencias.temAnimacao(), preferencias::setAnimacao);
        this.ligaSwitch(R.id.switchMaiusculas, preferencias.temMaiusculas(), preferencias::setMaiusculas);
        this.ligaSwitch(R.id.switchLembrar, preferencias.temLembrar(), preferencias::setLembrar);
        this.ligaGrupo(R.id.grupoTema,
                new int[]{R.id.tema_sistema, R.id.tema_claro, R.id.tema_escuro},
                new int[]{AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM, AppCompatDelegate.MODE_NIGHT_NO, AppCompatDelegate.MODE_NIGHT_YES},
                preferencias.getTema(),
                tema -> {
                    preferencias.setTema(tema);
                    AppCompatDelegate.setDefaultNightMode(tema);
                });
        this.ligaGrupo(R.id.grupoSolucoes,
                new int[]{R.id.solucoes_3, R.id.solucoes_8, R.id.solucoes_20},
                new int[]{3, 8, 20},
                preferencias.getSolucoesAnagrama(),
                preferencias::setSolucoesAnagrama);
        this.mostraPalavras();

        //clickables
        boolean temTextoInicial = !palavraAdd.getEditText().getText().toString().trim().isEmpty();
        addButton.setEnabled(temTextoInicial);
        removeButton.setEnabled(temTextoInicial);

        palavraAdd.getEditText().addTextChangedListener(new TextWatcher() {
            @Override
            public void afterTextChanged(Editable s) {
            }
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                boolean temTexto = !s.toString().trim().isEmpty();
                addButton.setEnabled(temTexto);
                removeButton.setEnabled(temTexto);
            }
        });

        //acoes botoes
        addButton.setOnClickListener(v -> {
            this.alteraVocabulario(() -> this.model.addPal(palavraAdd.getEditText().getText().toString()), R.string.ja_conhecidas);
            palavraAdd.getEditText().setText("");
        });
        removeButton.setOnClickListener(v->{
            this.alteraVocabulario(() -> this.model.removePal(palavraAdd.getEditText().getText().toString()), R.string.nao_conhecidas);
            palavraAdd.getEditText().setText("");
        });
    }

    private void ligaSwitch(int id, boolean valor, Consumer<Boolean> aoMudar) {
        SwitchMaterial botao = findViewById(id);
        botao.setChecked(valor);
        botao.setOnCheckedChangeListener((b, ativo) -> aoMudar.accept(ativo));
    }

    /** Liga um grupo de botões em que só um pode estar escolhido; botoes[i] corresponde a valores[i]. */
    private void ligaGrupo(int id, int[] botoes, int[] valores, int atual, Consumer<Integer> aoMudar) {
        MaterialButtonToggleGroup grupo = findViewById(id);
        for (int i = 0; i < botoes.length; i++) {
            if (valores[i] == atual) grupo.check(botoes[i]);
        }
        grupo.addOnButtonCheckedListener((g, botao, escolhido) -> {
            if (!escolhido) return;
            for (int i = 0; i < botoes.length; i++) {
                if (botoes[i] == botao) aoMudar.accept(valores[i]);
            }
        });
    }

    /** Aplica a alteração e, se não mudou nada, explica porquê. */
    private void alteraVocabulario(Runnable alteracao, int avisoSemEfeito) {
        List<String> adicionadas = this.model.palavrasAdicionadas();
        List<String> removidas = this.model.palavrasRemovidas();
        alteracao.run();
        if (adicionadas.equals(this.model.palavrasAdicionadas()) && removidas.equals(this.model.palavrasRemovidas())) {
            Toast.makeText(this, avisoSemEfeito, Toast.LENGTH_SHORT).show();
        }
        this.mostraPalavras();
    }

    private void mostraPalavras() {
        this.preencheLista(R.id.listaAdicionadas, R.id.listaAdicionadas_label,
                this.model.palavrasAdicionadas(), R.string.remover_palavra, this.model::removePal);
        this.preencheLista(R.id.listaRemovidas, R.id.listaRemovidas_label,
                this.model.palavrasRemovidas(), R.string.repor_palavra, this.model::addPal);
    }

    private void preencheLista(int id, int idTitulo, List<String> palavras, int descricao, Consumer<String> aoTocar) {
        ChipGroup lista = findViewById(id);
        lista.removeAllViews();
        for (String palavra : palavras) {
            Chip chip = new Chip(this);
            chip.setText(palavra);
            chip.setCloseIconVisible(true);
            chip.setCloseIconContentDescription(getString(descricao, palavra));
            chip.setOnCloseIconClickListener(v -> {
                aoTocar.accept(palavra);
                this.mostraPalavras();
            });
            lista.addView(chip);
        }
        findViewById(idTitulo).setVisibility(palavras.isEmpty() ? View.GONE : View.VISIBLE);
    }

    @Override
    protected void onPause() {
        super.onPause();
        // Grava ao sair do ecrã, seja pela seta, pelo gesto de voltar ou ao mudar de app
        this.model.gravaSetPalavras();
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
