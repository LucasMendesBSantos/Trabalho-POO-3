package model;

import java.util.ArrayList;
import java.util.List;

public class Disciplina {
    private final String nome;
    private final List<Aluno> alunos;

    public Disciplina(String nome) {
        this.nome = nome;
        this.alunos = new ArrayList<>();
    }

    public Disciplina(String nome, List<Aluno> alunos) {
        this.nome = nome;
        this.alunos = new ArrayList<>(alunos);
    }

    public String getNome() { return nome; }
    public List<Aluno> getAlunos() { return alunos; }

    public void adicionarAluno(Aluno aluno) {
        alunos.add(aluno);
    }
}
