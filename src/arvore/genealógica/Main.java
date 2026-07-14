package arvore.genealógica;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        // Pede o nome do membro fundador através de uma janelinha (Popup)
        String nomeRaiz = JOptionPane.showInputDialog(null, "Digite o nome do membro fundador da família:", "Iniciar Árvore", JOptionPane.QUESTION_MESSAGE);
        
        // Se o usuário cancelar ou deixar vazio, encerra o programa
        if (nomeRaiz == null || nomeRaiz.trim().isEmpty()) {
            JOptionPane.showMessageDialog(null, "Nenhum nome inserido. O programa será encerrado.");
            System.exit(0);
        }

        // Inicia a interface gráfica de forma segura nas threads do Swing
        SwingUtilities.invokeLater(() -> {
            InterfaceArvore janela = new InterfaceArvore(nomeRaiz.trim());
            janela.setVisible(true);
        });
    }
}