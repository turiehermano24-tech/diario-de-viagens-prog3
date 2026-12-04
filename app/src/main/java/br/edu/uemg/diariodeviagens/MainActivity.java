package br.edu.uemg.diariodeviagens;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

import br.edu.uemg.diariodeviagens.Adapter.ViagemAdapter;
import br.edu.uemg.diariodeviagens.DAO.ViagemDAO;
import br.edu.uemg.diariodeviagens.Model.Viagem;

public class MainActivity extends AppCompatActivity {

    private ListView listaViagensView;
    private LinearLayout layoutVazio;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        listaViagensView = findViewById(R.id.listaViagens);
        layoutVazio = findViewById(R.id.layoutVazio);

        listaViagensView.setOnItemClickListener((adapterView, view, position, id) -> {
            Viagem viagem = (Viagem) adapterView.getItemAtPosition(position);
            Toast.makeText(
                    this,
                    getString(R.string.abrindo_detalhes, viagem.getTitulo()),
                    Toast.LENGTH_SHORT
            ).show();
        });

        Button btnNovaViagem = findViewById(R.id.btnNovaViagem);
        btnNovaViagem.setOnClickListener(v ->
                startActivity(new Intent(this, ViagemActivity.class))
        );

        Button btnVerMapa = findViewById(R.id.btnVerMapa);
        btnVerMapa.setOnClickListener(v ->
                startActivity(new Intent(this, MapActivity.class))
        );
    }

    @Override
    protected void onResume() {
        super.onResume();
        carregarViagens();
    }

    private void carregarViagens() {
        ViagemDAO viagemDAO = new ViagemDAO(this);
        ArrayList<Viagem> viagens = viagemDAO.listarViagens();
        viagemDAO.close();

        ViagemAdapter adapter = new ViagemAdapter(this, viagens);
        listaViagensView.setAdapter(adapter);

        boolean vazio = viagens.isEmpty();
        layoutVazio.setVisibility(vazio ? View.VISIBLE : View.GONE);
        listaViagensView.setVisibility(vazio ? View.GONE : View.VISIBLE);
    }
}
