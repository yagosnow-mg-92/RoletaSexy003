package com.roletasexy;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class ResultActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_result);

        // Recebe os dados
        String nome      = getIntent().getStringExtra("nome");
        String emoji     = getIntent().getStringExtra("emoji");
        String descricao = getIntent().getStringExtra("descricao");
        String instrucao = getIntent().getStringExtra("instrucao");
        String quem      = getIntent().getStringExtra("quem");
        String modo      = getIntent().getStringExtra("modo");
        String jogador   = getIntent().getStringExtra("jogador");
        int cor          = getIntent().getIntExtra("cor", 0xFFFF6B9D);

        // Views
        TextView tvJogadorTag  = findViewById(R.id.tvJogadorTag);
        TextView tvEmoji       = findViewById(R.id.tvEmoji);
        TextView tvNomePosicao = findViewById(R.id.tvNomePosicao);
        TextView tvBadge       = findViewById(R.id.tvBadge);
        TextView tvDescricao   = findViewById(R.id.tvDescricao);
        TextView tvInstrucao   = findViewById(R.id.tvInstrucao);
        TextView tvQuem        = findViewById(R.id.tvQuem);
        Button   btnFechar     = findViewById(R.id.btnFechar);
        Button   btnVamosLa    = findViewById(R.id.btnVamosLa);

        // Preenche
        tvJogadorTag.setText("🎯 Vez de: " + jogador);
        tvEmoji.setText(emoji);
        tvNomePosicao.setText(nome);
        tvNomePosicao.setTextColor(cor);

        if ("preliminares".equals(modo)) {
            tvBadge.setText("💋 PRELIMINAR");
            tvBadge.setTextColor(0xFFFF6B9D);
            tvBadge.setBackgroundResource(R.drawable.pill_pink);
        } else {
            tvBadge.setText("🔥 POSIÇÃO");
            tvBadge.setTextColor(0xFF7B61FF);
            tvBadge.setBackgroundResource(R.drawable.pill_purple);
        }

        tvDescricao.setText(descricao);
        tvInstrucao.setText(instrucao);

        switch (quem != null ? quem : "") {
            case "ele":
                tvQuem.setText("👨 Ele faz para ela");
                break;
            case "ela":
                tvQuem.setText("👩 Ela faz para ele");
                break;
            default:
                tvQuem.setText("👫 Os dois juntos!");
                break;
        }

        btnFechar.setOnClickListener(v -> fechar());
        btnVamosLa.setOnClickListener(v -> fechar());
    }

    private void fechar() {
        finish();
        overridePendingTransition(R.anim.fade_in, R.anim.slide_down);
    }

    @Override
    public void onBackPressed() {
        fechar();
    }
}
