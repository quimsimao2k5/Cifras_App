package com.example.cifras;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.switchmaterial.SwitchMaterial;
import com.google.android.material.textfield.TextInputLayout;

import java.sql.Array;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

public class MainActivity extends AppCompatActivity {

    private Model model;
    private TextInputLayout mensagemCodificadaInput;
    private TextInputLayout algoritmoMenu;
    private AutoCompleteTextView autoCompleteTextView;
    private TextView chaveLabel;
    private TextInputLayout chaveInput;
    private Button deciferButton;
    private Button magicButton;
    private TextInputLayout deciferedText;
    private TextView direction1;
    private TextView direction2;
    private SwitchMaterial switchDir;
    private LinearLayout directionInfo;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        this.model = new Model(this);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {

            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);
        //botoes e textos
        mensagemCodificadaInput = findViewById(R.id.mensagemCodificada_input);
        algoritmoMenu = findViewById(R.id.algoritmo_menu);
        autoCompleteTextView = findViewById(R.id.autoCompleteTextView);
        chaveInput = findViewById(R.id.chave_input);
        chaveLabel = findViewById(R.id.chave_label);
        deciferButton = findViewById(R.id.decifer_button);
        magicButton = findViewById(R.id.magic_button);
        deciferedText = findViewById(R.id.decifered_text);
        direction1 = findViewById(R.id.direction1);
        direction2 = findViewById(R.id.direction2);
        switchDir = findViewById(R.id.switch_dir);
        directionInfo = findViewById(R.id.direction_info);

        //visibilidades iniciais
        chaveInput.setVisibility(TextInputLayout.GONE);
        chaveLabel.setVisibility(TextView.GONE);
        directionInfo.setVisibility(LinearLayout.GONE);

        //conteudo do menu de algoritmos
        String[] items = getResources().getStringArray(R.array.algoritmos_array);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, items);
        autoCompleteTextView.setAdapter(adapter);

        //trata visibilidades
        autoCompleteTextView.setOnItemClickListener(((parent, view, position, id) -> {
            String selectedItem = (String) parent.getItemAtPosition(position);

            if (model.isChaveiro(selectedItem)) {
                chaveInput.setVisibility(TextInputLayout.VISIBLE);
                chaveLabel.setVisibility(TextView.VISIBLE);
                if (model.isDirectionable(selectedItem)) {
                    chaveInput.getEditText().setInputType(InputType.TYPE_CLASS_NUMBER);
                    char cl = model.direcaoSetas(selectedItem);
                    if (cl == 'v') {
                        direction1.setText(R.string.arrow_up);
                        direction2.setText(R.string.arrow_down);
                    } else if (cl == 'h') {
                        direction1.setText(R.string.arrow_left);
                        direction2.setText(R.string.arrow_right);
                    }
                    directionInfo.setVisibility(LinearLayout.VISIBLE);
                } else {
                    directionInfo.setVisibility(LinearLayout.GONE);
                    chaveInput.getEditText().setInputType(InputType.TYPE_CLASS_TEXT);
                }
            } else {
                chaveInput.getEditText().setInputType(InputType.TYPE_CLASS_TEXT);
                chaveInput.setVisibility(TextInputLayout.GONE);
                chaveLabel.setVisibility(TextView.GONE);
                directionInfo.setVisibility(LinearLayout.GONE);
            }
        }));

        //tratar dos clickables
        boolean temTextoInicial = !mensagemCodificadaInput.getEditText().getText().toString().trim().isEmpty();
        deciferButton.setEnabled(temTextoInicial);
        magicButton.setEnabled(temTextoInicial);

        mensagemCodificadaInput.getEditText().addTextChangedListener(new TextWatcher() {
            @Override
            public void afterTextChanged(Editable s) {}
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                boolean temTexto = !s.toString().trim().isEmpty();
                deciferButton.setEnabled(temTexto);
                magicButton.setEnabled(temTexto);
            }
        });

        //acoes dos botoes
        deciferButton.setOnClickListener(v -> this.decifra());
        magicButton.setOnClickListener(m->this.magicButtonAction());
    }

    protected void decifra() {
        try {
            assert algoritmoMenu.getEditText().getText() != null;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        String algoritmo = algoritmoMenu.getEditText().getText().toString();
        try {
            assert mensagemCodificadaInput.getEditText() != null;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        String mensagem = mensagemCodificadaInput.getEditText().getText().toString();
        String chave = chaveInput.getEditText().getText().toString();
        String direcao = "";
        if (model.isDirectionable(algoritmo)) {
            char cl = model.direcaoSetas(algoritmo);
            if (cl == 'v') {
                if (switchDir.isChecked()) {
                    direcao = "B";
                } else {
                    direcao = "C";
                }
            } else if (cl == 'h') {
                if (switchDir.isChecked()) {
                    direcao = "D";
                } else {
                    direcao = "E";
                }
            }
        }
        List<String> dados = new ArrayList<String>(Arrays.asList(algoritmo, mensagem));
        if (model.isChaveiro(algoritmo) || algoritmo.equals("Numeral")) {
            dados.add(chave);
        }
        if (model.isDirectionable(algoritmo)) {
            dados.add(direcao);
        }
        String resultado = model.decifra(dados.toArray(new String[0]));
        typingInsert(deciferedText, resultado, 20, 3);
    }

    private void typingInsert(TextInputLayout widget, String text, int delay, int intensity) {
        EditText editText = widget.getEditText();
        if (editText == null) return;

        Random random = new Random();
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789!@#$%&*";
        Handler handler = new Handler(Looper.getMainLooper());

        char[] finalText = text.toCharArray();
        Runnable[] revealAt = new Runnable[1];
        revealAt[0] = new Runnable() {
            int pos = 0;
            int step = 0;

            @Override
            public void run() {
                if (pos >= finalText.length) {
                    return;
                }

                if (step < intensity) {
                    // Mostra caracteres aleatórios
                    StringBuilder sb = new StringBuilder();
                    for (int i = 0; i < pos; i++) {
                        sb.append(finalText[i]);
                    }
                    char randChar = chars.charAt(random.nextInt(chars.length()));
                    sb.append(randChar);
                    editText.setText(sb.toString());
                    step++;
                    handler.postDelayed(this, delay);
                } else {
                    // Fixa o carácter correto
                    StringBuilder sb = new StringBuilder();
                    for (int i = 0; i <= pos; i++) {
                        sb.append(finalText[i]);
                    }
                    editText.setText(sb.toString());
                    pos++;
                    step = 0;
                    handler.postDelayed(this, delay * 3L);
                }
            }
        };

        editText.setText("");
        handler.post(revealAt[0]);
    }

    public void magicButtonAction(){
        String mensagem = mensagemCodificadaInput.getEditText().getText().toString();
        String resultado = model.bestWord(mensagem);
        this.typingInsert(deciferedText,resultado,20,3);
    }
}