package com.example.att15;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

/**
 * Comportamento comum a todas as telas: tela inteira (edge-to-edge), margens das barras do sistema
 * e do teclado, título da barra de ação e botão voltar.
 * O layout de cada tela deve ter como raiz um elemento com o id "main".
 */
public abstract class BaseActivity extends AppCompatActivity {

    protected void iniciarTela(int layoutId, String titulo, boolean botaoVoltar) {
        EdgeToEdge.enable(this);
        setContentView(layoutId);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets margens = insets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.ime());
            v.setPadding(margens.left, margens.top, margens.right, margens.bottom);
            return insets;
        });

        ActionBar barra = getSupportActionBar();
        if (barra != null) {
            barra.setTitle(titulo);
            barra.setDisplayHomeAsUpEnabled(botaoVoltar);
        }
    }

    /** Mensagem para o usuário a partir de uma falha no banco de dados local. */
    protected String mensagemErro(Throwable erro) {
        String detalhe = erro.getMessage() != null ? erro.getMessage() : erro.getClass().getSimpleName();
        return getString(R.string.erro_banco, detalhe);
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
