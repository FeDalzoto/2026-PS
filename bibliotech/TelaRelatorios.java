
/*
 * Disciplina: 2026-PS
 * Projeto   : bibliotech
 * Arquivo   : TelaRelatorios.java
 * Autor     : Felipe Dalzoto
 * Descricao : a janela dos relatorios: quatro perguntas, uma tabela (Aula 50).
 */
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class TelaRelatorios extends JFrame {

    private final RelatorioDAO dao = new RelatorioDAO();

    private final DefaultTableModel modelo = new DefaultTableModel() {
        @Override
        public boolean isCellEditable(int linha, int coluna) {
            return false;
        }
    };

    private final JLabel status = new JLabel("Escolha um relatório.");

    public TelaRelatorios() {

        setTitle("BiblioTech - Relatórios");
        setSize(860, 420);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(8, 8));

        add(new JScrollPane(new JTable(modelo)), BorderLayout.CENTER);

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton botaoAcervo = new JButton("Acervo e situação");
        JButton botaoEmAberto = new JButton("Emprestados agora");
        JButton botaoAtrasados = new JButton("Atrasados");
        JButton botaoPorLeitor = new JButton("Por leitor");

        botoes.add(botaoAcervo);
        botoes.add(botaoEmAberto);
        botoes.add(botaoAtrasados);
        botoes.add(botaoPorLeitor);

        add(botoes, BorderLayout.NORTH);
        add(status, BorderLayout.SOUTH);

        botaoAcervo.addActionListener(e -> acervo());
        botaoEmAberto.addActionListener(e -> emAberto());
        botaoAtrasados.addActionListener(e -> atrasados());
        botaoPorLeitor.addActionListener(e -> porLeitor());
    }

    private void acervo() {
        try {
            mostrar("Acervo e situação",
                RelatorioDAO.COLUNAS_ACERVO, dao.acervoComSituacao());
        } catch (PersistenciaException e) {
            avisarBancoFora();
        }
    }

    private void emAberto() {
        try {
            mostrar("Emprestados agora",
                RelatorioDAO.COLUNAS_EM_ABERTO, dao.emprestimosEmAberto());
        } catch (PersistenciaException e) {
            avisarBancoFora();
        }
    }

    private void atrasados() {
        try {
            mostrar("Atrasados",
                RelatorioDAO.COLUNAS_ATRASADOS, dao.emprestimosAtrasados());
        } catch (PersistenciaException e) {
            avisarBancoFora();
        }
    }

    // Exibe o total de emprestimos e os livros em maos de cada leitor.
    private void porLeitor() {
        try {
            mostrar("Por leitor",
                RelatorioDAO.COLUNAS_POR_LEITOR, dao.emprestimosPorLeitor());
        } catch (PersistenciaException e) {
            avisarBancoFora();
        }
    }

    // Troca as colunas e as linhas da tabela pelas do relatorio pedido.
    private void mostrar(String titulo, String[] colunas, List<Object[]> linhas) {

        modelo.setColumnIdentifiers(colunas);
        modelo.setRowCount(0);

        for (Object[] linha : linhas) {
            modelo.addRow(linha);
        }

        status.setText(titulo + ": " + linhas.size() + " linha(s).");
    }

    private void avisarBancoFora() {

        status.setText("Erro ao consultar o banco.");

        JOptionPane.showMessageDialog(
            this,
            "Não foi possível falar com o banco. " +
            "Verifique a conexão com o MariaDB.",
            "Erro de conexão",
            JOptionPane.ERROR_MESSAGE
        );
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            new TelaRelatorios().setVisible(true);
        });
    }
}
