package gui;

import model.Disciplina;
import model.Nota;
import service.GeradorResultado;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.io.File;
import java.util.List;

public class GerarResultadoPanel extends JPanel {

    private File arquivoDisciplina = null;
    private File arquivoGabarito = null;
    private List<Nota> notasGeradas = null;
    private String nomeDisciplina = "";

    private final JLabel lblDisciplina = new JLabel("Nenhum arquivo selecionado");
    private final JLabel lblGabarito = new JLabel("Nenhum arquivo selecionado");
    private final JTextArea areaAlfa = new JTextArea();
    private final JTextArea areaNotas = new JTextArea();
    private final GeradorResultado gerador = new GeradorResultado();

    public GerarResultadoPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Painel de seleção de arquivos
        JPanel painelArquivos = new JPanel(new GridBagLayout());
        painelArquivos.setBorder(new TitledBorder("Arquivos de Entrada"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JButton btnDisciplina = new JButton("Abrir Disciplina (.txt)");
        JButton btnGabarito = new JButton("Abrir Gabarito (.txt)");
        JButton btnGerar = new JButton("Gerar Resultado");
        btnGerar.setBackground(new Color(70, 130, 180));
        btnGerar.setForeground(Color.WHITE);
        btnGerar.setFont(btnGerar.getFont().deriveFont(Font.BOLD));

        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        painelArquivos.add(btnDisciplina, gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        painelArquivos.add(lblDisciplina, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        painelArquivos.add(btnGabarito, gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        painelArquivos.add(lblGabarito, gbc);

        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER; gbc.fill = GridBagConstraints.NONE;
        painelArquivos.add(btnGerar, gbc);

        btnDisciplina.addActionListener(e -> selecionarDisciplina());
        btnGabarito.addActionListener(e -> selecionarGabarito());
        btnGerar.addActionListener(e -> gerarResultado());

        // Área de resultado split em dois
        areaAlfa.setEditable(false);
        areaAlfa.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        areaNotas.setEditable(false);
        areaNotas.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));

        JScrollPane scrollAlfa = new JScrollPane(areaAlfa);
        scrollAlfa.setBorder(new TitledBorder("Ordem Alfabética"));
        JScrollPane scrollNotas = new JScrollPane(areaNotas);
        scrollNotas.setBorder(new TitledBorder("Ordem por Notas (com média)"));

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, scrollAlfa, scrollNotas);
        split.setResizeWeight(0.5);

        // Botões de salvar
        JPanel painelSalvar = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnSalvarAlfa = new JButton("Salvar Alfabético");
        JButton btnSalvarNotas = new JButton("Salvar por Notas");
        painelSalvar.add(btnSalvarAlfa);
        painelSalvar.add(btnSalvarNotas);

        btnSalvarAlfa.addActionListener(e -> salvarAlfabetico());
        btnSalvarNotas.addActionListener(e -> salvarPorNotas());

        add(painelArquivos, BorderLayout.NORTH);
        add(split, BorderLayout.CENTER);
        add(painelSalvar, BorderLayout.SOUTH);
    }

    private void selecionarDisciplina() {
        JFileChooser fc = new JFileChooser();
        fc.setDialogTitle("Selecionar arquivo da disciplina");
        if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            arquivoDisciplina = fc.getSelectedFile();
            lblDisciplina.setText(arquivoDisciplina.getName());
            nomeDisciplina = arquivoDisciplina.getName().replace(".txt", "");
        }
    }

    private void selecionarGabarito() {
        JFileChooser fc = new JFileChooser();
        fc.setDialogTitle("Selecionar gabarito");
        if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            arquivoGabarito = fc.getSelectedFile();
            lblGabarito.setText(arquivoGabarito.getName());
        }
    }

    private void gerarResultado() {
        if (arquivoDisciplina == null || arquivoGabarito == null) {
            JOptionPane.showMessageDialog(this,
                    "Selecione o arquivo da disciplina e o gabarito.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            Disciplina disciplina = gerador.lerDisciplina(arquivoDisciplina);
            List<Character> gabarito = gerador.lerGabarito(arquivoGabarito);
            notasGeradas = gerador.gerarNotas(disciplina, gabarito);
            areaAlfa.setText(gerador.formatarResultadoAlfabetico(notasGeradas));
            areaNotas.setText(gerador.formatarResultadoNotas(notasGeradas));
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Erro: " + ex.getMessage(),
                    "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void salvarAlfabetico() {
        if (notasGeradas == null) {
            JOptionPane.showMessageDialog(this, "Gere o resultado primeiro.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        JFileChooser fc = new JFileChooser();
        fc.setSelectedFile(new File(nomeDisciplina + "_alfabetica.txt"));
        if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
        try {
            gerador.salvarArquivoAlfabetico(notasGeradas, fc.getSelectedFile());
            JOptionPane.showMessageDialog(this, "Arquivo salvo em:\n" + fc.getSelectedFile().getAbsolutePath(),
                    "Sucesso", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Erro: " + ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void salvarPorNotas() {
        if (notasGeradas == null) {
            JOptionPane.showMessageDialog(this, "Gere o resultado primeiro.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        JFileChooser fc = new JFileChooser();
        fc.setSelectedFile(new File(nomeDisciplina + "_notas.txt"));
        if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
        try {
            gerador.salvarArquivoNotas(notasGeradas, fc.getSelectedFile());
            JOptionPane.showMessageDialog(this, "Arquivo salvo em:\n" + fc.getSelectedFile().getAbsolutePath(),
                    "Sucesso", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Erro: " + ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }
}
