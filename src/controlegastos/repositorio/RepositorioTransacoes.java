package controlegastos.repositorio;

import controlegastos.modelo.Transacao;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Optional;

// Polimorfismo paramétrico: T permite reutilizar o repositório para diferentes subclasses de Transacao.
public final class RepositorioTransacoes<T extends Transacao> implements Repositorio<T> {
    private final LinkedHashMap<Long, T> itens = new LinkedHashMap<>();

    // Adiciona o item ao repositório, indexado pelo seu id.
    @Override
    public void adicionar(T item) { itens.put(item.getId(), item); }

    // Busca o item pelo id, retornando vazio se não existir.
    @Override
    public Optional<T> buscar(long id) { return Optional.ofNullable(itens.get(id)); }

    // Substitui o item de um id existente pelo novo informado.
    @Override
    public void substituir(long id, T item) {
        if (!itens.containsKey(id)) {
            throw new IllegalArgumentException("Transação não encontrada: " + id);
        }
        itens.put(id, item);
    }

    // Remove o item com o id informado, se existir.
    @Override
    public void remover(long id) { itens.remove(id); }

    // Retorna uma cópia da lista de itens na ordem de inserção.
    @Override
    public List<T> listar() { return new ArrayList<>(itens.values()); }
}
