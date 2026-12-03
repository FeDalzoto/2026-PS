
/*
 * Disciplina: 2026-PS
 * Projeto  : bibliotech
 * Arquivo  : TelaPrincipal.java
 * Autor    : seu nome
 * Descricao : a porta de entrada do BiblioTech: um botao para cada janela (Aula 50).
 */
import javax.swing.*;
import java.awt.*;

public class TelaPrincipal extends JFrame {

    public TelaPrincipal() {
        setTitle("BiblioTech");
        setSize(360, 300);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new GridLayout(5, 1, 8, 8));

        JButton botaoLivros = new JButton("Livros");
        JButton botaoLeitores = new JButton("Leitores");
        JButton botaoEmprestimos = new JButton("Empréstimos");
        JButton botaoRelatorios = new JButton("Relatórios");

        add(new JLabel("O que você quer fazer?", JLabel.CENTER));
        add(botaoLivros);
        add(botaoLeitores);
        add(botaoEmprestimos);
        add(botaoRelatorios);

        botaoLivros.addActionListener(
                e -> new TelaLivros().setVisible(true));
        botaoLeitores.addActionListener(
                e -> new TelaLeitores().setVisible(true));
        botaoEmprestimos.addActionListener(
                e -> new TelaEmprestimos().setVisible(true));
        botaoRelatorios.addActionListener(
                e -> new TelaRelatorios().setVisible(true));
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new TelaPrincipal().setVisible(true);
        });
    }
}
