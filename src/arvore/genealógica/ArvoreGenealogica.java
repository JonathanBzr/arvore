package arvore.genealógica;

import java.util.ArrayList;
import java.util.List;

public class ArvoreGenealogica {
    private List<Membro> membros;

    public ArvoreGenealogica(String nomeRaiz) {
        this.membros = new ArrayList<>();
        this.membros.add(new Membro(nomeRaiz));
    }

    // OPERAÇÃO: Busca (Agora 100% segura, varrendo a lista global)
    public Membro buscar(String nome) {
        for (Membro m : membros) {
            if (m.getNome().equalsIgnoreCase(nome)) {
                return m;
            }
        }
        return null;
    }

    // OPERAÇÃO: Inserção Corrigida para múltiplos pais
    public boolean adicionarMembro(String nomeExistente, String nomeNovoMembro, String relacao) {
        Membro existente = buscar(nomeExistente);
        if (existente == null) return false;

        // Evita duplicar o mesmo nome na árvore
        if (buscar(nomeNovoMembro) != null) {
            return false; 
        }

        Membro novoMembro = new Membro(nomeNovoMembro);
        
        if (relacao.equalsIgnoreCase("filho")) {
            existente.adicionarFilho(novoMembro);
            novoMembro.setPai(existente); 
        } else if (relacao.equalsIgnoreCase("pai")) {
            existente.setPai(novoMembro);
            novoMembro.adicionarFilho(existente);
        } else if (relacao.equalsIgnoreCase("mae")) {
            existente.setMae(novoMembro);
            novoMembro.adicionarFilho(existente);
        } else {
            return false;
        }

        membros.add(novoMembro); // Guarda na lista global
        return true;
    }

    // OPERAÇÃO: Remoção
    public boolean removerMembro(String nome) {
        Membro alvo = buscar(nome);
        if (alvo == null) return false;

        if (alvo.getPai() != null) alvo.getPai().getFilhos().remove(alvo);
        if (alvo.getMae() != null) alvo.getMae().getFilhos().remove(alvo);
        
        removerDescendentes(alvo);
        return true;
    }

    private void removerDescendentes(Membro membro) {
        for (Membro filho : new ArrayList<>(membro.getFilhos())) {
            removerDescendentes(filho);
        }
        membros.remove(membro);
    }

    // Encontra os "Patriarcas/Matriarcas" (quem não tem pai nem mãe cadastrados)
    public List<Membro> obterAncestraisTop() {
        List<Membro> tops = new ArrayList<>();
        for (Membro m : membros) {
            if (m.getPai() == null && m.getMae() == null) {
                tops.add(m);
            }
        }
        return tops;
    }
}