package gui;

import model.Disciplina;
import model.Nota;
import service.GeradorResultado;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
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
    private final JLabel lblStatus = new JLabel("Aguardando arquivos...");
    private final JLabel lblMediaGeral = new JLabel("");
    private final GeradorResultado gerador = new GeradorResultado();

    public GerarResultadoPanel() {
        setLayout(new BorderLayout(15, 15));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        setBackground(new Color(250, 250, 250));

        // ===== Painel de seleção de arquivos =====
        JPanel painelArquivos = createStyledPanel("📁 Seleção de Arquivos", new Color(46, 204, 113));
        painelArquivos.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JButton btnDisciplina = createFileButton("📚 Arquivo da Disciplina", new Color(52, 152, 219));
        JButton btnGabarito = createFileButton("📝 Arquivo do Gabarito", new Color(155, 89, 182));
        JButton btnGerar = createStyledButton("⚡ Gerar Resultado", new Color(46, 204, 113));
        btnGerar.setPreferredSize(new Dimension(200, 45));

        lblDisciplina.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblDisciplina.setForeground(new Color(120, 120, 120));
        lblGabarito.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblGabarito.setForeground(new Color(120, 120, 120));

        // Linha 1: Disciplina
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        painelArquivos.add(btnDisciplina, gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        painelArquivos.add(createLabelPanel(lblDisciplina, "📄"), gbc);

        // Linha 2: Gabarito
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        painelArquivos.add(btnGabarito, gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        painelArquivos.add(createLabelPanel(lblGabarito, "📄"), gbc);

        // Linha 3: Botão Gerar
        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER; gbc.fill = GridBagConstraints.NONE;
        gbc.insets = new Insets(15, 8, 8, 8);
        painelArquivos.add(btnGerar, gbc);

        btnDisciplina.addActionListener(e -> selecionarDisciplina());
        btnGabarito.addActionListener(e -> selecionarGabarito());
        btnGerar.addActionListener(e -> gerarResultado());

        // ===== Painel de status =====
        JPanel painelStatus = new JPanel(new BorderLayout(10, 10));
        painelStatus.setOpaque(false);
        painelStatus.setBorder(BorderFactory.createEmptyBorder(5, 0, 5, 0));

        lblStatus.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblStatus.setForeground(new Color(100, 100, 100));
        lblStatus.setIcon(createStatusIcon(new Color(243, 156, 18)));

        lblMediaGeral.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblMediaGeral.setForeground(new Color(52, 152, 219));
        lblMediaGeral.setHorizontalAlignment(SwingConstants.RIGHT);

        painelStatus.add(lblStatus, BorderLayout.WEST);
        painelStatus.add(lblMediaGeral, BorderLayout.EAST);

        // ===== Áreas de resultado =====
        areaAlfa.setEditable(false);
        areaAlfa.setFont(new Font("Consolas", Font.PLAIN, 12));
        areaAlfa.setBackground(new Color(250, 250, 250));
        areaAlfa.setMargin(new Insets(10, 10, 10, 10));

        areaNotas.setEditable(false);
        areaNotas.setFont(new Font("Consolas", Font.PLAIN, 12));
        areaNotas.setBackground(new Color(250, 250, 250));
        areaNotas.setMargin(new Insets(10, 10, 10, 10));

        JScrollPane scrollAlfa = new JScrollPane(areaAlfa);
        scrollAlfa.setBorder(createStyledBorder("📊 Ordem Alfabética", new Color(52, 152, 219)));

        JScrollPane scrollNotas = new JScrollPane(areaNotas);
        scrollNotas.setBorder(createStyledBorder("🏆 Ranking por Notas", new Color(46, 204, 113)));

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, scrollAlfa, scrollNotas);
        split.setResizeWeight(0.5);
        split.setDividerSize(8);
        split.setOneTouchExpandable(true);

        // ===== Botões de salvar =====
        JPanel painelSalvar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        painelSalvar.setOpaque(false);

        JButton btnSalvarAlfa = createStyledButton("💾 Salvar Alfabético", new Color(52, 152, 219));
        JButton btnSalvarNotas = createStyledButton("💾 Salvar por Notas", new Color(46, 204, 113));

        painelSalvar.add(btnSalvarAlfa);
        painelSalvar.add(btnSalvarNotas);

        btnSalvarAlfa.addActionListener(e -> salvarAlfabetico());
        btnSalvarNotas.addActionListener(e -> salvarPorNotas());

        // ===== Montagem final =====
        JPanel painelSuperior = new JPanel(new BorderLayout(5, 5));
        painelSuperior.setOpaque(false);
        painelSuperior.add(painelArquivos, BorderLayout.CENTER);
        painelSuperior.add(painelStatus, BorderLayout.SOUTH);

        add(painelSuperior, BorderLayout.NORTH);
        add(split, BorderLayout.CENTER);
        add(painelSalvar, BorderLayout.SOUTH);
    }

    private JPanel createStyledPanel(String title, Color accentColor) {
        JPanel panel = new JPanel();
        panel.setBackground(Color.WHITE);
        panel.setBorder(createStyledBorder(title, accentColor));
        return panel;
    }

    private TitledBorder createStyledBorder(String title, Color color) {
        TitledBorder border = BorderFactory.createTitledBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(color, 2, true),
                        BorderFactory.createEmptyBorder(5, 10, 5, 10)
                ),
                title
        );
        border.setTitleFont(new Font("Segoe UI", Font.BOLD, 13));
        border.setTitleColor(color);
        return border;
    }

    private JButton createStyledButton(String text, Color bgColor) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setBackground(bgColor);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                btn.setBackground(bgColor.brighter());
            }

            @Override
            public void mouseExited(MouseEvent e) {
                btn.setBackground(bgColor);
            }
        });

        return btn;
    }

    private JButton createFileButton(String text, Color color) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setBackground(color);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(220, 40));

        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                btn.setBackground(color.brighter());
            }

            @Override
            public void mouseExited(MouseEvent e) {
                btn.setBackground(color);
            }
        });

        return btn;
    }

    private JPanel createLabelPanel(JLabel label, String icon) {
        JPanel panel = new JPanel(new BorderLayout(5, 0));
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 220, 220), 1, true),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)
        ));
        panel.setBackground(new Color(245, 245, 245));

        JLabel iconLabel = new JLabel(icon);
        iconLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        panel.add(iconLabel, BorderLayout.WEST);
        panel.add(label, BorderLayout.CENTER);

        return panel;
    }

    private Icon createStatusIcon(Color color) {
        return new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(color);
                g2.fillOval(x, y, 12, 12);
                g2.setColor(color.darker());
                g2.drawOval(x, y, 12, 12);
                g2.dispose();
            }

            @Override
            public int getIconWidth() { return 12; }

            @Override
            public int getIconHeight() { return 12; }
        };
    }

    private void selecionarDisciplina() {
        JFileChooser fc = new JFileChooser();
        fc.setDialogTitle("Selecionar arquivo da disciplina");
        fc.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter(
                "Arquivos de texto (*.txt)", "txt"));

        if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            arquivoDisciplina = fc.getSelectedFile();
            lblDisciplina.setText(arquivoDisciplina.getName());
            lblDisciplina.setForeground(new Color(46, 204, 113));
            nomeDisciplina = arquivoDisciplina.getName().replace(".txt", "");
            atualizarStatus();
        }
    }

    private void selecionarGabarito() {
        JFileChooser fc = new JFileChooser();
        fc.setDialogTitle("Selecionar gabarito");
        fc.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter(
                "Arquivos de texto (*.txt)", "txt"));

        if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            arquivoGabarito = fc.getSelectedFile();
            lblGabarito.setText(arquivoGabarito.getName());
            lblGabarito.setForeground(new Color(46, 204, 113));
            atualizarStatus();
        }
    }

    private void atualizarStatus() {
        if (arquivoDisciplina != null && arquivoGabarito != null) {
            lblStatus.setText("Pronto para gerar resultado!");
            lblStatus.setIcon(createStatusIcon(new Color(46, 204, 113)));
            lblStatus.setForeground(new Color(46, 204, 113));
        } else if (arquivoDisciplina != null || arquivoGabarito != null) {
            lblStatus.setText("Selecione o arquivo restante...");
            lblStatus.setIcon(createStatusIcon(new Color(243, 156, 18)));
            lblStatus.setForeground(new Color(243, 156, 18));
        }
    }

    private void gerarResultado() {
        if (arquivoDisciplina == null || arquivoGabarito == null) {
            showStyledMessage("⚠️ Atenção",
                    "Selecione tanto o arquivo da disciplina quanto o gabarito.",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            // Mostrar progresso
            lblStatus.setText("Gerando resultado...");
            lblStatus.setIcon(createStatusIcon(new Color(52, 152, 219)));
            lblStatus.setForeground(new Color(52, 152, 219));

            Disciplina disciplina = gerador.lerDisciplina(arquivoDisciplina);
            List<Character> gabarito = gerador.lerGabarito(arquivoGabarito);
            notasGeradas = gerador.gerarNotas(disciplina, gabarito);

            areaAlfa.setText(gerador.formatarResultadoAlfabetico(notasGeradas));
            areaNotas.setText(gerador.formatarResultadoNotas(notasGeradas));

            // Calcular e mostrar média geral
            double mediaGeral = notasGeradas.stream()
                    .mapToInt(Nota::getAcertos)
                    .average()
                    .orElse(0.0);

            lblMediaGeral.setText(String.format("📊 Média da turma: %.2f", mediaGeral));

            lblStatus.setText("Resultado gerado com sucesso!");
            lblStatus.setIcon(createStatusIcon(new Color(46, 204, 113)));
            lblStatus.setForeground(new Color(46, 204, 113));

            showStyledMessage("✓ Sucesso",
                    String.format("Resultado gerado com sucesso!\n\n" +
                                    "Total de alunos: %d\n" +
                                    "Média da turma: %.2f",
                            notasGeradas.size(), mediaGeral),
                    JOptionPane.INFORMATION_MESSAGE);

        } catch (Exception ex) {
            lblStatus.setText("Erro ao gerar resultado");
            lblStatus.setIcon(createStatusIcon(new Color(231, 76, 60)));
            lblStatus.setForeground(new Color(231, 76, 60));

            showStyledMessage("✕ Erro",
                    "Erro ao gerar resultado:\n" + ex.getMessage(),
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void salvarAlfabetico() {
        if (notasGeradas == null) {
            showStyledMessage("⚠️ Atenção",
                    "Gere o resultado primeiro antes de salvar.",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        JFileChooser fc = new JFileChooser();
        fc.setSelectedFile(new File(nomeDisciplina + "_alfabetica.txt"));
        fc.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter(
                "Arquivos de texto (*.txt)", "txt"));

        if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;

        try {
            gerador.salvarArquivoAlfabetico(notasGeradas, fc.getSelectedFile());
            showStyledMessage("✓ Sucesso",
                    "Arquivo salvo com sucesso!\n\n" +
                            "Arquivo: " + fc.getSelectedFile().getName() + "\n" +
                            "Local: " + fc.getSelectedFile().getParent(),
                    JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            showStyledMessage("✕ Erro",
                    "Erro ao salvar arquivo:\n" + ex.getMessage(),
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void salvarPorNotas() {
        if (notasGeradas == null) {
            showStyledMessage("⚠️ Atenção",
                    "Gere o resultado primeiro antes de salvar.",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        JFileChooser fc = new JFileChooser();
        fc.setSelectedFile(new File(nomeDisciplina + "_notas.txt"));
        fc.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter(
                "Arquivos de texto (*.txt)", "txt"));

        if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;

        try {
            gerador.salvarArquivoNotas(notasGeradas, fc.getSelectedFile());
            showStyledMessage("✓ Sucesso",
                    "Arquivo salvo com sucesso!\n\n" +
                            "Arquivo: " + fc.getSelectedFile().getName() + "\n" +
                            "Local: " + fc.getSelectedFile().getParent(),
                    JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            showStyledMessage("✕ Erro",
                    "Erro ao salvar arquivo:\n" + ex.getMessage(),
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showStyledMessage(String title, String message, int messageType) {
        JOptionPane.showMessageDialog(this, message, title, messageType);
    }
}