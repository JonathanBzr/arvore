package arvore.genealógica;

import java.util.ArrayList;
import java.util.List;

public class Membro {
    private String nome;
    private Membro pai;
    private Membro mae;
    private List<Membro> filhos;

    public Membro(String nome) {
        this.nome = nome;
        this.filhos = new ArrayList<>();
    }

    public String getNome() { return nome; }
    
    public Membro getPai() { return pai; }
    public void setPai(Membro pai) { this.pai = pai; }
    
    public Membro getMae() { return mae; }
    public void setMae(Membro mae) { this.mae = mae; }
    
    public List<Membro> getFilhos() { return filhos; }
    
    public void adicionarFilho(Membro filho) {
        this.filhos.add(filho);
    }
}