package com.example.att15.data;

import android.os.Handler;
import android.os.Looper;

import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Executa as operações do banco de dados fora da thread principal e entrega o resultado
 * (ou a falha) na thread principal, onde a interface pode ser atualizada.
 * Uma única thread processa as tarefas em ordem: uma consulta feita depois de uma gravação
 * sempre enxerga o resultado dessa gravação.
 */
public final class Tarefas {

    /** Retorno executado na thread principal. */
    public interface Retorno<T> {
        void aoConcluir(T resultado);

        void aoFalhar(Throwable erro);
    }

    private static final ExecutorService EXECUTOR = Executors.newSingleThreadExecutor();
    private static final Handler PRINCIPAL = new Handler(Looper.getMainLooper());

    private Tarefas() {
    }

    public static <T> void executar(final Callable<T> tarefa, final Retorno<T> retorno) {
        EXECUTOR.execute(() -> {
            T resultado = null;
            Exception falha = null;
            try {
                resultado = tarefa.call();
            } catch (Exception e) {
                falha = e;
            }
            final T resultadoFinal = resultado;
            final Exception falhaFinal = falha;
            PRINCIPAL.post(() -> {
                if (falhaFinal != null) {
                    retorno.aoFalhar(falhaFinal);
                } else {
                    retorno.aoConcluir(resultadoFinal);
                }
            });
        });
    }
}
