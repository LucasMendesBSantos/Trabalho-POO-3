package service;

import model.Aluno;
import model.Boletim;
import model.Disciplina;
import model.Nota;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class GeradorBoletim {

    // Lê arquivos *_notas.txt do diretório e monta boletins por aluno
    public Map<String, Boletim> gerarBoletins(File diretorio) throws IOException {
        File[] arquivos = diretorio.listFiles(
                (d, name) -> name.endsWith("_notas.txt"));
        if (arquivos == null || arquivos.length == 0)
            throw new IOException("Nenhum arquivo de resultado (*_notas.txt) encontrado no diretório.");

        Map<String, Boletim> boletins = new TreeMap<>();

        for (File arquivo : arquivos) {
            String nomeDisciplina = arquivo.getName().replace("_notas.txt", "");
            Disciplina disciplina = new Disciplina(nomeDisciplina);

            try (BufferedReader br = new BufferedReader(new InputStreamReader(
                    new FileInputStream(arquivo), StandardCharsets.UTF_8))) {
                String linha;
                while ((linha = br.readLine()) != null) {
                    linha = linha.trim();
                    if (linha.startsWith("Média") || linha.isEmpty()) continue;
                    int tabIdx = linha.lastIndexOf('\t');
                    if (tabIdx == -1) continue;
                    String nomeAluno = linha.substring(0, tabIdx).trim();
                    int acertos;
                    try {
                        acertos = Integer.parseInt(linha.substring(tabIdx + 1).trim());
                    } catch (NumberFormatException e) {
                        continue;
                    }
                    Aluno aluno = new Aluno(nomeAluno, Collections.emptyList());
                    Nota nota = new Nota(aluno, disciplina, acertos);
                    boletins.computeIfAbsent(nomeAluno, Boletim::new).adicionarNota(nota);
                }
            }
        }
        return boletins;
    }

    public void salvarBoletins(Map<String, Boletim> boletins, File diretorioSaida) throws IOException {
        if (!diretorioSaida.exists()) diretorioSaida.mkdirs();
        for (Boletim b : boletins.values()) {
            File arquivo = new File(diretorioSaida, b.getNomeAluno() + ".txt");
            try (PrintWriter pw = new PrintWriter(new OutputStreamWriter(
                    new FileOutputStream(arquivo), StandardCharsets.UTF_8))) {
                pw.println("Aluno: " + b.getNomeAluno());
                pw.println("=".repeat(40));
                pw.printf("%-25s %s%n", "Disciplina", "Nota");
                pw.println("-".repeat(40));
                for (Nota n : b.getNotas()) {
                    pw.printf("%-25s %d%n", n.getDisciplina().getNome(), n.getAcertos());
                }
                pw.println("-".repeat(40));
                pw.printf("Média: %.2f%n", b.calcularMedia());
                pw.println("Resultado: " + b.getResultado());
            }
        }
    }

    public String formatarBoletim(Boletim b) {
        StringBuilder sb = new StringBuilder();
        sb.append("Aluno: ").append(b.getNomeAluno()).append("\n");
        sb.append("=".repeat(40)).append("\n");
        sb.append(String.format("%-25s %s%n", "Disciplina", "Nota"));
        sb.append("-".repeat(40)).append("\n");
        for (Nota n : b.getNotas()) {
            sb.append(String.format("%-25s %d%n", n.getDisciplina().getNome(), n.getAcertos()));
        }
        sb.append("-".repeat(40)).append("\n");
        sb.append(String.format("Média: %.2f%n", b.calcularMedia()));
        sb.append("Resultado: ").append(b.getResultado()).append("\n");
        return sb.toString();
    }
}
