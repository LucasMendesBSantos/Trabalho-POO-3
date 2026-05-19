package gui;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.nio.charset.StandardCharsets;

public class CriarGabaritoPanel extends JPanel {

    private final JTextField txtNomeGabarito = new JTextField(20);
    private final JComboBox<String>[] combosResposta;
    private final JLabel lblVisualizacao = new JLabel("", SwingConstants.CENTER);
    private final JButton btnSalvar;
    private final JButton btnLimpar;

    @SuppressWarnings("unchecked")
    public CriarGabaritoPanel() {
        setLayout(new BorderLayout(15, 15));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        setBackground(new Color(250, 250, 250));

        combosResposta = new JComboBox[10];
        for (int i = 0; i < 10; i++) {
            combosResposta[i] = new JComboBox<>(new String[]{"V", "F"});
            combosResposta[i].setFont(new Font("Segoe UI", Font.BOLD, 14));
            combosResposta[i].setBackground(Color.WHITE);
            combosResposta[i].setPreferredSize(new Dimension(60, 35));

            // Adicionar tooltip
            int questao = i + 1;
            combosResposta[i].setToolTipText("Resposta da questão " + questao);

            // Atualizar visualização quando mudar
            combosResposta[i].addActionListener(e -> atualizarVisualizacao());
        }

        // ===== Painel de informações =====
        JPanel painelInfo = createStyledPanel("📋 Informações do Gabarito", new Color(46, 204, 113));
        painelInfo.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel lblNome = new JLabel("Nome do gabarito:");
        lblNome.setFont(new Font("Segoe UI", Font.BOLD, 13));

        txtNomeGabarito.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtNomeGabarito.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200), 1, true),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)
        ));
        txtNomeGabarito.setToolTipText("Nome para identificar este gabarito (ex: Prova1, Final, Recuperacao)");
        addFocusEffect(txtNomeGabarito);

        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        painelInfo.add(lblNome, gbc);

        gbc.gridx = 1; gbc.weightx = 1;
        painelInfo.add(txtNomeGabarito, gbc);

        // ===== Painel central: respostas do gabarito =====
        JPanel painelRespostas = createStyledPanel("✏️ Respostas do Gabarito (10 questões)", new Color(52, 152, 219));
        painelRespostas.setLayout(new GridBagLayout());
        gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 8, 10, 8);

        // Instruções
        JLabel lblInstrucoes = new JLabel("<html><center>📝 Selecione a resposta correta (V ou F) para cada uma das 10 questões</center></html>");
        lblInstrucoes.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        lblInstrucoes.setForeground(new Color(100, 100, 100));
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 10;
        gbc.anchor = GridBagConstraints.CENTER;
        painelRespostas.add(lblInstrucoes, gbc);

        // Adicionar combos de resposta em duas linhas (5 + 5)
        gbc.gridy = 1;
        gbc.gridwidth = 1;
        gbc.anchor = GridBagConstraints.CENTER;

        // Primeira linha - Questões 1 a 5
        for (int i = 0; i < 5; i++) {
            gbc.gridx = i * 2;
            JPanel qPanel = createQuestionPanel(i + 1, combosResposta[i]);
            painelRespostas.add(qPanel, gbc);
        }

        // Segunda linha - Questões 6 a 10
        gbc.gridy = 2;
        for (int i = 5; i < 10; i++) {
            gbc.gridx = (i - 5) * 2;
            JPanel qPanel = createQuestionPanel(i + 1, combosResposta[i]);
            painelRespostas.add(qPanel, gbc);
        }

        // ===== Painel de visualização =====
        JPanel painelViz = createStyledPanel("👁️ Visualização do Gabarito", new Color(155, 89, 182));
        painelViz.setLayout(new BorderLayout(10, 10));
        painelViz.setPreferredSize(new Dimension(0, 100));

        lblVisualizacao.setFont(new Font("Consolas", Font.BOLD, 24));
        lblVisualizacao.setForeground(new Color(52, 152, 219));
        lblVisualizacao.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        lblVisualizacao.setText("VFVFVFVFVF");

        painelViz.add(lblVisualizacao, BorderLayout.CENTER);

        // ===== Painel de ações =====
        JPanel painelAcoes = new JPanel(new BorderLayout(10, 10));
        painelAcoes.setOpaque(false);
        painelAcoes.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));

        // Botões de atalho
        JPanel painelAtalhos = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        painelAtalhos.setOpaque(false);

        JLabel lblAtalhos = new JLabel("Atalhos rápidos:");
        lblAtalhos.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblAtalhos.setForeground(new Color(100, 100, 100));

        JButton btnTodasV = createSmallButton("Todas V", new Color(46, 204, 113));
        JButton btnTodasF = createSmallButton("Todas F", new Color(231, 76, 60));
        JButton btnAlternar = createSmallButton("Alternar V/F", new Color(243, 156, 18));

        btnTodasV.addActionListener(e -> preencherTodas('V'));
        btnTodasF.addActionListener(e -> preencherTodas('F'));
        btnAlternar.addActionListener(e -> alternarRespostas());

        painelAtalhos.add(lblAtalhos);
        painelAtalhos.add(btnTodasV);
        painelAtalhos.add(btnTodasF);
        painelAtalhos.add(btnAlternar);

        // Botões principais
        JPanel painelBotoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        painelBotoes.setOpaque(false);

        btnLimpar = createStyledButton("🔄 Limpar", new Color(243, 156, 18));
        btnSalvar = createStyledButton("💾 Salvar Gabarito", new Color(46, 204, 113));
        btnSalvar.setPreferredSize(new Dimension(180, 40));

        btnLimpar.addActionListener(e -> limparCampos());
        btnSalvar.addActionListener(e -> salvarGabarito());

        painelBotoes.add(btnLimpar);
        painelBotoes.add(btnSalvar);

        painelAcoes.add(painelAtalhos, BorderLayout.WEST);
        painelAcoes.add(painelBotoes, BorderLayout.EAST);

        // ===== Montagem final =====
        JPanel painelCentral = new JPanel(new BorderLayout(10, 10));
        painelCentral.setOpaque(false);
        painelCentral.add(painelRespostas, BorderLayout.CENTER);
        painelCentral.add(painelViz, BorderLayout.SOUTH);

        add(painelInfo, BorderLayout.NORTH);
        add(painelCentral, BorderLayout.CENTER);
        add(painelAcoes, BorderLayout.SOUTH);

        // Atualizar visualização inicial
        atualizarVisualizacao();
    }

    private JPanel createQuestionPanel(int numero, JComboBox<String> combo) {
        JPanel panel = new JPanel(new BorderLayout(3, 3));
        panel.setOpaque(false);

        JLabel lblNum = new JLabel("Q" + numero, SwingConstants.CENTER);
        lblNum.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblNum.setForeground(new Color(70, 70, 70));

        panel.add(lblNum, BorderLayout.NORTH);
        panel.add(combo, BorderLayout.CENTER);

        return panel;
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

    private JButton createSmallButton(String text, Color bgColor) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        btn.setBackground(bgColor);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createEmptyBorder(5, 12, 5, 12));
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

    private void addFocusEffect(JTextField field) {
        Color defaultBorder = new Color(200, 200, 200);
        Color focusBorder = new Color(52, 152, 219);

        field.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                field.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(focusBorder, 2, true),
                        BorderFactory.createEmptyBorder(7, 9, 7, 9)
                ));
            }

            @Override
            public void focusLost(FocusEvent e) {
                field.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(defaultBorder, 1, true),
                        BorderFactory.createEmptyBorder(8, 10, 8, 10)
                ));
            }
        });
    }

    private void atualizarVisualizacao() {
        StringBuilder sb = new StringBuilder();
        for (JComboBox<String> combo : combosResposta) {
            String sel = (String) combo.getSelectedItem();
            sb.append(sel != null ? sel : "V");
        }
        lblVisualizacao.setText(sb.toString());
    }

    private void preencherTodas(char resposta) {
        for (JComboBox<String> combo : combosResposta) {
            combo.setSelectedItem(String.valueOf(resposta));
        }
        atualizarVisualizacao();
    }

    private void alternarRespostas() {
        for (int i = 0; i < combosResposta.length; i++) {
            combosResposta[i].setSelectedItem(i % 2 == 0 ? "V" : "F");
        }
        atualizarVisualizacao();
    }

    private void limparCampos() {
        int confirmacao = JOptionPane.showConfirmDialog(this,
                "Deseja realmente limpar todos os campos?",
                "Confirmar Limpeza",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE);

        if (confirmacao == JOptionPane.YES_OPTION) {
            txtNomeGabarito.setText("");
            for (JComboBox<String> combo : combosResposta) {
                combo.setSelectedIndex(0);
            }
            atualizarVisualizacao();
            txtNomeGabarito.requestFocus();
        }
    }

    private void salvarGabarito() {
        String nome = txtNomeGabarito.getText().trim();
        if (nome.isEmpty()) {
            showStyledMessage("⚠️ Atenção",
                    "Por favor, informe o nome do gabarito.",
                    JOptionPane.WARNING_MESSAGE);
            txtNomeGabarito.requestFocus();
            return;
        }

        // Construir string do gabarito
        StringBuilder gabarito = new StringBuilder();
        for (JComboBox<String> combo : combosResposta) {
            String sel = (String) combo.getSelectedItem();
            gabarito.append(sel != null ? sel : "V");
        }

        JFileChooser fc = new JFileChooser();
        fc.setSelectedFile(new File(nome + ".txt"));
        fc.setDialogTitle("Salvar gabarito");

        if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;

        try {
            try (PrintWriter pw = new PrintWriter(new OutputStreamWriter(
                    new FileOutputStream(fc.getSelectedFile()), StandardCharsets.UTF_8))) {
                pw.println(gabarito.toString());
            }

            showStyledMessage("✓ Sucesso",
                    "Gabarito salvo com sucesso!\n\n" +
                            "Arquivo: " + fc.getSelectedFile().getName() + "\n" +
                            "Local: " + fc.getSelectedFile().getParent() + "\n" +
                            "Gabarito: " + gabarito.toString(),
                    JOptionPane.INFORMATION_MESSAGE);

            // Perguntar se quer criar outro
            int novamente = JOptionPane.showConfirmDialog(this,
                    "Deseja criar outro gabarito?",
                    "Novo Gabarito",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.QUESTION_MESSAGE);

            if (novamente == JOptionPane.YES_OPTION) {
                limparCampos();
            }

        } catch (Exception ex) {
            showStyledMessage("✕ Erro",
                    "Erro ao salvar gabarito:\n" + ex.getMessage(),
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showStyledMessage(String title, String message, int messageType) {
        JOptionPane.showMessageDialog(this, message, title, messageType);
    }
}