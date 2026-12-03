
/*
 * Disciplina: 2026-PS
 * Projeto   : bibliotech
 * Arquivo   : RelatorioDAO.java
 * Autor     : Felipe Dalzoto
 * Descricao : as consultas que respondem perguntas da biblioteca (Aula 50).
 */
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class RelatorioDAO {

    public static final String[] COLUNAS_ACERVO = { "ID", "Título", "Autor", "Ano", "Situação" };

    public static final String[] COLUNAS_EM_ABERTO = { "Livro", "Leitor", "Matrícula", "Retirada", "Devolver até" };

    public static final String[] COLUNAS_ATRASADOS = { "Livro", "Leitor", "Matrícula", "Devolver até",
            "Dias de atraso" };

    public static final String[] COLUNAS_POR_LEITOR = { "Leitor", "Matrícula", "Empréstimos", "Em mãos agora" };

    // RF03: cada livro e a situacao dele hoje.
    public List<Object[]> acervoComSituacao() {
        return consultar(
                "SELECT l.id, l.titulo, l.autor, l.ano, " +
                        "IF(e.id IS NULL, 'disponível', 'emprestado') " +
                        "FROM livros l " +
                        "LEFT JOIN emprestimos e " +
                        "ON e.livro_id = l.id AND e.data_devolucao IS NULL " +
                        "ORDER BY l.titulo",
                5);
    }

    // HU03: quem esta com cada exemplar.
    public List<Object[]> emprestimosEmAberto() {
        return consultar(
                "SELECT l.titulo, r.nome, r.matricula, " +
                        "e.data_retirada, e.data_prevista " +
                        "FROM emprestimos e " +
                        "JOIN livros l ON l.id = e.livro_id " +
                        "JOIN leitores r ON r.id = e.leitor_id " +
                        "WHERE e.data_devolucao IS NULL " +
                        "ORDER BY e.data_prevista, l.titulo",
                5);
    }

    // HU05: o prazo venceu e o livro nao voltou.
    public List<Object[]> emprestimosAtrasados() {
        return consultar(
                "SELECT l.titulo, r.nome, r.matricula, e.data_prevista, " +
                        "DATEDIFF(CURDATE(), e.data_prevista) " +
                        "FROM emprestimos e " +
                        "JOIN livros l ON l.id = e.livro_id " +
                        "JOIN leitores r ON r.id = e.leitor_id " +
                        "WHERE e.data_devolucao IS NULL " +
                        "AND e.data_prevista < CURDATE() " +
                        "ORDER BY e.data_prevista",
                5);
    }

    // Relatorio: emprestimos feitos e livros que cada leitor tem agora.
    public List<Object[]> emprestimosPorLeitor() {
        return consultar(
                "SELECT r.nome, r.matricula, " +
                        "COUNT(e.id), " +
                        "COALESCE(SUM(CASE WHEN e.data_devolucao IS NULL " +
                        "THEN 1 ELSE 0 END), 0) " +
                        "FROM leitores r " +
                        "LEFT JOIN emprestimos e ON e.leitor_id = r.id " +
                        "GROUP BY r.id, r.nome, r.matricula " +
                        "ORDER BY r.nome",
                4);
    }

    // Roda um SELECT e devolve as linhas, cada uma com `colunas` valores.
    private List<Object[]> consultar(String sql, int colunas) {

        List<Object[]> linhas = new ArrayList<>();

        try (Connection conexao = Conexao.conectar();
                PreparedStatement comando = conexao.prepareStatement(sql);
                ResultSet resultado = comando.executeQuery()) {

            while (resultado.next()) {

                Object[] linha = new Object[colunas];

                for (int i = 0; i < colunas; i++) {
                    linha[i] = resultado.getObject(i + 1);
                }

                linhas.add(linha);
            }

        } catch (SQLException e) {
            throw new PersistenciaException(
                    "Não foi possível gerar o relatório.", e);
        }

        return linhas;
    }
}
