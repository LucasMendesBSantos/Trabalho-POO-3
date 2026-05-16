package gui;

import model.Aluno;
import model.Disciplina;
import service.GeradorResultado;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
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

    @SuppressWarnings("unchecked")
    public CriarDisciplinaPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        combosResposta = new JComboBox[10];
        for (int i = 0; i < 10; i++) {
            combosResposta[i] = new JComboBox<>(new String[]{"V", "F"});
        }

        // Painel superior: nome da disciplina
        JPanel painelDisciplina = new JPanel(new FlowLayout(FlowLayout.LEFT));
        painelDisciplina.setBorder(new TitledBorder("Disciplina"));
        painelDisciplina.add(new JLabel("Nome da disciplina:"));
        painelDisciplina.add(txtDisciplina);
        JButton btnNovaDisciplina = new JButton("Nova Disciplina");
        painelDisciplina.add(btnNovaDisciplina);
        btnNovaDisciplina.addActionListener(e -> iniciarNovaDisciplina());

        // Painel central: adicionar aluno
        JPanel painelAluno = new JPanel(new GridBagLayout());
        painelAluno.setBorder(new TitledBorder("Adicionar Aluno"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);

        gbc.gridx = 0; gbc.gridy = 0; gbc.anchor = GridBagConstraints.WEST;
        painelAluno.add(new JLabel("Nome do aluno:"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 10;
        painelAluno.add(txtAluno, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.gridwidth = 1;
        painelAluno.add(new JLabel("Respostas:"), gbc);
        for (int i = 0; i < 10; i++) {
            gbc.gridx = i + 1;
            JPanel qp = new JPanel(new FlowLayout(FlowLayout.CENTER, 2, 0));
            qp.add(new JLabel("Q" + (i + 1)));
            qp.add(combosResposta[i]);
            painelAluno.add(qp, gbc);
        }

        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 11;
        gbc.fill = GridBagConstraints.NONE; gbc.anchor = GridBagConstraints.CENTER;
        JButton btnAdicionar = new JButton("Adicionar Aluno");
        btnAdicionar.setBackground(new Color(60, 179, 113));
        btnAdicionar.setForeground(Color.WHITE);
        painelAluno.add(btnAdicionar, gbc);
        btnAdicionar.addActionListener(e -> adicionarAluno());

        // Tabela de alunos
        String[] colunas = new String[11];
        colunas[0] = "Nome";
        for (int i = 1; i <= 10; i++) colunas[i] = "Q" + i;

        tableModel = new DefaultTableModel(colunas, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };
        tabela = new JTable(tableModel);
        tabela.setFillsViewportHeight(true);
        tabela.setRowHeight(22);
        JScrollPane scroll = new JScrollPane(tabela);
        scroll.setBorder(new TitledBorder("Alunos adicionados"));
        scroll.setPreferredSize(new Dimension(0, 200));

        JPanel painelBotoes = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnRemover = new JButton("Remover Selecionado");
        JButton btnSalvar = new JButton("Salvar Disciplina");
        btnSalvar.setBackground(new Color(70, 130, 180));
        btnSalvar.setForeground(Color.WHITE);
        painelBotoes.add(btnRemover);
        painelBotoes.add(btnSalvar);

        btnRemover.addActionListener(e -> removerSelecionado());
        btnSalvar.addActionListener(e -> salvarDisciplina());

        JPanel centro = new JPanel(new BorderLayout(5, 5));
        centro.add(painelAluno, BorderLayout.NORTH);
        centro.add(scroll, BorderLayout.CENTER);
        centro.add(painelBotoes, BorderLayout.SOUTH);

        add(painelDisciplina, BorderLayout.NORTH);
        add(centro, BorderLayout.CENTER);
    }

    private void iniciarNovaDisciplina() {
        String nome = txtDisciplina.getText().trim();
        if (nome.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Informe o nome da disciplina.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        disciplinaAtual = new Disciplina(nome);
        tableModel.setRowCount(0);
        JOptionPane.showMessageDialog(this,
                "Disciplina \"" + nome + "\" iniciada. Adicione os alunos.", "OK", JOptionPane.INFORMATION_MESSAGE);
    }

    private void adicionarAluno() {
        if (disciplinaAtual == null) {
            JOptionPane.showMessageDialog(this, "Crie uma disciplina primeiro.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String nome = txtAluno.getText().trim();
        if (nome.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Informe o nome do aluno.", "Aviso", JOptionPane.WARNING_MESSAGE);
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
        txtAluno.setText("");
    }

    private void removerSelecionado() {
        int row = tabela.getSelectedRow();
        if (row == -1) return;
        disciplinaAtual.getAlunos().remove(row);
        tableModel.removeRow(row);
    }

    private void salvarDisciplina() {
        if (disciplinaAtual == null || disciplinaAtual.getAlunos().isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Adicione ao menos um aluno antes de salvar.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        JFileChooser fc = new JFileChooser();
        fc.setSelectedFile(new File(disciplinaAtual.getNome() + ".txt"));
        fc.setDialogTitle("Salvar arquivo da disciplina");
        if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
        try {
            gerador.salvarDisciplina(disciplinaAtual, fc.getSelectedFile());
            JOptionPane.showMessageDialog(this,
                    "Disciplina salva em:\n" + fc.getSelectedFile().getAbsolutePath(),
                    "Sucesso", JOptionPane.INFORMATION_MESSAGE);
            disciplinaAtual = null;
            tableModel.setRowCount(0);
            txtDisciplina.setText("");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Erro ao salvar: " + ex.getMessage(),
                    "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }
}
