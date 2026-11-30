package com.example.att15;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;

import com.example.att15.data.ProdutoRepository;
import com.example.att15.data.Tarefas;
import com.example.att15.model.Produto;
import com.example.att15.util.MascaraTextWatcher;
import com.example.att15.util.Util;

import java.math.BigDecimal;

/**
 * Cadastro e edição de produto.
 * Sem extra EXTRA_CODIGO: novo cadastro (botão Cadastrar).
 * Com EXTRA_CODIGO: o produto é consultado por código, preenche o formulário e permite Alterar/Excluir.
 */
public class TelaCadastroProduto extends BaseActivity {

    public static final String EXTRA_CODIGO = "codigo";
    private static final String ESTADO_CARREGADO = "dadosCarregados";

    private Button btnCad, btnAlt, btnExc, btnCancelar;
    private EditText edtNome, edtDescricao, edtValor, edtTipo, edtSetor;
    private TextView txtCodigoEdicao;
    private ProgressBar progresso;

    private ProdutoRepository repositorio;
    private int codigoEdicao = 0;      // 0 = novo produto
    private boolean dadosCarregados = false;
    private boolean ocupado = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        codigoEdicao = getIntent().getIntExtra(EXTRA_CODIGO, 0);
        boolean edicao = codigoEdicao != 0;
        iniciarTela(R.layout.activity_tela_cadastro_produto,
                getString(edicao ? R.string.titulo_edicao_produto : R.string.titulo_cadastro_produto), true);

        btnCad = findViewById(R.id.btnCad);
        btnAlt = findViewById(R.id.btnAlt);
        btnExc = findViewById(R.id.btnExc);
        btnCancelar = findViewById(R.id.btnCancelar);
        edtNome = findViewById(R.id.edtNome);
        edtDescricao = findViewById(R.id.edtDescricao);
        edtValor = findViewById(R.id.edtValor);
        edtTipo = findViewById(R.id.edtTipo);
        edtSetor = findViewById(R.id.edtSetor);
        txtCodigoEdicao = findViewById(R.id.txtCodigoEdicao);
        progresso = findViewById(R.id.progresso);

        MascaraTextWatcher.aplicar(edtValor, MascaraTextWatcher.MOEDA);

        repositorio = new ProdutoRepository(this);

        if (edicao) {
            txtCodigoEdicao.setText(getString(R.string.rotulo_codigo, codigoEdicao));
            txtCodigoEdicao.setVisibility(View.VISIBLE);
        }
        dadosCarregados = savedInstanceState != null && savedInstanceState.getBoolean(ESTADO_CARREGADO, false);
        atualizarBotoes();

        btnCad.setOnClickListener(v -> {
            Produto produto = lerFormulario();
            if (produto != null) {
                cadastrar(produto);
            }
        });
        btnAlt.setOnClickListener(v -> {
            Produto produto = lerFormulario();
            if (produto != null) {
                produto.setCodigo(codigoEdicao);
                alterar(produto);
            }
        });
        btnExc.setOnClickListener(v -> confirmarExclusao());
        btnCancelar.setOnClickListener(v -> finish());

        if (edicao && !dadosCarregados) {
            carregarProduto();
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

    /** Valida os campos e retorna o produto ou null se houver erro. */
    private Produto lerFormulario() {
        String nome = edtNome.getText().toString().trim();
        String descricao = edtDescricao.getText().toString().trim();
        BigDecimal valor = Util.moedaParaBigDecimal(edtValor.getText().toString());
        String tipo = edtTipo.getText().toString().trim();
        String setor = edtSetor.getText().toString().trim();

        int primeiroErro = 0;
        if (nome.isEmpty() || nome.length() > 100) {
            primeiroErro = marcarErro(edtNome, R.string.erro_nome, primeiroErro);
        }
        if (descricao.isEmpty() || descricao.length() > 200) {
            primeiroErro = marcarErro(edtDescricao, R.string.erro_descricao, primeiroErro);
        }
        if (valor == null) {
            primeiroErro = marcarErro(edtValor, R.string.erro_valor, primeiroErro);
        }
        if (tipo.isEmpty() || tipo.length() > 50) {
            primeiroErro = marcarErro(edtTipo, R.string.erro_tipo, primeiroErro);
        }
        if (setor.isEmpty() || setor.length() > 50) {
            primeiroErro = marcarErro(edtSetor, R.string.erro_setor, primeiroErro);
        }
        if (primeiroErro != 0) {
            findViewById(primeiroErro).requestFocus();
            Toast.makeText(this, R.string.erro_formulario, Toast.LENGTH_SHORT).show();
            return null;
        }

        Produto produto = new Produto();
        produto.setNome(nome);
        produto.setDescricao(descricao);
        produto.setValor(valor);
        produto.setTipo(tipo);
        produto.setSetor(setor);
        return produto;
    }

    private void preencherFormulario(Produto produto) {
        edtNome.setText(produto.getNome());
        edtDescricao.setText(produto.getDescricao());
        edtValor.setText(Util.formatarMoeda(produto.getValor()));
        edtTipo.setText(produto.getTipo());
        edtSetor.setText(produto.getSetor());
    }

    // ===== Acesso ao banco de dados =====

    private void carregarProduto() {
        definirOcupado(true);
        Tarefas.executar(() -> repositorio.consultarPorCodigo(codigoEdicao), new Tarefas.Retorno<Produto>() {
            @Override
            public void aoConcluir(Produto produto) {
                if (isDestroyed()) return;
                if (produto == null) {
                    avisar(getString(R.string.produto_nao_encontrado));
                    finish();
                    return;
                }
                preencherFormulario(produto);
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

    private void cadastrar(final Produto produto) {
        definirOcupado(true);
        Tarefas.executar(() -> {
            repositorio.cadastrar(produto);
            return true;
        }, resultadoEscrita(R.string.produto_cadastrado));
    }

    private void alterar(final Produto produto) {
        definirOcupado(true);
        Tarefas.executar(() -> repositorio.atualizar(produto), resultadoEscrita(R.string.produto_alterado));
    }

    private void confirmarExclusao() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.dialogo_titulo)
                .setMessage(getString(R.string.confirmar_exclusao_produto, edtNome.getText().toString().trim()))
                .setPositiveButton(R.string.sim_excluir, (dialogo, botao) -> excluir())
                .setNegativeButton(R.string.nao, null)
                .show();
    }

    private void excluir() {
        definirOcupado(true);
        final int codigo = codigoEdicao;
        Tarefas.executar(() -> repositorio.excluir(codigo), resultadoEscrita(R.string.produto_excluido));
    }

    /** Retorno comum de cadastrar/alterar/excluir: sucesso volta à consulta; falha mantém o formulário. */
    private Tarefas.Retorno<Boolean> resultadoEscrita(final int mensagemSucesso) {
        return new Tarefas.Retorno<Boolean>() {
            @Override
            public void aoConcluir(Boolean concluido) {
                if (isDestroyed()) return;
                definirOcupado(false);
                if (Boolean.TRUE.equals(concluido)) {
                    Toast.makeText(TelaCadastroProduto.this, mensagemSucesso, Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    avisar(getString(R.string.produto_nao_encontrado));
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
