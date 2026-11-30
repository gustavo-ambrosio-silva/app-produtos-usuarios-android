package com.example.att15;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.InputFilter;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;

import com.example.att15.adapter.UsuarioAdapter;
import com.example.att15.data.Tarefas;
import com.example.att15.data.UsuarioRepository;
import com.example.att15.model.Usuario;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;

/**
 * Consulta de usuários: listagem completa, pesquisa por nome ou por código (enquanto digita),
 * edição e exclusão de registros.
 */
public class TelaConsultaUsuario extends BaseActivity implements UsuarioAdapter.AcoesListener {

    private static final long ATRASO_BUSCA_MS = 350;

    private RadioGroup rgTipoBusca;
    private RadioButton rbBuscaCodigo;
    private EditText edtBusca;
    private ListView lstUsuarios;
    private TextView txtResumo, txtVazio;
    private ProgressBar progresso;

    private UsuarioAdapter adapter;
    private UsuarioRepository repositorio;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable buscaAgendada = this::buscar;
    private int ultimaConsulta = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        iniciarTela(R.layout.activity_tela_consulta_usuario, getString(R.string.titulo_consulta_usuarios), true);

        rgTipoBusca = findViewById(R.id.rgTipoBusca);
        rbBuscaCodigo = findViewById(R.id.rbBuscaCodigo);
        edtBusca = findViewById(R.id.edtBusca);
        lstUsuarios = findViewById(R.id.lstUsuarios);
        txtResumo = findViewById(R.id.txtResumo);
        txtVazio = findViewById(R.id.txtVazio);
        progresso = findViewById(R.id.progresso);

        repositorio = new UsuarioRepository(this);
        adapter = new UsuarioAdapter(this, this);
        lstUsuarios.setAdapter(adapter);

        configurarCampoBusca();

        rgTipoBusca.setOnCheckedChangeListener((grupo, id) -> {
            configurarCampoBusca();
            edtBusca.setText("");
            buscar();
        });

        edtBusca.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                handler.removeCallbacks(buscaAgendada);
                handler.postDelayed(buscaAgendada, ATRASO_BUSCA_MS);
            }
        });

        findViewById(R.id.btnLimpar).setOnClickListener(v -> {
            edtBusca.setText("");
            buscar();
        });
        findViewById(R.id.btnNovo).setOnClickListener(v ->
                startActivity(new Intent(this, TelaCadastroUsuario.class)));
    }

    /** Recarrega a lista ao abrir a tela e ao voltar do cadastro/edição. */
    @Override
    protected void onResume() {
        super.onResume();
        buscar();
    }

    @Override
    protected void onPause() {
        super.onPause();
        handler.removeCallbacks(buscaAgendada);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        handler.removeCallbacks(buscaAgendada);
        ultimaConsulta++; // descarta resultados que ainda estejam em andamento
    }

    private void configurarCampoBusca() {
        boolean porCodigo = rbBuscaCodigo.isChecked();
        edtBusca.setHint(porCodigo ? R.string.hint_busca_codigo : R.string.hint_busca_nome);
        edtBusca.setInputType(porCodigo ? InputType.TYPE_CLASS_NUMBER : InputType.TYPE_CLASS_TEXT);
        edtBusca.setFilters(new InputFilter[]{new InputFilter.LengthFilter(porCodigo ? 10 : 100)});
    }

    /** Campo vazio: lista todos. Com texto: pesquisa por nome ou por código, conforme a opção marcada. */
    private void buscar() {
        handler.removeCallbacks(buscaAgendada);
        final int consulta = ++ultimaConsulta;

        final String texto = edtBusca.getText().toString().trim();

        if (texto.isEmpty()) {
            carregarLista(() -> repositorio.listar(), consulta);
        } else if (rbBuscaCodigo.isChecked()) {
            final int codigo;
            try {
                codigo = Integer.parseInt(texto);
            } catch (NumberFormatException e) {
                mostrarCarregando(false);
                mostrarUsuarios(new ArrayList<Usuario>());
                return;
            }
            carregarLista(() -> {
                List<Usuario> resultado = new ArrayList<>();
                Usuario usuario = repositorio.consultarPorCodigo(codigo);
                if (usuario != null) {
                    resultado.add(usuario);
                }
                return resultado;
            }, consulta);
        } else {
            carregarLista(() -> repositorio.pesquisarPorNome(texto), consulta);
        }
    }

    private void carregarLista(Callable<List<Usuario>> consultaBanco, final int consulta) {
        mostrarCarregando(true);
        Tarefas.executar(consultaBanco, new Tarefas.Retorno<List<Usuario>>() {
            @Override
            public void aoConcluir(List<Usuario> usuarios) {
                if (consulta != ultimaConsulta) return;
                mostrarCarregando(false);
                mostrarUsuarios(usuarios);
            }

            @Override
            public void aoFalhar(Throwable erro) {
                if (consulta != ultimaConsulta) return;
                mostrarCarregando(false);
                mostrarErro(mensagemErro(erro));
            }
        });
    }

    private void mostrarUsuarios(List<Usuario> usuarios) {
        adapter.atualizar(usuarios);
        int total = usuarios.size();
        // com a lista vazia, o texto de estado vazio já informa o resultado
        txtResumo.setText(total == 0 ? "" : getResources().getQuantityString(R.plurals.resumo_usuarios, total, total));
        if (total == 0) {
            txtVazio.setText(R.string.vazio_usuarios);
            txtVazio.setVisibility(View.VISIBLE);
        } else {
            txtVazio.setVisibility(View.GONE);
        }
    }

    private void mostrarErro(String mensagem) {
        adapter.atualizar(new ArrayList<Usuario>());
        txtResumo.setText("");
        txtVazio.setText(getString(R.string.erro_carregar) + "\n\n" + mensagem);
        txtVazio.setVisibility(View.VISIBLE);
    }

    private void mostrarCarregando(boolean carregando) {
        progresso.setVisibility(carregando ? View.VISIBLE : View.INVISIBLE);
    }

    // ===== Ações dos botões de cada item da lista =====

    @Override
    public void aoEditar(Usuario usuario) {
        Intent intent = new Intent(this, TelaCadastroUsuario.class);
        intent.putExtra(TelaCadastroUsuario.EXTRA_CODIGO, usuario.getCodigo());
        startActivity(intent);
    }

    @Override
    public void aoExcluir(final Usuario usuario) {
        new AlertDialog.Builder(this)
                .setTitle(R.string.dialogo_titulo)
                .setMessage(getString(R.string.confirmar_exclusao_usuario, usuario.getNome()))
                .setPositiveButton(R.string.sim_excluir, (dialogo, botao) -> excluir(usuario))
                .setNegativeButton(R.string.nao, null)
                .show();
    }

    private void excluir(final Usuario usuario) {
        mostrarCarregando(true);
        Tarefas.executar(() -> repositorio.excluir(usuario.getCodigo()), new Tarefas.Retorno<Boolean>() {
            @Override
            public void aoConcluir(Boolean excluido) {
                if (isDestroyed()) return;
                mostrarCarregando(false);
                Toast.makeText(TelaConsultaUsuario.this,
                        Boolean.TRUE.equals(excluido) ? R.string.usuario_excluido : R.string.usuario_nao_encontrado,
                        Toast.LENGTH_SHORT).show();
                buscar(); // atualiza a lista (inclusive se o registro já tiver sido removido)
            }

            @Override
            public void aoFalhar(Throwable erro) {
                if (isDestroyed()) return;
                mostrarCarregando(false);
                Toast.makeText(TelaConsultaUsuario.this, mensagemErro(erro), Toast.LENGTH_LONG).show();
            }
        });
    }
}
