package com.example.att15;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;

/**
 * Tela principal: apresentação do sistema e acesso aos módulos de usuários e produtos.
 */
public class MainActivity extends BaseActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        iniciarTela(R.layout.activity_main, getString(R.string.app_name), false);

        findViewById(R.id.btnUsuarios).setOnClickListener(v -> abrir(TelaConsultaUsuario.class));
        findViewById(R.id.btnProdutos).setOnClickListener(v -> abrir(TelaConsultaProduto.class));
    }

    private void abrir(Class<?> tela) {
        startActivity(new Intent(this, tela));
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_att, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.mniConsultaUsuarios) {
            abrir(TelaConsultaUsuario.class);
        } else if (id == R.id.mniCadastroUsuario) {
            abrir(TelaCadastroUsuario.class);
        } else if (id == R.id.mniConsultaProdutos) {
            abrir(TelaConsultaProduto.class);
        } else if (id == R.id.mniCadastroProduto) {
            abrir(TelaCadastroProduto.class);
        } else {
            return super.onOptionsItemSelected(item);
        }
        return true;
    }
}
