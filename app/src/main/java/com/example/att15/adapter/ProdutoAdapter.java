package com.example.att15.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.att15.R;
import com.example.att15.model.Produto;
import com.example.att15.util.Util;

import java.util.ArrayList;
import java.util.List;

/**
 * Lista de produtos: exibe todos os campos de cada registro e os botões Editar/Excluir.
 */
public class ProdutoAdapter extends ArrayAdapter<Produto> {

    public interface AcoesListener {
        void aoEditar(Produto produto);

        void aoExcluir(Produto produto);
    }

    private static class ViewHolder {
        final TextView tvNome, tvCodigo, tvDescricao, tvValor, tvTipo, tvSetor;
        final Button btnEditar, btnExcluir;

        ViewHolder(View v) {
            tvNome = v.findViewById(R.id.tvNome);
            tvCodigo = v.findViewById(R.id.tvCodigo);
            tvDescricao = v.findViewById(R.id.tvDescricao);
            tvValor = v.findViewById(R.id.tvValor);
            tvTipo = v.findViewById(R.id.tvTipo);
            tvSetor = v.findViewById(R.id.tvSetor);
            btnEditar = v.findViewById(R.id.btnEditar);
            btnExcluir = v.findViewById(R.id.btnExcluir);
        }
    }

    private final LayoutInflater inflater;
    private final AcoesListener listener;

    public ProdutoAdapter(@NonNull Context context, @NonNull AcoesListener listener) {
        super(context, 0, new ArrayList<Produto>());
        this.inflater = LayoutInflater.from(context);
        this.listener = listener;
    }

    /** Substitui todo o conteúdo da lista. */
    public void atualizar(List<Produto> produtos) {
        clear();
        addAll(produtos);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public View getView(int posicao, @Nullable View convertView, @NonNull ViewGroup parent) {
        ViewHolder h;
        if (convertView == null) {
            convertView = inflater.inflate(R.layout.item_produto, parent, false);
            h = new ViewHolder(convertView);
            convertView.setTag(h);
        } else {
            h = (ViewHolder) convertView.getTag();
        }

        final Produto produto = getItem(posicao);
        if (produto == null) {
            return convertView;
        }
        Context contexto = getContext();

        h.tvNome.setText(produto.getNome());
        h.tvCodigo.setText(contexto.getString(R.string.rotulo_codigo, produto.getCodigo()));
        h.tvDescricao.setText(contexto.getString(R.string.rotulo_descricao, produto.getDescricao()));
        h.tvValor.setText(contexto.getString(R.string.rotulo_valor, Util.formatarMoeda(produto.getValor())));
        h.tvTipo.setText(contexto.getString(R.string.rotulo_tipo, produto.getTipo()));
        h.tvSetor.setText(contexto.getString(R.string.rotulo_setor, produto.getSetor()));

        h.btnEditar.setOnClickListener(v -> listener.aoEditar(produto));
        h.btnExcluir.setOnClickListener(v -> listener.aoExcluir(produto));
        return convertView;
    }
}
