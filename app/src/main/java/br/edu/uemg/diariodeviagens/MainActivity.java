package br.edu.uemg.diariodeviagens;

import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import br.edu.uemg.diariodeviagens.DAO.ViagemDAO;

public class MainActivity extends AppCompatActivity {

    private static final String TAG = "DiarioDeViagens";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Teste temporário da Etapa 2: cria/abre o banco e consulta a tabela.
        ViagemDAO viagemDAO = new ViagemDAO(this);
        Log.d(TAG, "Banco pronto. Viagens cadastradas: "
                + viagemDAO.listarViagens().size());
        viagemDAO.close();

        Button btnNovaViagem = findViewById(R.id.btnNovaViagem);
        btnNovaViagem.setOnClickListener(v ->
                Toast.makeText(
                        this,
                        R.string.etapa_em_construcao,
                        Toast.LENGTH_SHORT
                ).show()
        );
    }
}
