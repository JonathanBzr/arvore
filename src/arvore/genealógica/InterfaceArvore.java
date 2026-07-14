package arvore.genealógica;

import javax.swing.*;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.DefaultTreeModel;
import java.awt.*;

public class InterfaceArvore extends JFrame {
    private ArvoreGenealogica arvore;
    private JTree treeVisual;
    private JTextField txtMembroExistente;
    private JTextField txtNovoMembro;
    private JComboBox<String> cbRelacao;

    public InterfaceArvore(String nomeRaiz) {
        // Inicializa a regra de negócios
        this.arvore = new ArvoreGenealogica(nomeRaiz);

        // Configurações da Janela Principal
        setTitle("Árvore Genealógica Interativa");
        setSize(600, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Cria o painel superior (Formulário de Inserção)
        JPanel painelTopo = criarPainelFormulario();
        add(painelTopo, BorderLayout.NORTH);

        // Cria a árvore visual no centro
        treeVisual = new JTree();
        atualizarArvoreVisual();
        JScrollPane scrollPane = new JScrollPane(treeVisual);
        add(scrollPane, BorderLayout.CENTER);
    }

    private JPanel criarPainelFormulario() {
        // Painel principal do topo com margens (padding) de 15 pixels nas bordas
        JPanel panelPrincipal = new JPanel(new BorderLayout());
        panelPrincipal.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // Painel para organizar os campos (2 linhas, 3 colunas, com espaços entre eles)
        JPanel painelCampos = new JPanel(new GridLayout(2, 3, 15, 5)); 

        // Primeira Linha: Labels
        painelCampos.add(new JLabel("Membro Existente (Nome):"));
        painelCampos.add(new JLabel("Novo Membro (Nome):"));
        painelCampos.add(new JLabel("Relação:"));

        // Instanciando os inputs
        txtMembroExistente = new JTextField();
        txtNovoMembro = new JTextField();
        cbRelacao = new JComboBox<>(new String[]{"Filho", "Pai", "Mae"});

        // Segunda Linha: Campos de Entrada
        painelCampos.add(txtMembroExistente);
        painelCampos.add(txtNovoMembro);
        painelCampos.add(cbRelacao);

        // Painel separado para o botão, alinhando-o à direita
        JPanel painelBotao = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnAdicionar = new JButton("Adicionar à Árvore");
        btnAdicionar.setCursor(new Cursor(Cursor.HAND_CURSOR)); // Muda o mouse para a "mãozinha"
        
        // Regra do Botão Adicionar
        btnAdicionar.addActionListener(e -> {
            String existente = txtMembroExistente.getText().trim();
            String novo = txtNovoMembro.getText().trim();
            String relacao = cbRelacao.getSelectedItem().toString();

            if (existente.isEmpty() || novo.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Preencha todos os campos de nome!", "Aviso", JOptionPane.WARNING_MESSAGE);
                return;
            }

            boolean sucesso = arvore.adicionarMembro(existente, novo, relacao);
            if (sucesso) {
                JOptionPane.showMessageDialog(this, "Membro adicionado com sucesso!", "Sucesso", JOptionPane.INFORMATION_MESSAGE);
                txtMembroExistente.setText("");
                txtNovoMembro.setText("");
                atualizarArvoreVisual(); 
            } else {
                JOptionPane.showMessageDialog(this, "Erro: Membro existente '" + existente + "' não encontrado.", "Erro", JOptionPane.ERROR_MESSAGE);
            }
        });
        
        painelBotao.add(btnAdicionar);

        // Montando as partes no painel principal
        panelPrincipal.add(painelCampos, BorderLayout.CENTER);
        panelPrincipal.add(painelBotao, BorderLayout.SOUTH);

        return panelPrincipal;
    }

    // Método que converte a classe Membro para os nós visuais do JTree
    // Método que converte a lista de membros para os nós visuais do JTree
    private void atualizarArvoreVisual() {
        // Cria um nó invisível/virtual de topo para agrupar as linhagens
        DefaultMutableTreeNode noVisualRaiz = new DefaultMutableTreeNode("Família");
        
        // Pega todas as pessoas que são o "topo" de suas linhas (ex: seu pai e sua mãe)
        java.util.List<Membro> ancestraisTop = arvore.obterAncestraisTop();
        
        for (Membro ancestral : ancestraisTop) {
            noVisualRaiz.add(converterParaNoVisual(ancestral));
        }

        DefaultTreeModel modelo = new DefaultTreeModel(noVisualRaiz);
        treeVisual.setModel(modelo);
        
        // Expande todas as linhas automaticamente
        for (int i = 0; i < treeVisual.getRowCount(); i++) {
            treeVisual.expandRow(i);
        }
    }

    // Método recursivo para montar a hierarquia na interface
    private DefaultMutableTreeNode converterParaNoVisual(Membro membro) {
        if (membro == null) return null;
        
        DefaultMutableTreeNode noVisual = new DefaultMutableTreeNode(membro.getNome());
        for (Membro filho : membro.getFilhos()) {
            noVisual.add(converterParaNoVisual(filho));
        }
        return noVisual;
    }
}