/*
 * Disciplina : 2026 - PS
 * Projeto    : bibliotech
 * Arquivo    : Leitor.java
 * Autor      : Felipe Dalzoto
 * Descrição  : Leitor E UM TIPO DE Ususario: herda nome, matricula e entrar().
 */
public class Leitor extends Usuario {

    private int limiteEmprestimos;
    private int livrosEmMaos;
    private int id;


    public Leitor(String nome, String matricula, int limiteEmprestimos){
        super(nome, matricula);
        this.limiteEmprestimos = limiteEmprestimos;
        this.livrosEmMaos = 0;
    }

    public  Leitor(int id, String nome, String matricula, int limiteEmprestimos){
        this(nome, matricula, limiteEmprestimos);
        this.id = id;
    }

    public int getId(){
        return id;
    }

    public int getLimiteEmprestimos(){
        return limiteEmprestimos;
    }

    public int getLivrosEmMaos(){
        return livrosEmMaos;
    }

    public boolean podePegarEmprestado(){
        return livrosEmMaos < limiteEmprestimos;
    }

    public void pegouLivro(){
        this.livrosEmMaos = this.livrosEmMaos + 1;
    }

    public void devolveuLivro(){
        this.livrosEmMaos = this.livrosEmMaos - 1;
    }

    public String toString(){
        return "Leitor " + getNome() + "(" + getMatricula() + " ) - " +  livrosEmMaos + " de " + limiteEmprestimos + "livros";
    }

    
}