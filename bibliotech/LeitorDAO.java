
/*
 * Discplina : 2026-PS
 * Projeto   : bibliotech
 * Arquivo   : LeitorDAO.java
 * Autor     : Felipe Dalzoto
 * Descricao : Guarda e busca leitores no MariaDB (aula 48).
*/
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class LeitorDAO {

    private static final String COLUNAS = "SELECT id, nome, matricula, limite_emprestimos FROM leitores ";

    public boolean adicionarLeitor(String nome, String matricula, int limite) {

        if (buscarLeitorPorMatricula(matricula) != null) {
            return false;
        }

        String sql = "INSERT INTO leitores(nome, matricula, limite_emprestimos) " +
                "VALUES (?, ?, ?)";

        try (Connection conexao = Conexao.conectar();
                PreparedStatement comando = conexao.prepareStatement(sql)) {

            comando.setString(1, nome);
            comando.setString(2, matricula);
            comando.setInt(3, limite);

            return comando.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new PersistenciaException(
                    "Não foi possível salvar o leitor.", e);
        }
    }

    public Leitor buscarLeitorPorMatricula(String matricula) {

        String sql = COLUNAS + "WHERE matricula = ?";

        try (Connection conexao = Conexao.conectar();
                PreparedStatement comando = conexao.prepareStatement(sql)) {

            comando.setString(1, matricula);

            try (ResultSet resultado = comando.executeQuery()) {

                if (resultado.next()) {
                    return montar(resultado);
                }
            }

            return null;

        } catch (SQLException e) {
            throw new PersistenciaException(
                    "Não foi possível consultar os leitores.", e);
        }
    }

    public List<Leitor> listarLeitores() {

        List<Leitor> leitores = new ArrayList<>();

        String sql = COLUNAS + "ORDER BY nome";

        try (Connection conexao = Conexao.conectar();
                PreparedStatement comando = conexao.prepareStatement(sql);
                ResultSet resultado = comando.executeQuery()) {

            while (resultado.next()) {
                leitores.add(montar(resultado));
            }

        } catch (SQLException e) {
            throw new PersistenciaException(
                    "Não foi possível consultar os leitores.", e);
        }

        return leitores;
    }

    public boolean excluirLeitor(int id) {

        String sql = "DELETE FROM leitores WHERE id = ?";

        try (Connection conexao = Conexao.conectar();
                PreparedStatement comando = conexao.prepareStatement(sql)) {

            comando.setInt(1, id);

            return comando.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new PersistenciaException(
                    "Não foi possível excluir o leitor.", e);
        }
    }

    // Uma linha da tabela vira um objeto Leitor. Um lugar só para as duas consultas
    private Leitor montar(ResultSet resultado) throws SQLException {
        return new Leitor(
                resultado.getInt("id"),
                resultado.getString("nome"),
                resultado.getString("matricula"),
                resultado.getInt("limite_emprestimos"));
    }
}