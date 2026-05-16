package model;

import java.util.List;

public class Aluno {
    private final String nome;
    private final List<Character> respostas;

    public Aluno(String nome, List<Character> respostas) {
        this.nome = nome;
        this.respostas = respostas;
    }

    public String getNome() { return nome; }
    public List<Character> getRespostas() { return respostas; }

    public int calcularAcertos(List<Character> gabarito) {
        boolean todasV = respostas.stream().allMatch(r -> r == 'V');
        boolean todasF = respostas.stream().allMatch(r -> r == 'F');
        if (todasV || todasF) return 0;

        int acertos = 0;
        for (int i = 0; i < Math.min(respostas.size(), gabarito.size()); i++) {
            if (respostas.get(i).equals(gabarito.get(i))) acertos++;
        }
        return acertos;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        respostas.forEach(sb::append);
        return sb + "\t" + nome;
    }
}