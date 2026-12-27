package com.example.cifras;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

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
            this.model.addPal(palavraAdd.getEditText().getText().toString());
            palavraAdd.getEditText().setText("");
        });
        removeButton.setOnClickListener(v->{
            this.model.removePal(palavraAdd.getEditText().getText().toString());
            palavraAdd.getEditText().setText("");
        });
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
