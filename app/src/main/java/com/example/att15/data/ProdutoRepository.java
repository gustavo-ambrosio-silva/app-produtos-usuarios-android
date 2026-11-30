package com.example.att15.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.SQLException;
import android.database.sqlite.SQLiteDatabase;

import com.example.att15.model.Produto;
import com.example.att15.util.Util;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

/**
 * Operações de produto no banco local (tabela tbProduto).
 * Os métodos acessam o banco e devem ser chamados fora da thread principal (ver {@link Tarefas}).
 * O valor é gravado em centavos (inteiro) e convertido de/para BigDecimal.
 */
public class ProdutoRepository {

    private final BancoHelper banco;

    public ProdutoRepository(Context contexto) {
        this(BancoHelper.getInstance(contexto));
    }

    public ProdutoRepository(BancoHelper banco) {
        this.banco = banco;
    }

    /** select * from tbProduto */
    public List<Produto> listar() {
        SQLiteDatabase db = banco.getReadableDatabase();
        List<Produto> produtos = new ArrayList<>();
        try (Cursor cursor = db.query(BancoHelper.TB_PRODUTO, null, null, null, null, null, "codigo ASC")) {
            while (cursor.moveToNext()) {
                produtos.add(montar(cursor));
            }
        }
        return produtos;
    }

    /** select * from tbProduto where codigo = ? (null se não existir) */
    public Produto consultarPorCodigo(int codigo) {
        SQLiteDatabase db = banco.getReadableDatabase();
        try (Cursor cursor = db.query(BancoHelper.TB_PRODUTO, null, "codigo = ?",
                new String[]{String.valueOf(codigo)}, null, null, null)) {
            return cursor.moveToFirst() ? montar(cursor) : null;
        }
    }

    /** Pesquisa parcial pelo nome, sem diferenciar maiúsculas, minúsculas e acentos. */
    public List<Produto> pesquisarPorNome(String termo) {
        String procurado = Util.normalizarBusca(termo);
        List<Produto> todos = listar();
        if (procurado.isEmpty()) {
            return todos;
        }
        List<Produto> encontrados = new ArrayList<>();
        for (Produto produto : todos) {
            if (Util.normalizarBusca(produto.getNome()).contains(procurado)) {
                encontrados.add(produto);
            }
        }
        return encontrados;
    }

    /** insert into tbProduto; retorna o código gerado. */
    public long cadastrar(Produto produto) {
        long codigo = banco.getWritableDatabase().insert(BancoHelper.TB_PRODUTO, null, valores(produto));
        if (codigo == -1) {
            throw new SQLException("Não foi possível gravar o produto.");
        }
        return codigo;
    }

    /** update tbProduto ... where codigo = ?; retorna false se o código não existir. */
    public boolean atualizar(Produto produto) {
        int afetados = banco.getWritableDatabase().update(BancoHelper.TB_PRODUTO, valores(produto),
                "codigo = ?", new String[]{String.valueOf(produto.getCodigo())});
        return afetados > 0;
    }

    /** delete from tbProduto where codigo = ?; retorna false se o código não existir. */
    public boolean excluir(int codigo) {
        int afetados = banco.getWritableDatabase().delete(BancoHelper.TB_PRODUTO,
                "codigo = ?", new String[]{String.valueOf(codigo)});
        return afetados > 0;
    }

    static long paraCentavos(BigDecimal valor) {
        return valor.setScale(2, RoundingMode.HALF_UP).movePointRight(2).longValueExact();
    }

    static BigDecimal deCentavos(long centavos) {
        return BigDecimal.valueOf(centavos, 2);
    }

    private static ContentValues valores(Produto produto) {
        ContentValues valores = new ContentValues();
        valores.put("nome", produto.getNome());
        valores.put("descricao", produto.getDescricao());
        valores.put("valor", paraCentavos(produto.getValor()));
        valores.put("tipo", produto.getTipo());
        valores.put("setor", produto.getSetor());
        return valores;
    }

    private static Produto montar(Cursor cursor) {
        Produto produto = new Produto();
        produto.setCodigo(cursor.getInt(cursor.getColumnIndexOrThrow("codigo")));
        produto.setNome(cursor.getString(cursor.getColumnIndexOrThrow("nome")));
        produto.setDescricao(cursor.getString(cursor.getColumnIndexOrThrow("descricao")));
        produto.setValor(deCentavos(cursor.getLong(cursor.getColumnIndexOrThrow("valor"))));
        produto.setTipo(cursor.getString(cursor.getColumnIndexOrThrow("tipo")));
        produto.setSetor(cursor.getString(cursor.getColumnIndexOrThrow("setor")));
        return produto;
    }
}
