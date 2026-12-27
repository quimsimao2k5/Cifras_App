package com.example.cifras;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.drawerlayout.widget.DrawerLayout;

import com.google.android.material.appbar.AppBarLayout;
import com.google.android.material.navigation.NavigationView;
import com.google.android.material.switchmaterial.SwitchMaterial;
import com.google.android.material.textfield.TextInputLayout;

import java.sql.Array;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Supplier;

public class MainActivity extends AppCompatActivity {

    private static final String ESTADO_ALGORITMO = "algoritmo";
    private static final String ESTADO_CIFRAR = "cifrar";
    private static final String ESTADO_RESULTADO = "resultado";

    private Model model;
    private TextInputLayout mensagemCodificadaInput;
    private TextInputLayout algoritmoMenu;
    private TextView mensagemLabel;
    private TextView algoritmoLabel;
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
    private DrawerLayout drawerLayout;
    private ActionBarDrawerToggle toggle;
    private boolean isLocked = false; // Estado do cadeado (false = aberto, true = fechado)
    // Uma só thread: as cifras guardam estado e não podem correr em simultâneo
    private final ExecutorService calculos = Executors.newSingleThreadExecutor();
    private LeitorTexto leitorTexto;
    private Preferencias preferencias;
    private View acoesResultado;
    private String resultadoAtual = "";
    private final Handler animacao = new Handler(Looper.getMainLooper());



    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        this.model = Model.getInstance(this);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        AppBarLayout appBarLayout = findViewById(R.id.app_bar);
        final int initialAppBarTopPadding = appBarLayout.getPaddingTop();
        ViewCompat.setOnApplyWindowInsetsListener(appBarLayout, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            // Keep toolbar actions below the status bar on all devices/cutouts.
            v.setPadding(v.getPaddingLeft(), initialAppBarTopPadding + systemBars.top, v.getPaddingRight(), v.getPaddingBottom());
            return insets;
        });

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            // Top inset is handled by AppBar; content keeps side/bottom safe areas.
            v.setPadding(systemBars.left, 0, systemBars.right, systemBars.bottom);
            return insets;
        });
        //botoes e textos
        mensagemCodificadaInput = findViewById(R.id.mensagemCodificada_input);
        algoritmoMenu = findViewById(R.id.algoritmo_menu);
        mensagemLabel = findViewById(R.id.mensagemCodificada_label);
        algoritmoLabel = findViewById(R.id.algoritmo_label);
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

        acoesResultado = findViewById(R.id.acoes_resultado);
        preferencias = new Preferencias(this);

        //visibilidades iniciais
        chaveInput.setVisibility(TextInputLayout.GONE);
        chaveLabel.setVisibility(TextView.GONE);
        directionInfo.setVisibility(LinearLayout.GONE);

        //conteudo do menu de algoritmos
        String[] items = getResources().getStringArray(R.array.algoritmos_array);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, items);
        autoCompleteTextView.setAdapter(adapter);

        //trata visibilidades
        autoCompleteTextView.setOnItemClickListener((parent, view, position, id) -> {
            String selectedItem = (String) parent.getItemAtPosition(position);
            preferencias.setUltimoAlgoritmo(selectedItem);
            mostraCamposDaChave(selectedItem);
        });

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

        //ler a mensagem de uma imagem
        leitorTexto = new LeitorTexto(this, texto -> {
            EditText mensagem = mensagemCodificadaInput.getEditText();
            mensagem.setText(texto);
            mensagem.setSelection(mensagem.length());
        });
        mensagemCodificadaInput.setEndIconOnClickListener(v -> leitorTexto.escolheImagem());

        //acoes dos botoes
        deciferButton.setOnClickListener(v -> this.decifra());
        magicButton.setOnClickListener(m->this.magicButtonAction());

        findViewById(R.id.copiar_button).setOnClickListener(v -> this.copiaResultado());
        findViewById(R.id.partilhar_button).setOnClickListener(v -> this.partilhaResultado());

        //repor o que estava no ecrã (ex: ao rodar ou mudar o tema) ou o que se usou da última vez
        String algoritmoInicial = "";
        if (savedInstanceState != null) {
            isLocked = savedInstanceState.getBoolean(ESTADO_CIFRAR);
            algoritmoInicial = savedInstanceState.getString(ESTADO_ALGORITMO, "");
        } else if (preferencias.temLembrar()) {
            isLocked = preferencias.isUltimoModoCifrar();
            algoritmoInicial = preferencias.getUltimoAlgoritmo();
        }
        if (Arrays.asList(items).contains(algoritmoInicial)) {
            autoCompleteTextView.setText(algoritmoInicial, false); // false: não filtrar a lista
            mostraCamposDaChave(algoritmoInicial);
        }
        mostraModo();
        escreveResultado(savedInstanceState == null ? "" : savedInstanceState.getString(ESTADO_RESULTADO, ""), false);

        // Configurar DrawerLayout e NavigationView
        drawerLayout = findViewById(R.id.drawer_layout);
        NavigationView navigationView = findViewById(R.id.nav_view);
        Toolbar toolbar = findViewById(R.id.toolbar);

        setSupportActionBar(toolbar);

        // Remover o título da Toolbar
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayShowTitleEnabled(false);
        }

        toggle = new ActionBarDrawerToggle(this, drawerLayout, toolbar, R.string.open_nav, R.string.close_nav);
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        navigationView.setNavigationItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) {
                // Já estes na home
            } else if (id == R.id.nav_settings) {
                Intent intent = new Intent(MainActivity.this, SettingActivity.class);
                startActivity(intent);
            } else if (id == R.id.nav_about) {
                Intent intent = new Intent(MainActivity.this, AboutActivity.class);
                startActivity(intent);
            }
            drawerLayout.closeDrawers();
            return true;
        });
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.toolbar_menu, menu);
        menu.findItem(R.id.action_lock_toggle).setIcon(iconeModo());
        return true;
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Pode ter mudado nas definições
        model.setSolucoesAnagrama(preferencias.getSolucoesAnagrama());
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putBoolean(ESTADO_CIFRAR, isLocked);
        outState.putString(ESTADO_ALGORITMO, autoCompleteTextView.getText().toString());
        outState.putString(ESTADO_RESULTADO, resultadoAtual);
    }

    private int iconeModo() {
        return isLocked ? R.drawable.ic_lock_closed : R.drawable.ic_lock_open;
    }

    /** Mostra a chave e a direção só nos algoritmos que as usam. */
    private void mostraCamposDaChave(String algoritmo) {
        boolean temChave = model.isChaveiro(algoritmo);
        boolean temDirecao = temChave && model.isDirectionable(algoritmo);
        chaveInput.setVisibility(temChave ? View.VISIBLE : View.GONE);
        chaveLabel.setVisibility(temChave ? View.VISIBLE : View.GONE);
        directionInfo.setVisibility(temDirecao ? View.VISIBLE : View.GONE);
        chaveInput.getEditText().setInputType(temDirecao ? InputType.TYPE_CLASS_NUMBER : InputType.TYPE_CLASS_TEXT);
        if (temDirecao) {
            boolean vertical = model.direcaoSetas(algoritmo) == 'v';
            direction1.setText(vertical ? R.string.arrow_up : R.string.arrow_left);
            direction2.setText(vertical ? R.string.arrow_down : R.string.arrow_right);
        }
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_lock_toggle) {
            // Alternar estado do cadeado
            isLocked = !isLocked;

            preferencias.setUltimoModoCifrar(isLocked);
            item.setIcon(iconeModo());
            mostraModo();
            // O resultado que lá estava é do outro modo e ficaria com o nome errado
            escreveResultado("", false);
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    /** Adapta os textos e botões do ecrã ao modo atual (cifrar ou decifrar). */
    private void mostraModo() {
        deciferButton.setText(isLocked ? R.string.cipher_button_text : R.string.decifer_button_text);
        magicButton.setVisibility(isLocked ? Button.GONE : Button.VISIBLE);
        mensagemLabel.setText(isLocked ? R.string.mensagem_original_label : R.string.mensagem_codificada_label);
        mensagemCodificadaInput.setHint(getString(isLocked ? R.string.caixa_textoOriginal : R.string.caixa_textoCodificado));
        algoritmoLabel.setText(isLocked ? R.string.algoritmo_cifrar_label : R.string.algoritmo_label);
        deciferedText.setHint(getString(isLocked ? R.string.cifered_msg_txt : R.string.decifered_msg_txt));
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
        DadosCifra dados = new DadosCifra(mensagem, chave, direcao, algoritmo);

        // Verificar estado do cadeado e chamar método apropriado
        boolean cifrar = isLocked;
        calculaEMostra(() -> cifrar ? model.cifra(dados) : model.decifra(dados));
    }

    /** Faz o cálculo fora da thread da interface, para o ecrã não bloquear, e mostra o resultado. */
    private void calculaEMostra(Supplier<String> calculo) {
        deciferButton.setEnabled(false);
        magicButton.setEnabled(false);
        boolean modo = isLocked;
        calculos.execute(() -> {
            String resultado = calculo.get();
            runOnUiThread(() -> {
                if (isDestroyed()) return;
                boolean temTexto = !mensagemCodificadaInput.getEditText().getText().toString().trim().isEmpty();
                deciferButton.setEnabled(temTexto);
                magicButton.setEnabled(temTexto);
                // Se entretanto mudou de modo, o resultado já não interessa
                if (modo == isLocked) mostraResultado(resultado);
            });
        });
    }

    @Override
    protected void onDestroy() {
        calculos.shutdown();
        leitorTexto.fecha();
        animacao.removeCallbacksAndMessages(null);
        super.onDestroy();
    }

    private void mostraResultado(String texto) {
        escreveResultado(preferencias.temMaiusculas() ? Model.emMaiusculas(texto) : texto, preferencias.temAnimacao());
    }

    private void copiaResultado() {
        ClipboardManager area = getSystemService(ClipboardManager.class);
        area.setPrimaryClip(ClipData.newPlainText(getString(R.string.app_name), resultadoAtual));
        // A partir do Android 13 é o próprio sistema que mostra a confirmação
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            Toast.makeText(this, R.string.copiado, Toast.LENGTH_SHORT).show();
        }
    }

    private void partilhaResultado() {
        Intent partilha = new Intent(Intent.ACTION_SEND)
                .setType("text/plain")
                .putExtra(Intent.EXTRA_TEXT, resultadoAtual);
        startActivity(Intent.createChooser(partilha, null));
    }

    private void escreveResultado(String texto, boolean animado) {
        resultadoAtual = texto;
        acoesResultado.setVisibility(texto.isEmpty() ? View.GONE : View.VISIBLE);
        // Para a animação anterior, que continuaria a escrever por cima
        animacao.removeCallbacksAndMessages(null);
        if (animado) {
            typingInsert(deciferedText, texto, 20, 3);
        } else {
            deciferedText.getEditText().setText(texto);
        }
    }

    private void typingInsert(TextInputLayout widget, String text, int delay, int intensity) {
        EditText editText = widget.getEditText();
        if (editText == null) return;

        Random random = new Random();
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789!@#$%&*";

        char[] finalText = text.toCharArray();
        // Textos longos revelam várias letras de cada vez, para a animação não passar dos 5 segundos
        final int porPasso = 1 + finalText.length / 40;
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
                    animacao.postDelayed(this, delay);
                } else {
                    // Fixa o carácter correto
                    StringBuilder sb = new StringBuilder();
                    pos = Math.min(pos + porPasso, finalText.length);
                    for (int i = 0; i < pos; i++) {
                        sb.append(finalText[i]);
                    }
                    editText.setText(sb.toString());
                    step = 0;
                    animacao.postDelayed(this, delay * 3L);
                }
            }
        };

        editText.setText("");
        animacao.post(revealAt[0]);
    }

    public void magicButtonAction(){
        String mensagem = mensagemCodificadaInput.getEditText().getText().toString();
        calculaEMostra(() -> model.bestWord(mensagem));
    }
}