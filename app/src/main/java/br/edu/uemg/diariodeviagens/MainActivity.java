package br.edu.uemg.diariodeviagens;

import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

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
