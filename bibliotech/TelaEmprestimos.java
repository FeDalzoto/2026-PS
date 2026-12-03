/*
 * Disciplina: 2026-PS
 * Projeto   : bibliotech
 * Arquivo   : TelaEmprestimos.java
 * Autor     : Felipe Dalzoto
 * Descricao : a janela do balcao: emprestar e devolver (Aula 49).
 */
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class TelaEmprestimos extends JFrame {

    private final EmprestimoDAO dao = new EmprestimoDAO();

    private final DefaultTableModel modelo;

    private final JTextField campoLivro = new JTextField(5);
    private final JTextField campoMatricula = new JTextField(10);

    private final JLabel status = new JLabel("Pronto.");

    public TelaEmprestimos() {

        setTitle("BiblioTech - Empréstimos");
        setSize(860, 420);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(8, 8));

        modelo = new DefaultTableModel(
            new Object[]{
                "ID do livro", "Livro", "Leitor", "Matrícula",
                "Retirada", "Devolver até"
            }, 0
        ) {
            @Override
            public boolean isCellEditable(int linha, int coluna) {
                return false;
            }
        };

        add(new JScrollPane(new JTable(modelo)), BorderLayout.CENTER);

        JPanel balcao = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton botaoEmprestar = new JButton("Emprestar");
        JButton botaoDevolver = new JButton("Devolver");
        JButton botaoAtualizar = new JButton("Atualizar");

        balcao.add(new JLabel("ID do livro:"));
        balcao.add(campoLivro);
        balcao.add(new JLabel("Matrícula do leitor:"));
        balcao.add(campoMatricula);
        balcao.add(botaoEmprestar);
        balcao.add(botaoDevolver);
        balcao.add(botaoAtualizar);

        add(balcao, BorderLayout.NORTH);
        add(status, BorderLayout.SOUTH);

        botaoEmprestar.addActionListener(e -> emprestar());
        botaoDevolver.addActionListener(e -> devolver());
        botaoAtualizar.addActionListener(e -> carregarEmprestimos());

        carregarEmprestimos();
    }

    private void carregarEmprestimos() {

        try {

            List<Object[]> linhas = dao.listarEmAberto();

            modelo.setRowCount(0);

            for (Object[] linha : linhas) {
                modelo.addRow(linha);
            }

            status.setText("Livros emprestados agora: " + linhas.size());

        } catch (PersistenciaException e) {
            avisarBancoFora();
        }
    }

    // Devolve o numero digitado, ou -1 depois de avisar que nao e um numero.
    private int lerIdDoLivro() {

        try {
            return Integer.parseInt(campoLivro.getText().trim());

        } catch (NumberFormatException e) {

            JOptionPane.showMessageDialog(
                this,
                "O ID do livro deve ser um número inteiro."
            );

            return -1;
        }
    }

    private void emprestar() {

        status.setText("Pronto.");

        int livroId = lerIdDoLivro();

        if (livroId == -1) {
            return;
        }

        String matricula = campoMatricula.getText().trim();

        try {

            dao.registrarEmprestimo(livroId, matricula);

            carregarEmprestimos();
            status.setText(
                "Empréstimo registrado. Prazo: " +
                EmprestimoDAO.PRAZO_DIAS + " dias."
            );

        } catch (EmprestimoInvalidoException e) {

            JOptionPane.showMessageDialog(
                this,
                e.getMessage()
            );

        } catch (PersistenciaException e) {
            avisarBancoFora();
        }
    }

    private void devolver() {

        status.setText("Pronto.");

        int livroId = lerIdDoLivro();

        if (livroId == -1) {
            return;
        }

        try {

            boolean devolveu = dao.registrarDevolucao(livroId);

            if (devolveu) {

                carregarEmprestimos();
                status.setText("Devolução registrada.");

            } else {

                JOptionPane.showMessageDialog(
                    this,
                    "Este livro não está emprestado."
                );
            }

        } catch (PersistenciaException e) {
            avisarBancoFora();
        }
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
            new TelaEmprestimos().setVisible(true);
        });
    }
}