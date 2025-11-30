package com.example.xotournament;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.RadioButton;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.io.FileInputStream;
import java.io.ObjectInputStream;

public class MainActivity extends AppCompatActivity {

    private Button btnPlay, btnRules, btnRetrieve;
    private RadioButton rbX, rbO;
    private Spinner spinnerNumGames;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        btnPlay = findViewById(R.id.btn_play);
        btnRules = findViewById(R.id.btn_rules);
        btnRetrieve = findViewById(R.id.btn_retrieve);
        rbX = findViewById(R.id.rb_x);
        rbO = findViewById(R.id.rb_o);
        spinnerNumGames = findViewById(R.id.spinner_num_games);

        btnPlay.setOnClickListener(v -> {
            String symbol = rbX.isChecked() ? "X" : "O";
            int numGames = Integer.parseInt(spinnerNumGames.getSelectedItem().toString());
            Intent intent = new Intent(MainActivity.this, GameActivity.class);
            intent.putExtra("playerSymbol", symbol);
            intent.putExtra("numGames", numGames);
            startActivity(intent);
        });

        btnRules.setOnClickListener(v -> {
            startActivity(new Intent(MainActivity.this, RulesActivity.class));
        });

        btnRetrieve.setOnClickListener(v -> {
            TournamentResults results = loadTournamentResults();
            if (results != null) {
                String message = getString(R.string.last_tournament, results.getScoreX(), results.getScoreO(), results.getDraws(), results.getTotalGames(), results.getWinner());
                Toast.makeText(this, message, Toast.LENGTH_LONG).show();
            } else {
                Toast.makeText(this, R.string.no_tournament, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private TournamentResults loadTournamentResults() {
        try (FileInputStream fis = openFileInput("tournament_results");
             ObjectInputStream ois = new ObjectInputStream(fis)) {
            return (TournamentResults) ois.readObject();
        } catch (Exception e) {
            return null;
        }
    }
}