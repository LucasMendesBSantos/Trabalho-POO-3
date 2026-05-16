package model;

import java.util.ArrayList;
import java.util.List;

public class Boletim {
    private final String nomeAluno;
    private final List<Nota> notas;

    public Boletim(String nomeAluno) {
        this.nomeAluno = nomeAluno;
        this.notas = new ArrayList<>();
    }

    public String getNomeAluno() { return nomeAluno; }
    public List<Nota> getNotas() { return notas; }

    public void adicionarNota(Nota nota) {
        notas.add(nota);
    }

    public double calcularMedia() {
        if (notas.isEmpty()) return 0.0;
        return notas.stream().mapToInt(Nota::getAcertos).average().orElse(0.0);
    }

    public boolean isAprovado() {
        return calcularMedia() >= 7.0;
    }

    public String getResultado() {
        return isAprovado() ? "APROVADO" : "REPROVADO";
    }
}
