package com.example.xotournament;

import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.widget.GridLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.io.FileOutputStream;
import java.io.ObjectOutputStream;

public class GameActivity extends AppCompatActivity {

    private TextView tvGameNumber, tvScoreX, tvScoreO, tvDraws;
    private GridLayout gridBoard;
    private TextView[][] cells = new TextView[3][3];
    private String[][] board = new String[3][3];
    private String currentPlayer = "X";
    private int currentGame = 1, totalGames;
    private int scoreX = 0, scoreO = 0, draws = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_game);

        tvGameNumber = findViewById(R.id.tv_game_number);
        tvScoreX = findViewById(R.id.tv_score_x);
        tvScoreO = findViewById(R.id.tv_score_o);
        tvDraws = findViewById(R.id.tv_draws);
        gridBoard = findViewById(R.id.grid_board);

        totalGames = getIntent().getIntExtra("numGames", 5);
        initBoard();
        updateUI();
    }

    private void initBoard() {
        gridBoard.removeAllViews();

        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                cells[i][j] = new TextView(this);
                cells[i][j].setText("");
                cells[i][j].setTextSize(56);
                cells[i][j].setGravity(android.view.Gravity.CENTER);
                cells[i][j].setTypeface(null, android.graphics.Typeface.BOLD);

                // Fond totalement transparent + pas d'effet
                cells[i][j].setBackgroundColor(0x00000000);

                final int row = i, col = j;
                cells[i][j].setOnClickListener(v -> playerMove(row, col));

                GridLayout.LayoutParams params = new GridLayout.LayoutParams();
                params.width = 0;
                params.height = 0;
                params.columnSpec = GridLayout.spec(col, 1f);
                params.rowSpec = GridLayout.spec(row, 1f);
                params.setMargins(0, 0, 0, 0);
                cells[i][j].setLayoutParams(params);

                gridBoard.addView(cells[i][j]);
            }
        }

        // Reset logique
        for (int i = 0; i < 3; i++)
            for (int j = 0; j < 3; j++)
                board[i][j] = "";

        currentPlayer = "X";
    }

    private void playerMove(int row, int col) {
        if (!board[row][col].isEmpty()) return;

        board[row][col] = currentPlayer;
        cells[row][col].setText(currentPlayer);
        cells[row][col].setTextColor(
                currentPlayer.equals("X") ?
                        getColor(R.color.x_color) : getColor(R.color.o_color)
        );

        if (checkWinner()) {
            String msg = currentPlayer + " gagne cette partie !";
            Toast.makeText(this, msg, Toast.LENGTH_LONG).show();
            if (currentPlayer.equals("X")) scoreX++;
            else scoreO++;
            nextGameOrFinish();
        } else if (isBoardFull()) {
            Toast.makeText(this, "Partie nulle !", Toast.LENGTH_LONG).show();
            draws++;
            nextGameOrFinish();
        } else {
            currentPlayer = currentPlayer.equals("X") ? "O" : "X";
        }
        updateUI();
    }

    private boolean checkWinner() {
        // lignes
        for (int i = 0; i < 3; i++)
            if (board[i][0].equals(currentPlayer) && board[i][1].equals(currentPlayer) && board[i][2].equals(currentPlayer))
                return true;
        // colonnes
        for (int i = 0; i < 3; i++)
            if (board[0][i].equals(currentPlayer) && board[1][i].equals(currentPlayer) && board[2][i].equals(currentPlayer))
                return true;
        // diagonales
        if (board[0][0].equals(currentPlayer) && board[1][1].equals(currentPlayer) && board[2][2].equals(currentPlayer))
            return true;
        if (board[0][2].equals(currentPlayer) && board[1][1].equals(currentPlayer) && board[2][0].equals(currentPlayer))
            return true;
        return false;
    }

    private boolean isBoardFull() {
        for (int i = 0; i < 3; i++)
            for (int j = 0; j < 3; j++)
                if (board[i][j].isEmpty()) return false;
        return true;
    }

    private void nextGameOrFinish() {
        if (currentGame < totalGames) {
            currentGame++;
            new android.os.Handler().postDelayed(this::initBoard, 1800);
        } else {
            showFinalResult();
        }
    }

    private void updateUI() {
        tvGameNumber.setText("Partie " + currentGame + " / " + totalGames);
        tvScoreX.setText("X : " + scoreX);
        tvScoreO.setText("O : " + scoreO);
        tvDraws.setText("Nulle : " + draws);
    }

    private void showFinalResult() {
        String winner;
        if (scoreX > scoreO) winner = "Victoire du joueur X !";
        else if (scoreO > scoreX) winner = "Victoire du joueur O !";
        else winner = "Égalité !";

        new AlertDialog.Builder(this)
                .setTitle("Tournoi terminé")
                .setMessage(winner + "\n\nX : " + scoreX + " | O : " + scoreO + " | Nulles : " + draws)
                .setPositiveButton("Sauvegarder", (d, w) -> saveAndExit(winner))
                .setNegativeButton("Accueil", (d, w) -> finishTournament())
                .setCancelable(false)
                .show();
    }

    private void saveAndExit(String winner) {
        TournamentResults results = new TournamentResults(scoreX, scoreO, draws, totalGames, winner);
        try (FileOutputStream fos = openFileOutput("tournament_results", Context.MODE_PRIVATE);
             ObjectOutputStream oos = new ObjectOutputStream(fos)) {
            oos.writeObject(results);
            Toast.makeText(this, "Tournoi sauvegardé !", Toast.LENGTH_SHORT).show();
        } catch (Exception ignored) {}
        finishTournament();
    }

    private void finishTournament() {
        startActivity(new Intent(this, MainActivity.class));
        finish();
    }
}