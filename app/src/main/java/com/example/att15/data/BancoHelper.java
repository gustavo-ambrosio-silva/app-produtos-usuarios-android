package com.example.att15.data;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

/**
 * Banco de dados SQLite do aplicativo, armazenado no próprio aparelho (arquivo "att15.db").
 * Não depende de computador, servidor ou rede.
 *
 * As tabelas mantêm os nomes e as colunas do banco MySQL do ATT1.5 (tbUsuario e tbProduto).
 * O valor do produto é gravado em centavos (inteiro), o que evita erros de arredondamento.
 */
public class BancoHelper extends SQLiteOpenHelper {

    public static final String NOME_BANCO = "att15.db";
    public static final int VERSAO_BANCO = 1;

    public static final String TB_USUARIO = "tbUsuario";
    public static final String TB_PRODUTO = "tbProduto";

    static final String SQL_CRIAR_USUARIO =
            "CREATE TABLE IF NOT EXISTS " + TB_USUARIO + " ("
                    + "codigo INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + "nome TEXT NOT NULL, "
                    + "idade INTEGER NOT NULL CHECK (idade BETWEEN 0 AND 150), "
                    + "cpf TEXT NOT NULL, "
                    + "telefone TEXT NOT NULL, "
                    + "cep TEXT NOT NULL)";

    static final String SQL_CRIAR_PRODUTO =
            "CREATE TABLE IF NOT EXISTS " + TB_PRODUTO + " ("
                    + "codigo INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + "nome TEXT NOT NULL, "
                    + "descricao TEXT NOT NULL, "
                    + "valor INTEGER NOT NULL CHECK (valor >= 0), "
                    + "tipo TEXT NOT NULL, "
                    + "setor TEXT NOT NULL)";

    private static BancoHelper instancia;

    /** Instância única do banco para todo o aplicativo. */
    public static synchronized BancoHelper getInstance(Context contexto) {
        if (instancia == null) {
            instancia = new BancoHelper(contexto.getApplicationContext());
        }
        return instancia;
    }

    public BancoHelper(Context contexto) {
        super(contexto, NOME_BANCO, null, VERSAO_BANCO);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(SQL_CRIAR_USUARIO);
        db.execSQL(SQL_CRIAR_PRODUTO);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int versaoAntiga, int versaoNova) {
        // Versão 1: não há migrações. Em versões futuras, alterar as tabelas com ALTER TABLE,
        // sem apagar os dados do usuário.
    }
}
