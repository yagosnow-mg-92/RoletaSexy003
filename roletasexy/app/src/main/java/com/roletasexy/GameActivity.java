package com.roletasexy;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import java.util.List;

public class GameActivity extends AppCompatActivity {

    private String nomeHomem, nomeMulher;
    private boolean isHomemVez = true;
    private String modo = "preliminares"; // "preliminares" ou "posicoes"

    private RouletteView rouletteView;
    private TextView tvJogador1, tvJogador2, tvPrompt, tvEmojiJogador, tvModoPill, tvTrocarHint;
    private Button btnGirar, btnTrocarModo, btnVoltar;

    private List<GameData.Item> currentItems;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_game);

        nomeHomem = getIntent().getStringExtra("nomeHomem");
        nomeMulher = getIntent().getStringExtra("nomeMulher");

        rouletteView = findViewById(R.id.rouletteView);
        tvJogador1 = findViewById(R.id.tvJogador1);
        tvJogador2 = findViewById(R.id.tvJogador2);
        tvPrompt = findViewById(R.id.tvPrompt);
        tvEmojiJogador = findViewById(R.id.tvEmojiJogador);
        tvModoPill = findViewById(R.id.tvModoPill);
        tvTrocarHint = findViewById(R.id.tvTrocarHint);
        btnGirar = findViewById(R.id.btnGirar);
        btnTrocarModo = findViewById(R.id.btnTrocarModo);
        btnVoltar = findViewById(R.id.btnVoltar);

        carregarModo();
        atualizarUI();

        btnGirar.setOnClickListener(v -> girar());

        btnTrocarModo.setOnClickListener(v -> mostrarDialogModo());

        btnVoltar.setOnClickListener(v -> {
            finish();
            overridePendingTransition(R.anim.fade_in, R.anim.slide_down);
        });

        rouletteView.setOnSpinCompleteListener(index -> {
            GameData.Item item = currentItems.get(index);
            String jogadorAtual = isHomemVez ? nomeHomem : nomeMulher;

            Intent intent = new Intent(this, ResultActivity.class);
            intent.putExtra("nome", item.nome);
            intent.putExtra("emoji", item.emoji);
            intent.putExtra("descricao", item.descricao);
            intent.putExtra("instrucao", item.instrucao);
            intent.putExtra("quem", item.quem);
            intent.putExtra("cor", item.cor);
            intent.putExtra("modo", modo);
            intent.putExtra("jogador", jogadorAtual);
            startActivityForResult(intent, 100);
            overridePendingTransition(R.anim.slide_up, R.anim.fade_out);
        });
    }

    private void girar() {
        if (rouletteView.isSpinning()) return;

        int n = currentItems.size();
        int randomIndex = (int)(Math.random() * n);
        float anglePerItem = 360f / n;
        float targetAngle = (360f - (randomIndex * anglePerItem + anglePerItem / 2f)) % 360f;

        btnGirar.setEnabled(false);
        btnGirar.setText("🌀 Girando...");
        rouletteView.spin(targetAngle);

        // Re-enable after spin
        rouletteView.postDelayed(() -> {
            btnGirar.setEnabled(true);
            btnGirar.setText("🎰 Girar!");
        }, 4500);
    }

    private void carregarModo() {
        if (modo.equals("preliminares")) {
            currentItems = GameData.getPreliminares();
        } else {
            currentItems = GameData.getPosicoes();
        }
        rouletteView.setItems(currentItems);
    }

    private void atualizarUI() {
        // Jogadores
        tvJogador1.setText("👨 " + nomeHomem);
        tvJogador2.setText("👩 " + nomeMulher);

        if (isHomemVez) {
            tvJogador1.setBackgroundResource(R.drawable.pill_player_active);
            tvJogador2.setBackgroundResource(R.drawable.pill_player_inactive);
            tvEmojiJogador.setText("👨");
            tvPrompt.setText(nomeHomem + " gire a roleta! 🎰");
        } else {
            tvJogador1.setBackgroundResource(R.drawable.pill_player_inactive);
            tvJogador2.setBackgroundResource(R.drawable.pill_player_active);
            tvEmojiJogador.setText("👩");
            tvPrompt.setText(nomeMulher + " gire a roleta! 🎰");
        }

        // Modo
        if (modo.equals("preliminares")) {
            tvModoPill.setText("💋 Preliminares");
            tvModoPill.setBackgroundResource(R.drawable.pill_pink);
            tvModoPill.setTextColor(0xFFFF6B9D);
            tvTrocarHint.setText("🔥 Prontos para as posições? Toque ⇄ para avançar");
        } else {
            tvModoPill.setText("🔥 Posições");
            tvModoPill.setBackgroundResource(R.drawable.pill_purple);
            tvModoPill.setTextColor(0xFF7B61FF);
            tvTrocarHint.setText("💋 Voltar para as preliminares? Toque ⇄");
        }
    }

    private void mostrarDialogModo() {
        String[] opcoes = {"💋 Preliminares (esquentando os motores)", "🔥 Posições (hora da penetração!)"};
        int selecionado = modo.equals("preliminares") ? 0 : 1;

        new AlertDialog.Builder(this, R.style.DialogDark)
            .setTitle("Mudar de Fase")
            .setSingleChoiceItems(opcoes, selecionado, (dialog, which) -> {
                modo = (which == 0) ? "preliminares" : "posicoes";
                isHomemVez = true;
                carregarModo();
                atualizarUI();
                dialog.dismiss();
            })
            .setNegativeButton("Cancelar", null)
            .show();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 100) {
            // Troca o jogador após ver o resultado
            isHomemVez = !isHomemVez;
            atualizarUI();
        }
    }
}
