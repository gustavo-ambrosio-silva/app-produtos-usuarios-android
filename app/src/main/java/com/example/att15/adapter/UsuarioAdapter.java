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
import com.example.att15.model.Usuario;
import com.example.att15.util.Util;

import java.util.ArrayList;
import java.util.List;

/**
 * Lista de usuários: exibe todos os campos de cada registro e os botões Editar/Excluir.
 */
public class UsuarioAdapter extends ArrayAdapter<Usuario> {

    public interface AcoesListener {
        void aoEditar(Usuario usuario);

        void aoExcluir(Usuario usuario);
    }

    private static class ViewHolder {
        final TextView tvNome, tvCodigo, tvIdade, tvCpf, tvTelefone, tvCep;
        final Button btnEditar, btnExcluir;

        ViewHolder(View v) {
            tvNome = v.findViewById(R.id.tvNome);
            tvCodigo = v.findViewById(R.id.tvCodigo);
            tvIdade = v.findViewById(R.id.tvIdade);
            tvCpf = v.findViewById(R.id.tvCpf);
            tvTelefone = v.findViewById(R.id.tvTelefone);
            tvCep = v.findViewById(R.id.tvCep);
            btnEditar = v.findViewById(R.id.btnEditar);
            btnExcluir = v.findViewById(R.id.btnExcluir);
        }
    }

    private final LayoutInflater inflater;
    private final AcoesListener listener;

    public UsuarioAdapter(@NonNull Context context, @NonNull AcoesListener listener) {
        super(context, 0, new ArrayList<Usuario>());
        this.inflater = LayoutInflater.from(context);
        this.listener = listener;
    }

    /** Substitui todo o conteúdo da lista. */
    public void atualizar(List<Usuario> usuarios) {
        clear();
        addAll(usuarios);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public View getView(int posicao, @Nullable View convertView, @NonNull ViewGroup parent) {
        ViewHolder h;
        if (convertView == null) {
            convertView = inflater.inflate(R.layout.item_usuario, parent, false);
            h = new ViewHolder(convertView);
            convertView.setTag(h);
        } else {
            h = (ViewHolder) convertView.getTag();
        }

        final Usuario usuario = getItem(posicao);
        if (usuario == null) {
            return convertView;
        }
        Context contexto = getContext();

        h.tvNome.setText(usuario.getNome());
        h.tvCodigo.setText(contexto.getString(R.string.rotulo_codigo, usuario.getCodigo()));
        h.tvIdade.setText(contexto.getString(R.string.rotulo_idade, usuario.getIdade()));
        h.tvCpf.setText(contexto.getString(R.string.rotulo_cpf, Util.formatarCpf(usuario.getCpf())));
        h.tvTelefone.setText(contexto.getString(R.string.rotulo_telefone, Util.formatarTelefone(usuario.getTelefone())));
        h.tvCep.setText(contexto.getString(R.string.rotulo_cep, Util.formatarCep(usuario.getCep())));

        h.btnEditar.setOnClickListener(v -> listener.aoEditar(usuario));
        h.btnExcluir.setOnClickListener(v -> listener.aoExcluir(usuario));
        return convertView;
    }
}
