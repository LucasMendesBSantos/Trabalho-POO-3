package gui;

import model.Aluno;
import model.Disciplina;
import service.GeradorResultado;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.*;
import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class CriarDisciplinaPanel extends JPanel {

    private final JTextField txtDisciplina = new JTextField(20);
    private final JTextField txtAluno = new JTextField(20);
    private final JComboBox<String>[] combosResposta;
    private final DefaultTableModel tableModel;
    private final JTable tabela;
    private Disciplina disciplinaAtual = null;
    private final GeradorResultado gerador = new GeradorResultado();
    private final JLabel lblContador = new JLabel("0 alunos adicionados");

    @SuppressWarnings("unchecked")
    public CriarDisciplinaPanel() {
        setLayout(new BorderLayout(15, 15));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        setBackground(new Color(250, 250, 250));

        combosResposta = new JComboBox[10];
        for (int i = 0; i < 10; i++) {
            combosResposta[i] = new JComboBox<>(new String[]{"V", "F"});
            combosResposta[i].setFont(new Font("Segoe UI", Font.BOLD, 12));
            combosResposta[i].setBackground(Color.WHITE);

            // Adicionar tooltip
            combosResposta[i].setToolTipText("Questão " + (i + 1));
        }

        // ===== Painel superior: nome da disciplina =====
        JPanel painelDisciplina = createStyledPanel("📚 Informações da Disciplina", new Color(52, 152, 219));
        painelDisciplina.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel lblNomeDisciplina = new JLabel("Nome da disciplina:");
        lblNomeDisciplina.setFont(new Font("Segoe UI", Font.BOLD, 13));

        txtDisciplina.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtDisciplina.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200), 1, true),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)
        ));
        txtDisciplina.setToolTipText("Digite o nome da disciplina");

        // Adicionar efeito de foco
        addFocusEffect(txtDisciplina);

        JButton btnNovaDisciplina = createStyledButton("Nova Disciplina", new Color(52, 152, 219), "➕");
        btnNovaDisciplina.addActionListener(e -> iniciarNovaDisciplina());

        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        painelDisciplina.add(lblNomeDisciplina, gbc);

        gbc.gridx = 1; gbc.weightx = 1;
        painelDisciplina.add(txtDisciplina, gbc);

        gbc.gridx = 2; gbc.weightx = 0;
        painelDisciplina.add(btnNovaDisciplina, gbc);

        // ===== Painel central: adicionar aluno =====
        JPanel painelAluno = createStyledPanel("👤 Adicionar Novo Aluno", new Color(46, 204, 113));
        painelAluno.setLayout(new GridBagLayout());
        gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);

        JLabel lblNomeAluno = new JLabel("Nome do aluno:");
        lblNomeAluno.setFont(new Font("Segoe UI", Font.BOLD, 13));

        txtAluno.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtAluno.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200), 1, true),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)
        ));
        txtAluno.setToolTipText("Digite o nome do aluno");
        addFocusEffect(txtAluno);

        // Enter para adicionar aluno
        txtAluno.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    adicionarAluno();
                }
            }
        });

        gbc.gridx = 0; gbc.gridy = 0; gbc.anchor = GridBagConstraints.WEST;
        painelAluno.add(lblNomeAluno, gbc);

        gbc.gridx = 1; gbc.gridwidth = 10; gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        painelAluno.add(txtAluno, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.gridwidth = 1;
        gbc.weightx = 0; gbc.fill = GridBagConstraints.NONE;
        JLabel lblRespostas = new JLabel("Respostas:");
        lblRespostas.setFont(new Font("Segoe UI", Font.BOLD, 13));
        painelAluno.add(lblRespostas, gbc);

        // Adicionar combos de resposta com estilo
        for (int i = 0; i < 10; i++) {
            gbc.gridx = i + 1;
            JPanel qp = new JPanel(new BorderLayout(2, 2));
            qp.setOpaque(false);

            JLabel lblQ = new JLabel("Q" + (i + 1), SwingConstants.CENTER);
            lblQ.setFont(new Font("Segoe UI", Font.BOLD, 11));
            lblQ.setForeground(new Color(100, 100, 100));
            qp.add(lblQ, BorderLayout.NORTH);
            qp.add(combosResposta[i], BorderLayout.CENTER);

            painelAluno.add(qp, gbc);
        }

        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 11;
        gbc.fill = GridBagConstraints.NONE; gbc.anchor = GridBagConstraints.CENTER;
        gbc.insets = new Insets(15, 6, 6, 6);

        JButton btnAdicionar = createStyledButton("Adicionar Aluno", new Color(46, 204, 113), "✓");
        btnAdicionar.setPreferredSize(new Dimension(180, 40));
        btnAdicionar.addActionListener(e -> adicionarAluno());
        painelAluno.add(btnAdicionar, gbc);

        // ===== Tabela de alunos =====
        String[] colunas = new String[11];
        colunas[0] = "Nome do Aluno";
        for (int i = 1; i <= 10; i++) colunas[i] = "Q" + i;

        tableModel = new DefaultTableModel(colunas, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };

        tabela = new JTable(tableModel);
        tabela.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        tabela.setRowHeight(28);
        tabela.setShowGrid(true);
        tabela.setGridColor(new Color(230, 230, 230));
        tabela.setSelectionBackground(new Color(52, 152, 219, 100));
        tabela.setSelectionForeground(Color.BLACK);
        tabela.setIntercellSpacing(new Dimension(1, 1));

        // Estilizar header
        JTableHeader header = tabela.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 12));
        header.setBackground(new Color(70, 130, 180));
        header.setForeground(Color.WHITE);
        header.setPreferredSize(new Dimension(header.getWidth(), 35));

        // Centralizar respostas
        javax.swing.table.DefaultTableCellRenderer centerRenderer =
                new javax.swing.table.DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        for (int i = 1; i < 11; i++) {
            tabela.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
            tabela.getColumnModel().getColumn(i).setPreferredWidth(40);
        }
        tabela.getColumnModel().getColumn(0).setPreferredWidth(200);

        JScrollPane scroll = new JScrollPane(tabela);
        scroll.setBorder(createStyledBorder("📋 Alunos Cadastrados", new Color(155, 89, 182)));
        scroll.setPreferredSize(new Dimension(0, 250));

        // ===== Painel de botões inferior =====
        JPanel painelBotoes = new JPanel(new BorderLayout());
        painelBotoes.setOpaque(false);

        lblContador.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblContador.setForeground(new Color(100, 100, 100));
        lblContador.setHorizontalAlignment(SwingConstants.LEFT);

        JPanel painelBotoesDir = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        painelBotoesDir.setOpaque(false);

        JButton btnRemover = createStyledButton("Remover Selecionado", new Color(231, 76, 60), "✕");
        JButton btnSalvar = createStyledButton("Salvar Disciplina", new Color(70, 130, 180), "💾");
        btnSalvar.setPreferredSize(new Dimension(180, 40));

        painelBotoesDir.add(btnRemover);
        painelBotoesDir.add(btnSalvar);

        btnRemover.addActionListener(e -> removerSelecionado());
        btnSalvar.addActionListener(e -> salvarDisciplina());

        painelBotoes.add(lblContador, BorderLayout.WEST);
        painelBotoes.add(painelBotoesDir, BorderLayout.EAST);

        // ===== Montagem final =====
        JPanel centro = new JPanel(new BorderLayout(10, 10));
        centro.setOpaque(false);
        centro.add(painelAluno, BorderLayout.NORTH);
        centro.add(scroll, BorderLayout.CENTER);
        centro.add(painelBotoes, BorderLayout.SOUTH);

        add(painelDisciplina, BorderLayout.NORTH);
        add(centro, BorderLayout.CENTER);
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

    private JButton createStyledButton(String text, Color bgColor, String icon) {
        JButton btn = new JButton(icon + " " + text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setBackground(bgColor);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // Efeito hover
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

    private void iniciarNovaDisciplina() {
        String nome = txtDisciplina.getText().trim();
        if (nome.isEmpty()) {
            showStyledMessage("⚠️ Atenção",
                    "Por favor, informe o nome da disciplina.",
                    JOptionPane.WARNING_MESSAGE);
            txtDisciplina.requestFocus();
            return;
        }

        disciplinaAtual = new Disciplina(nome);
        tableModel.setRowCount(0);
        atualizarContador();

        showStyledMessage("✓ Sucesso",
                "Disciplina \"" + nome + "\" iniciada com sucesso!\nAgora você pode adicionar os alunos.",
                JOptionPane.INFORMATION_MESSAGE);

        txtAluno.requestFocus();
    }

    private void adicionarAluno() {
        if (disciplinaAtual == null) {
            showStyledMessage("⚠️ Atenção",
                    "Crie uma disciplina primeiro antes de adicionar alunos.",
                    JOptionPane.WARNING_MESSAGE);
            txtDisciplina.requestFocus();
            return;
        }

        String nome = txtAluno.getText().trim();
        if (nome.isEmpty()) {
            showStyledMessage("⚠️ Atenção",
                    "Por favor, informe o nome do aluno.",
                    JOptionPane.WARNING_MESSAGE);
            txtAluno.requestFocus();
            return;
        }

        List<Character> respostas = new ArrayList<>();
        Object[] linha = new Object[11];
        linha[0] = nome;

        for (int i = 0; i < 10; i++) {
            String sel = (String) combosResposta[i].getSelectedItem();
            char resp = (sel != null) ? sel.charAt(0) : 'V';
            respostas.add(resp);
            linha[i + 1] = resp;
        }

        disciplinaAtual.adicionarAluno(new Aluno(nome, respostas));
        tableModel.addRow(linha);
        atualizarContador();

        // Limpar campos e resetar combos
        txtAluno.setText("");
        for (JComboBox<String> combo : combosResposta) {
            combo.setSelectedIndex(0);
        }
        txtAluno.requestFocus();

        // Scroll para o fim da tabela
        int lastRow = tabela.getRowCount() - 1;
        tabela.scrollRectToVisible(tabela.getCellRect(lastRow, 0, true));
    }

    private void removerSelecionado() {
        int row = tabela.getSelectedRow();
        if (row == -1) {
            showStyledMessage("⚠️ Atenção",
                    "Selecione um aluno na tabela para remover.",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        String nomeAluno = (String) tableModel.getValueAt(row, 0);
        int confirmacao = JOptionPane.showConfirmDialog(this,
                "Deseja realmente remover o aluno \"" + nomeAluno + "\"?",
                "Confirmar Remoção",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE);

        if (confirmacao == JOptionPane.YES_OPTION) {
            disciplinaAtual.getAlunos().remove(row);
            tableModel.removeRow(row);
            atualizarContador();
        }
    }

    private void salvarDisciplina() {
        if (disciplinaAtual == null || disciplinaAtual.getAlunos().isEmpty()) {
            showStyledMessage("⚠️ Atenção",
                    "Adicione ao menos um aluno antes de salvar a disciplina.",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        JFileChooser fc = new JFileChooser();
        fc.setSelectedFile(new File(disciplinaAtual.getNome() + ".txt"));
        fc.setDialogTitle("Salvar arquivo da disciplina");

        if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;

        try {
            gerador.salvarDisciplina(disciplinaAtual, fc.getSelectedFile());
            showStyledMessage("✓ Sucesso",
                    "Disciplina salva com sucesso!\n\n" +
                            "Arquivo: " + fc.getSelectedFile().getName() + "\n" +
                            "Local: " + fc.getSelectedFile().getParent() + "\n" +
                            "Total de alunos: " + disciplinaAtual.getAlunos().size(),
                    JOptionPane.INFORMATION_MESSAGE);

            // Limpar tudo após salvar
            disciplinaAtual = null;
            tableModel.setRowCount(0);
            txtDisciplina.setText("");
            atualizarContador();
        } catch (Exception ex) {
            showStyledMessage("✕ Erro",
                    "Erro ao salvar o arquivo:\n" + ex.getMessage(),
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void atualizarContador() {
        int count = tableModel.getRowCount();
        lblContador.setText(count + (count == 1 ? " aluno adicionado" : " alunos adicionados"));
    }

    private void showStyledMessage(String title, String message, int messageType) {
        JOptionPane.showMessageDialog(this, message, title, messageType);
    }
}