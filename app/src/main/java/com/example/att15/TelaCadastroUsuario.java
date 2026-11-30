package com.example.att15;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;

import com.example.att15.data.UsuarioRepository;
import com.example.att15.data.Tarefas;
import com.example.att15.model.Usuario;
import com.example.att15.util.MascaraTextWatcher;
import com.example.att15.util.Util;

/**
 * Cadastro e edição de usuário.
 * Sem extra EXTRA_CODIGO: novo cadastro (botão Cadastrar).
 * Com EXTRA_CODIGO: o usuário é consultado por código, preenche o formulário e permite Alterar/Excluir.
 */
public class TelaCadastroUsuario extends BaseActivity {

    public static final String EXTRA_CODIGO = "codigo";
    private static final String ESTADO_CARREGADO = "dadosCarregados";

    private Button btnCad, btnAlt, btnExc, btnCancelar;
    private EditText edtNome, edtIdade, edtCpf, edtTelefone, edtCep;
    private TextView txtCodigoEdicao;
    private ProgressBar progresso;

    private UsuarioRepository repositorio;
    private int codigoEdicao = 0;      // 0 = novo usuário
    private boolean dadosCarregados = false;
    private boolean ocupado = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        codigoEdicao = getIntent().getIntExtra(EXTRA_CODIGO, 0);
        boolean edicao = codigoEdicao != 0;
        iniciarTela(R.layout.activity_tela_cadastro_usuario,
                getString(edicao ? R.string.titulo_edicao_usuario : R.string.titulo_cadastro_usuario), true);

        btnCad = findViewById(R.id.btnCad);
        btnAlt = findViewById(R.id.btnAlt);
        btnExc = findViewById(R.id.btnExc);
        btnCancelar = findViewById(R.id.btnCancelar);
        edtNome = findViewById(R.id.edtNome);
        edtIdade = findViewById(R.id.edtIdade);
        edtCpf = findViewById(R.id.edtCpf);
        edtTelefone = findViewById(R.id.edtTelefone);
        edtCep = findViewById(R.id.edtCep);
        txtCodigoEdicao = findViewById(R.id.txtCodigoEdicao);
        progresso = findViewById(R.id.progresso);

        MascaraTextWatcher.aplicar(edtCpf, MascaraTextWatcher.CPF);
        MascaraTextWatcher.aplicar(edtTelefone, MascaraTextWatcher.TELEFONE);
        MascaraTextWatcher.aplicar(edtCep, MascaraTextWatcher.CEP);

        repositorio = new UsuarioRepository(this);

        if (edicao) {
            txtCodigoEdicao.setText(getString(R.string.rotulo_codigo, codigoEdicao));
            txtCodigoEdicao.setVisibility(View.VISIBLE);
        }
        dadosCarregados = savedInstanceState != null && savedInstanceState.getBoolean(ESTADO_CARREGADO, false);
        atualizarBotoes();

        btnCad.setOnClickListener(v -> {
            Usuario usuario = lerFormulario();
            if (usuario != null) {
                cadastrar(usuario);
            }
        });
        btnAlt.setOnClickListener(v -> {
            Usuario usuario = lerFormulario();
            if (usuario != null) {
                usuario.setCodigo(codigoEdicao);
                alterar(usuario);
            }
        });
        btnExc.setOnClickListener(v -> confirmarExclusao());
        btnCancelar.setOnClickListener(v -> finish());

        if (edicao && !dadosCarregados) {
            carregarUsuario();
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putBoolean(ESTADO_CARREGADO, dadosCarregados);
    }

    // ===== Estado da tela =====

    private void definirOcupado(boolean ocupado) {
        this.ocupado = ocupado;
        progresso.setVisibility(ocupado ? View.VISIBLE : View.INVISIBLE);
        atualizarBotoes();
    }

    /** Cadastrar só no modo novo; Alterar e Excluir só na edição, depois de carregar o registro. */
    private void atualizarBotoes() {
        boolean edicao = codigoEdicao != 0;
        btnCad.setEnabled(!ocupado && !edicao);
        btnAlt.setEnabled(!ocupado && edicao && dadosCarregados);
        btnExc.setEnabled(!ocupado && edicao && dadosCarregados);
        btnCancelar.setEnabled(true);
    }

    private void avisar(String mensagem) {
        Toast.makeText(this, mensagem, Toast.LENGTH_LONG).show();
    }

    // ===== Formulário e validação =====

    private int marcarErro(EditText campo, int mensagem, int primeiroErro) {
        campo.setError(getString(mensagem));
        return primeiroErro != 0 ? primeiroErro : campo.getId();
    }

    /** Valida os campos e retorna o usuário (CPF, telefone e CEP somente com dígitos) ou null se houver erro. */
    private Usuario lerFormulario() {
        String nome = edtNome.getText().toString().trim();
        String idadeTexto = edtIdade.getText().toString().trim();
        String cpf = Util.apenasDigitos(edtCpf.getText().toString());
        String telefone = Util.apenasDigitos(edtTelefone.getText().toString());
        String cep = Util.apenasDigitos(edtCep.getText().toString());

        int idade;
        try {
            idade = Integer.parseInt(idadeTexto);
        } catch (NumberFormatException e) {
            idade = -1;
        }

        int primeiroErro = 0;
        if (nome.isEmpty() || nome.length() > 100) {
            primeiroErro = marcarErro(edtNome, R.string.erro_nome, primeiroErro);
        }
        if (idade < 0 || idade > 150) {
            primeiroErro = marcarErro(edtIdade, R.string.erro_idade, primeiroErro);
        }
        if (!Util.cpfValido(cpf)) {
            primeiroErro = marcarErro(edtCpf, R.string.erro_cpf, primeiroErro);
        }
        if (!Util.telefoneValido(telefone)) {
            primeiroErro = marcarErro(edtTelefone, R.string.erro_telefone, primeiroErro);
        }
        if (!Util.cepValido(cep)) {
            primeiroErro = marcarErro(edtCep, R.string.erro_cep, primeiroErro);
        }
        if (primeiroErro != 0) {
            findViewById(primeiroErro).requestFocus();
            Toast.makeText(this, R.string.erro_formulario, Toast.LENGTH_SHORT).show();
            return null;
        }

        Usuario usuario = new Usuario();
        usuario.setNome(nome);
        usuario.setIdade(idade);
        usuario.setCpf(cpf);
        usuario.setTelefone(telefone);
        usuario.setCep(cep);
        return usuario;
    }

    private void preencherFormulario(Usuario usuario) {
        edtNome.setText(usuario.getNome());
        edtIdade.setText(String.valueOf(usuario.getIdade()));
        edtCpf.setText(usuario.getCpf());           // a máscara é aplicada automaticamente
        edtTelefone.setText(usuario.getTelefone());
        edtCep.setText(usuario.getCep());
    }

    // ===== Acesso ao banco de dados =====

    private void carregarUsuario() {
        definirOcupado(true);
        Tarefas.executar(() -> repositorio.consultarPorCodigo(codigoEdicao), new Tarefas.Retorno<Usuario>() {
            @Override
            public void aoConcluir(Usuario usuario) {
                if (isDestroyed()) return;
                if (usuario == null) {
                    avisar(getString(R.string.usuario_nao_encontrado));
                    finish();
                    return;
                }
                preencherFormulario(usuario);
                dadosCarregados = true;
                definirOcupado(false);
            }

            @Override
            public void aoFalhar(Throwable erro) {
                if (isDestroyed()) return;
                avisar(mensagemErro(erro));
                finish();
            }
        });
    }

    private void cadastrar(final Usuario usuario) {
        definirOcupado(true);
        Tarefas.executar(() -> {
            repositorio.cadastrar(usuario);
            return true;
        }, resultadoEscrita(R.string.usuario_cadastrado));
    }

    private void alterar(final Usuario usuario) {
        definirOcupado(true);
        Tarefas.executar(() -> repositorio.atualizar(usuario), resultadoEscrita(R.string.usuario_alterado));
    }

    private void confirmarExclusao() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.dialogo_titulo)
                .setMessage(getString(R.string.confirmar_exclusao_usuario, edtNome.getText().toString().trim()))
                .setPositiveButton(R.string.sim_excluir, (dialogo, botao) -> excluir())
                .setNegativeButton(R.string.nao, null)
                .show();
    }

    private void excluir() {
        definirOcupado(true);
        final int codigo = codigoEdicao;
        Tarefas.executar(() -> repositorio.excluir(codigo), resultadoEscrita(R.string.usuario_excluido));
    }

    /** Retorno comum de cadastrar/alterar/excluir: sucesso volta à consulta; falha mantém o formulário. */
    private Tarefas.Retorno<Boolean> resultadoEscrita(final int mensagemSucesso) {
        return new Tarefas.Retorno<Boolean>() {
            @Override
            public void aoConcluir(Boolean concluido) {
                if (isDestroyed()) return;
                definirOcupado(false);
                if (Boolean.TRUE.equals(concluido)) {
                    Toast.makeText(TelaCadastroUsuario.this, mensagemSucesso, Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    avisar(getString(R.string.usuario_nao_encontrado));
                }
            }

            @Override
            public void aoFalhar(Throwable erro) {
                if (isDestroyed()) return;
                definirOcupado(false);
                avisar(mensagemErro(erro));
            }
        };
    }
}
