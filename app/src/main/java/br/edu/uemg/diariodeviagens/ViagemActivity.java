package br.edu.uemg.diariodeviagens;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

import br.edu.uemg.diariodeviagens.DAO.ViagemDAO;
import br.edu.uemg.diariodeviagens.Model.Viagem;

public class ViagemActivity extends AppCompatActivity {

    public static final String EXTRA_VIAGEM = "viagem";

    private EditText edtTitulo;
    private EditText edtLocal;
    private EditText edtData;
    private EditText edtObservacoes;
    private MaterialButton btnSalvar;
    private TextView txtTituloTela;

    private Viagem viagemEdicao;
    private final SimpleDateFormat formatoData =
            new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_viagem);

        edtTitulo = findViewById(R.id.edtTitulo);
        edtLocal = findViewById(R.id.edtLocal);
        edtData = findViewById(R.id.edtData);
        edtObservacoes = findViewById(R.id.edtObservacoes);
        btnSalvar = findViewById(R.id.btnSalvar);
        txtTituloTela = findViewById(R.id.txtTituloTela);

        ImageButton btnVoltar = findViewById(R.id.btnVoltar);
        btnVoltar.setOnClickListener(v -> finish());

        edtData.setOnClickListener(v -> abrirSeletorData());
        btnSalvar.setOnClickListener(v -> salvarViagem());

        viagemEdicao = (Viagem) getIntent().getSerializableExtra(EXTRA_VIAGEM);
        if (viagemEdicao != null) {
            preencherFormulario();
        } else {
            edtData.setText(formatoData.format(new Date()));
        }
    }

    private void preencherFormulario() {
        txtTituloTela.setText(R.string.editar_viagem);
        btnSalvar.setText(R.string.btn_atualizar_viagem);
        edtTitulo.setText(viagemEdicao.getTitulo());
        edtLocal.setText(viagemEdicao.getLocal());
        edtData.setText(viagemEdicao.getData());
        edtObservacoes.setText(viagemEdicao.getObservacoes());
    }

    private void abrirSeletorData() {
        Calendar calendario = Calendar.getInstance();

        try {
            Date dataAtual = formatoData.parse(edtData.getText().toString());
            if (dataAtual != null) {
                calendario.setTime(dataAtual);
            }
        } catch (ParseException ignored) {
            // Se o texto atual não for uma data válida, usa a data de hoje.
        }

        new DatePickerDialog(
                this,
                (view, ano, mes, dia) -> {
                    Calendar escolhida = Calendar.getInstance();
                    escolhida.set(ano, mes, dia);
                    edtData.setText(formatoData.format(escolhida.getTime()));
                },
                calendario.get(Calendar.YEAR),
                calendario.get(Calendar.MONTH),
                calendario.get(Calendar.DAY_OF_MONTH)
        ).show();
    }

    private void salvarViagem() {
        String titulo = edtTitulo.getText().toString().trim();
        String local = edtLocal.getText().toString().trim();
        String data = edtData.getText().toString().trim();
        String observacoes = edtObservacoes.getText().toString().trim();

        if (titulo.isEmpty()) {
            edtTitulo.setError(getString(R.string.erro_titulo));
            edtTitulo.requestFocus();
            return;
        }

        if (data.isEmpty()) {
            edtData.setError(getString(R.string.erro_data));
            edtData.requestFocus();
            return;
        }

        boolean editando = viagemEdicao != null;
        Viagem viagem = editando ? viagemEdicao : new Viagem();

        viagem.setTitulo(titulo);
        viagem.setLocal(local);
        viagem.setData(data);
        viagem.setObservacoes(observacoes);

        if (!editando) {
            viagem.setLatitude(0);
            viagem.setLongitude(0);
            viagem.setCaminhoFoto("");
        }

        ViagemDAO viagemDAO = new ViagemDAO(this);
        boolean sucesso = editando
                ? viagemDAO.alterarViagem(viagem)
                : viagemDAO.salvarViagem(viagem);
        String mensagemErro = viagemDAO.msmErro;
        viagemDAO.close();

        if (sucesso) {
            Toast.makeText(
                    this,
                    editando ? R.string.viagem_atualizada : R.string.viagem_salva,
                    Toast.LENGTH_SHORT
            ).show();
            finish();
        } else {
            Toast.makeText(
                    this,
                    getString(R.string.erro_salvar, mensagemErro),
                    Toast.LENGTH_LONG
            ).show();
        }
    }
}
