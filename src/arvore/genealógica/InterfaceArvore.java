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
    private JLabel lblStatusLinhagem; // Rótulo para mostrar a ascendência

    public InterfaceArvore(String nomeRaiz) {
        this.arvore = new ArvoreGenealogica(nomeRaiz);

        setTitle("Árvore Genealógica Interativa");
        setSize(700, 550); // Janela levemente maior para acomodar os novos recursos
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

        // Painel Inferior (Bônus: Exibição da Linhagem/Ascendência)
        JPanel painelInferior = new JPanel(new FlowLayout(FlowLayout.LEFT));
        painelInferior.setBorder(BorderFactory.createTitledBorder("Linhagem do Membro Selecionado"));
        lblStatusLinhagem = new JLabel("Clique em um membro da árvore para ver seus pais.");
        painelInferior.add(lblStatusLinhagem);
        add(painelInferior, BorderLayout.SOUTH);

        // Evento que escuta quando o usuário clica em algum nome da árvore
        treeVisual.addTreeSelectionListener(e -> {
            DefaultMutableTreeNode noSelecionado = (DefaultMutableTreeNode) treeVisual.getLastSelectedPathComponent();
            if (noSelecionado != null) {
                String nomePessoa = noSelecionado.toString();
                Membro pessoa = arvore.buscar(nomePessoa);
                
                if (pessoa != null) {
                    String nomePai = (pessoa.getPai() != null) ? pessoa.getPai().getNome() : "Não cadastrado";
                    String nomeMae = (pessoa.getMae() != null) ? pessoa.getMae().getNome() : "Não cadastrado";
                    lblStatusLinhagem.setText("Membro: " + pessoa.getNome() + "  |  Pai: " + nomePai + "  |  Mãe: " + nomeMae);
                    
                    // Facilita o preenchimento automático para inserções rápidas
                    txtMembroExistente.setText(pessoa.getNome());
                }
            }
        });
    }

    private JPanel criarPainelFormulario() {
        JPanel panelPrincipal = new JPanel(new BorderLayout());
        panelPrincipal.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JPanel painelCampos = new JPanel(new GridLayout(2, 3, 15, 5)); 

        painelCampos.add(new JLabel("Membro Existente (Nome):"));
        painelCampos.add(new JLabel("Novo Membro (Nome):"));
        painelCampos.add(new JLabel("Relação:"));

        txtMembroExistente = new JTextField();
        txtNovoMembro = new JTextField();
        cbRelacao = new JComboBox<>(new String[]{"Filho", "Pai", "Mae"});

        painelCampos.add(txtMembroExistente);
        painelCampos.add(txtNovoMembro);
        painelCampos.add(cbRelacao);

        // Painel para os botões de ação (Adicionar e Excluir)
        JPanel painelBotoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        
        // 1. BOTÃO ADICIONAR
        JButton btnAdicionar = new JButton("Adicionar à Árvore");
        btnAdicionar.setCursor(new Cursor(Cursor.HAND_CURSOR));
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
                JOptionPane.showMessageDialog(this, "Erro: Membro existente '" + existente + "' não encontrado ou nome já existente.", "Erro", JOptionPane.ERROR_MESSAGE);
            }
        });

        // 2. BOTÃO EXCLUIR (Novo!)
        JButton btnExcluir = new JButton("Excluir Selecionado");
        btnExcluir.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnExcluir.setBackground(new Color(255, 102, 102)); // Cor avermelhada discreta indicando exclusão
        btnExcluir.addActionListener(e -> {
            DefaultMutableTreeNode noSelecionado = (DefaultMutableTreeNode) treeVisual.getLastSelectedPathComponent();
            
            if (noSelecionado == null || noSelecionado.toString().equals("Família")) {
                JOptionPane.showMessageDialog(this, "Selecione um membro válido na árvore para excluir.", "Aviso", JOptionPane.WARNING_MESSAGE);
                return;
            }

            String nomeParaRemover = noSelecionado.toString();
            
            // Confirmação de segurança (Boa prática de mercado exigida pelo critério de simulação real)
            int resposta = JOptionPane.showConfirmDialog(this, 
                    "Tem certeza que deseja remover '" + nomeParaRemover + "' e toda a sua respectiva descendência?", 
                    "Confirmar Exclusão", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            
            if (resposta == JOptionPane.YES_OPTION) {
                boolean removido = arvore.removerMembro(nomeParaRemover);
                if (removido) {
                    JOptionPane.showMessageDialog(this, "Membro removido com sucesso!", "Sucesso", JOptionPane.INFORMATION_MESSAGE);
                    lblStatusLinhagem.setText("Clique em um membro da árvore para ver seus pais.");
                    txtMembroExistente.setText("");
                    atualizarArvoreVisual();
                } else {
                    JOptionPane.showMessageDialog(this, "Erro ao tentar remover o membro.", "Erro", JOptionPane.ERROR_MESSAGE);
                }
            }
        });
        
        painelBotoes.add(btnExcluir);
        painelBotoes.add(btnAdicionar);

        panelPrincipal.add(painelCampos, BorderLayout.CENTER);
        panelPrincipal.add(painelBotoes, BorderLayout.SOUTH);

        return panelPrincipal;
    }

    private void atualizarArvoreVisual() {
        DefaultMutableTreeNode noVisualRaiz = new DefaultMutableTreeNode("Família");
        java.util.List<Membro> ancestraisTop = arvore.obterAncestraisTop();
        
        for (Membro ancestral : ancestraisTop) {
            noVisualRaiz.add(converterParaNoVisual(ancestral));
        }

        DefaultTreeModel modelo = new DefaultTreeModel(noVisualRaiz);
        treeVisual.setModel(modelo);
        
        for (int i = 0; i < treeVisual.getRowCount(); i++) {
            treeVisual.expandRow(i);
        }
    }

    private DefaultMutableTreeNode converterParaNoVisual(Membro membro) {
        if (membro == null) return null;
        
        DefaultMutableTreeNode noVisual = new DefaultMutableTreeNode(membro.getNome());
        for (Membro  filho : membro.getFilhos()) {
            noVisual.add(converterParaNoVisual(filho));
        }
        return noVisual;
    }
}