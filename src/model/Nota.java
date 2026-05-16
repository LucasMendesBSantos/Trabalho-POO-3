package model;

public class Nota {
    private final Aluno aluno;
    private final Disciplina disciplina;
    private final int acertos;

    public Nota(Aluno aluno, Disciplina disciplina, int acertos) {
        this.aluno = aluno;
        this.disciplina = disciplina;
        this.acertos = acertos;
    }

    public Aluno getAluno() { return aluno; }
    public Disciplina getDisciplina() { return disciplina; }
    public int getAcertos() { return acertos; }
}
