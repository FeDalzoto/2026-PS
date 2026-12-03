
/*
 * Disciplina: 2026-PS
 * Projeto   : bibliotech
 * Arquivo   : TesteEmprestimos.java
 * Autor     : Felipe Dalzoto
 * Descricao : confere, contra o banco, emprestimo e devolucao (Aula 49).
 */
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.List;

public class TesteEmprestimos {

    private static int passaram = 0;
    private static int falharam = 0;

    private static void verificar(String requisito, boolean condicao) {
        if (condicao) {
            passaram = passaram + 1;
            System.out.println("OK      " + requisito);
        } else {
            falharam = falharam + 1;
            System.out.println("FALHOU  " + requisito);
        }
    }

    // Devolve o motivo da recusa, ou null quando o emprestimo foi aceito.
    private static String tentar(EmprestimoDAO dao, int livroId, String matricula) {
        try {
            dao.registrarEmprestimo(livroId, matricula);
            return null;
        } catch (EmprestimoInvalidoException e) {
            return e.getMessage();
        }
    }

    // So o teste apaga historico: no sistema, emprestimo registrado nao some.
    private static void apagarHistorico(int livroId) throws SQLException {
        try (Connection conexao = Conexao.conectar();
                PreparedStatement comando = conexao.prepareStatement(
                        "DELETE FROM emprestimos WHERE livro_id = ?")) {
            comando.setInt(1, livroId);
            comando.executeUpdate();
        }
    }

    private static int idDoLivro(LivroDAO dao, String titulo) {
        List<Livro> achados = dao.buscarLivrosPorTitulo(titulo);
        return achados.isEmpty() ? 0 : achados.get(0).getId();
    }

    public static void main(String[] args) throws SQLException {
        LivroDAO livros = new LivroDAO();
        LeitorDAO leitores = new LeitorDAO();
        EmprestimoDAO dao = new EmprestimoDAO();

        String t1 = "Livro de teste da Aula 49 - um";
        String t2 = "Livro de teste da Aula 49 - dois";
        String m1 = "TESTE-49-A";
        String m2 = "TESTE-49-B";

        limpar(livros, leitores, t1, t2, m1, m2);

        livros.adicionarLivro(t1, "Turma de PS", 2026);
        livros.adicionarLivro(t2, "Turma de PS", 2026);
        leitores.adicionarLeitor("Leitor de Teste A", m1, 1);
        leitores.adicionarLeitor("Leitor de Teste B", m2, 2);
        int l1 = idDoLivro(livros, t1);
        int l2 = idDoLivro(livros, t2);
        int a = leitores.buscarLeitorPorMatricula(m1).getId();

        // RF03: disponibilidade.
        verificar("RF03 livro sem emprestimo esta disponivel", dao.livroDisponivel(l1));

        // RF05: registrar e recusar.
        verificar("RF05 emprestimo de livro disponivel e aceito", tentar(dao, l1, m1) == null);
        verificar("RF05 livro emprestado fica indisponivel", !dao.livroDisponivel(l1));
        verificar("RF05 leitor passa a ter 1 livro em maos", dao.livrosEmMaos(a) == 1);
        verificar("RF05 livro emprestado e recusado para outro leitor",
                "Este livro já está emprestado.".equals(tentar(dao, l1, m2)));
        verificar("RF05 leitor no limite e recusado",
                "O leitor já está no limite de empréstimos.".equals(tentar(dao, l2, m1)));
        verificar("RF05 livro que nao existe e recusado",
                "Livro não encontrado.".equals(tentar(dao, 999999, m1)));
        verificar("RF05 matricula que nao existe e recusada",
                "Leitor não encontrado.".equals(tentar(dao, l2, "NAO-EXISTE")));
        verificar("RF05 emprestimo aparece na lista dos em aberto", naLista(dao, l1));

        // RF04: devolução

        verificar("RF04 devolucao de livro emprestado e aceita", dao.registrarDevolucao(l1));
        verificar("RF04 livro devolvido volta a ficar disponivel", dao.livroDisponivel(l1));
        verificar("RF04 segunda devolucao e recusada", !dao.registrarDevolucao(l1));
        verificar("RF04 livro devolvido sai da lista dos em aberto", !naLista(dao, l1));
        verificar("RF05 livro devolvido pode ser emprestado de novo", tentar(dao, l1, m2) == null);

        limpar(livros, leitores, t1, t2, m1, m2);
        verificar("o teste limpou o que criou",
                idDoLivro(livros, t1) == 0 && leitores.buscarLeitorPorMatricula(m1) == null);

        System.out.println();
        System.out.println(passaram + " passaram, " + falharam + " falharam.");
    }

    private static boolean naLista(EmprestimoDAO dao, int livroId) {
        for (Object[] linha : dao.listarEmAberto()) {
            if ((int) linha[0] == livroId) {
                return true;
            }
        }
        return false;
    }

    private static void limpar(LivroDAO livros, LeitorDAO leitores,
            String t1, String t2, String m1, String m2) throws SQLException {
        for (String titulo : new String[] { t1, t2 }) {
            for (Livro livro : livros.buscarLivrosPorTitulo(titulo)) {
                apagarHistorico(livro.getId());
                livros.excluirLivro(livro.getId());
            }
        }
        for (String matricula : new String[] { m1, m2 }) {
            Leitor leitor = leitores.buscarLeitorPorMatricula(matricula);
            if (leitor != null) {
                leitores.excluirLeitor(leitor.getId());
            }
        }
    }
}