package com.example.att15.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.SQLException;
import android.database.sqlite.SQLiteDatabase;

import com.example.att15.model.Usuario;
import com.example.att15.util.Util;

import java.util.ArrayList;
import java.util.List;

/**
 * Operações de usuário no banco local (tabela tbUsuario).
 * Os métodos acessam o banco e devem ser chamados fora da thread principal (ver {@link Tarefas}).
 */
public class UsuarioRepository {

    private final BancoHelper banco;

    public UsuarioRepository(Context contexto) {
        this(BancoHelper.getInstance(contexto));
    }

    public UsuarioRepository(BancoHelper banco) {
        this.banco = banco;
    }

    /** select * from tbUsuario */
    public List<Usuario> listar() {
        SQLiteDatabase db = banco.getReadableDatabase();
        List<Usuario> usuarios = new ArrayList<>();
        try (Cursor cursor = db.query(BancoHelper.TB_USUARIO, null, null, null, null, null, "codigo ASC")) {
            while (cursor.moveToNext()) {
                usuarios.add(montar(cursor));
            }
        }
        return usuarios;
    }

    /** select * from tbUsuario where codigo = ? (null se não existir) */
    public Usuario consultarPorCodigo(int codigo) {
        SQLiteDatabase db = banco.getReadableDatabase();
        try (Cursor cursor = db.query(BancoHelper.TB_USUARIO, null, "codigo = ?",
                new String[]{String.valueOf(codigo)}, null, null, null)) {
            return cursor.moveToFirst() ? montar(cursor) : null;
        }
    }

    /** Pesquisa parcial pelo nome, sem diferenciar maiúsculas, minúsculas e acentos. */
    public List<Usuario> pesquisarPorNome(String termo) {
        String procurado = Util.normalizarBusca(termo);
        List<Usuario> todos = listar();
        if (procurado.isEmpty()) {
            return todos;
        }
        List<Usuario> encontrados = new ArrayList<>();
        for (Usuario usuario : todos) {
            if (Util.normalizarBusca(usuario.getNome()).contains(procurado)) {
                encontrados.add(usuario);
            }
        }
        return encontrados;
    }

    /** insert into tbUsuario; retorna o código gerado. */
    public long cadastrar(Usuario usuario) {
        long codigo = banco.getWritableDatabase().insert(BancoHelper.TB_USUARIO, null, valores(usuario));
        if (codigo == -1) {
            throw new SQLException("Não foi possível gravar o usuário.");
        }
        return codigo;
    }

    /** update tbUsuario ... where codigo = ?; retorna false se o código não existir. */
    public boolean atualizar(Usuario usuario) {
        int afetados = banco.getWritableDatabase().update(BancoHelper.TB_USUARIO, valores(usuario),
                "codigo = ?", new String[]{String.valueOf(usuario.getCodigo())});
        return afetados > 0;
    }

    /** delete from tbUsuario where codigo = ?; retorna false se o código não existir. */
    public boolean excluir(int codigo) {
        int afetados = banco.getWritableDatabase().delete(BancoHelper.TB_USUARIO,
                "codigo = ?", new String[]{String.valueOf(codigo)});
        return afetados > 0;
    }

    private static ContentValues valores(Usuario usuario) {
        ContentValues valores = new ContentValues();
        valores.put("nome", usuario.getNome());
        valores.put("idade", usuario.getIdade());
        valores.put("cpf", usuario.getCpf());
        valores.put("telefone", usuario.getTelefone());
        valores.put("cep", usuario.getCep());
        return valores;
    }

    private static Usuario montar(Cursor cursor) {
        Usuario usuario = new Usuario();
        usuario.setCodigo(cursor.getInt(cursor.getColumnIndexOrThrow("codigo")));
        usuario.setNome(cursor.getString(cursor.getColumnIndexOrThrow("nome")));
        usuario.setIdade(cursor.getInt(cursor.getColumnIndexOrThrow("idade")));
        usuario.setCpf(cursor.getString(cursor.getColumnIndexOrThrow("cpf")));
        usuario.setTelefone(cursor.getString(cursor.getColumnIndexOrThrow("telefone")));
        usuario.setCep(cursor.getString(cursor.getColumnIndexOrThrow("cep")));
        return usuario;
    }
}
