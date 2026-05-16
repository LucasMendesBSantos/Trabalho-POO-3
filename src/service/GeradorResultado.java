package service;

import model.Aluno;
import model.Disciplina;
import model.Nota;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.stream.Collectors;

public class GeradorResultado {

    public Disciplina lerDisciplina(File arquivo) throws IOException {
        String nomeDisciplina = arquivo.getName().replace(".txt", "");
        List<Aluno> alunos = new ArrayList<>();

        try (BufferedReader br = new BufferedReader(new InputStreamReader(
                new FileInputStream(arquivo), StandardCharsets.UTF_8))) {
            String linha;
            while ((linha = br.readLine()) != null) {
                linha = linha.trim();
                if (linha.isEmpty()) continue;
                int tabIdx = linha.lastIndexOf('\t');
                if (tabIdx == -1) continue;
                String respostasStr = linha.substring(0, tabIdx).trim();
                String nomeAluno = linha.substring(tabIdx + 1).trim();
                List<Character> respostas = new ArrayList<>();
                for (char c : respostasStr.toUpperCase().toCharArray()) {
                    if (c == 'V' || c == 'F') respostas.add(c);
                }
                if (respostas.size() == 10 && !nomeAluno.isEmpty()) {
                    alunos.add(new Aluno(nomeAluno, respostas));
                }
            }
        }
        return new Disciplina(nomeDisciplina, alunos);
    }

    public List<Character> lerGabarito(File arquivo) throws IOException {
        try (BufferedReader br = new BufferedReader(new InputStreamReader(
                new FileInputStream(arquivo), StandardCharsets.UTF_8))) {
            String linha = br.readLine();
            if (linha == null) throw new IOException("Gabarito vazio.");
            List<Character> gabarito = new ArrayList<>();
            for (char c : linha.trim().toUpperCase().toCharArray()) {
                if (c == 'V' || c == 'F') gabarito.add(c);
            }
            if (gabarito.size() != 10)
                throw new IOException("Gabarito deve ter exatamente 10 respostas V/F.");
            return gabarito;
        }
    }

    public List<Nota> gerarNotas(Disciplina disciplina, List<Character> gabarito) {
        return disciplina.getAlunos().stream()
                .map(a -> new Nota(a, disciplina, a.calcularAcertos(gabarito)))
                .collect(Collectors.toList());
    }

    public void salvarArquivoAlfabetico(List<Nota> notas, File destino) throws IOException {
        List<Nota> ordenadas = notas.stream()
                .sorted(Comparator.comparing(n -> n.getAluno().getNome()))
                .collect(Collectors.toList());
        try (PrintWriter pw = new PrintWriter(new OutputStreamWriter(
                new FileOutputStream(destino), StandardCharsets.UTF_8))) {
            for (Nota n : ordenadas) {
                pw.println(n.getAluno().getNome() + "\t" + n.getAcertos());
            }
        }
    }

    public void salvarArquivoNotas(List<Nota> notas, File destino) throws IOException {
        List<Nota> ordenadas = notas.stream()
                .sorted(Comparator.comparingInt(Nota::getAcertos).reversed()
                        .thenComparing(n -> n.getAluno().getNome()))
                .collect(Collectors.toList());
        double media = notas.stream().mapToInt(Nota::getAcertos).average().orElse(0.0);
        try (PrintWriter pw = new PrintWriter(new OutputStreamWriter(
                new FileOutputStream(destino), StandardCharsets.UTF_8))) {
            for (Nota n : ordenadas) {
                pw.println(n.getAluno().getNome() + "\t" + n.getAcertos());
            }
            pw.printf("Média da turma: %.2f%n", media);
        }
    }

    public String formatarResultadoAlfabetico(List<Nota> notas) {
        StringBuilder sb = new StringBuilder();
        sb.append("=== Resultado por Ordem Alfabética ===\n");
        sb.append(String.format("%-30s %s%n", "Aluno", "Acertos"));
        sb.append("-".repeat(40)).append("\n");
        notas.stream()
                .sorted(Comparator.comparing(n -> n.getAluno().getNome()))
                .forEach(n -> sb.append(String.format("%-30s %d%n",
                        n.getAluno().getNome(), n.getAcertos())));
        return sb.toString();
    }

    public String formatarResultadoNotas(List<Nota> notas) {
        StringBuilder sb = new StringBuilder();
        sb.append("=== Resultado por Ordem de Notas ===\n");
        sb.append(String.format("%-30s %s%n", "Aluno", "Acertos"));
        sb.append("-".repeat(40)).append("\n");
        notas.stream()
                .sorted(Comparator.comparingInt(Nota::getAcertos).reversed()
                        .thenComparing(n -> n.getAluno().getNome()))
                .forEach(n -> sb.append(String.format("%-30s %d%n",
                        n.getAluno().getNome(), n.getAcertos())));
        double media = notas.stream().mapToInt(Nota::getAcertos).average().orElse(0.0);
        sb.append("-".repeat(40)).append("\n");
        sb.append(String.format("Média da turma: %.2f%n", media));
        return sb.toString();
    }

    public void salvarDisciplina(Disciplina disciplina, File destino) throws IOException {
        try (PrintWriter pw = new PrintWriter(new OutputStreamWriter(
                new FileOutputStream(destino), StandardCharsets.UTF_8))) {
            for (Aluno a : disciplina.getAlunos()) {
                pw.println(a);
            }
        }
    }
}
