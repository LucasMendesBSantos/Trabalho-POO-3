package gui;

import model.Boletim;
import service.GeradorBoletim;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.io.File;
import java.util.Map;

public class GerarBoletimPanel extends JPanel {

    private File dirResultados = null;
    private File dirSaida = null;
    private Map<String, Boletim> boletinsGerados = null;

    private final JLabel lblDirResultados = new JLabel("Nenhum diretório selecionado");
    private final JLabel lblDirSaida = new JLabel("Nenhum diretório selecionado");
    private final JTextArea areaStatus = new JTextArea();
    private final JList<String> listaAlunos = new JList<>();
    private final JTextArea areaBoletim = new JTextArea();
    private final GeradorBoletim gerador = new GeradorBoletim();

    public GerarBoletimPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Painel de seleção de diretórios
        JPanel painelDirs = new JPanel(new GridBagLayout());
        painelDirs.setBorder(new TitledBorder("Diretórios"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JButton btnResultados = new JButton("Diretório dos Resultados (*_notas.txt)");
        JButton btnSaida = new JButton("Diretório de Saída dos Boletins");
        JButton btnGerar = new JButton("Gerar Boletins");
        btnGerar.setBackground(new Color(70, 130, 180));
        btnGerar.setForeground(Color.WHITE);
        btnGerar.setFont(btnGerar.getFont().deriveFont(Font.BOLD));
        JButton btnSalvar = new JButton("Salvar Boletins em Arquivo");
        btnSalvar.setBackground(new Color(60, 179, 113));
        btnSalvar.setForeground(Color.WHITE);

        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        painelDirs.add(btnResultados, gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        painelDirs.add(lblDirResultados, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        painelDirs.add(btnSaida, gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        painelDirs.add(lblDirSaida, gbc);

        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 1;
        gbc.anchor = GridBagConstraints.CENTER; gbc.fill = GridBagConstraints.NONE;
        painelDirs.add(btnGerar, gbc);
        gbc.gridx = 1;
        painelDirs.add(btnSalvar, gbc);

        btnResultados.addActionListener(e -> selecionarDirResultados());
        btnSaida.addActionListener(e -> selecionarDirSaida());
        btnGerar.addActionListener(e -> gerarBoletins());
        btnSalvar.addActionListener(e -> salvarBoletins());

        // Painel central: lista de alunos + visualização de boletim
        listaAlunos.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        listaAlunos.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 13));
        JScrollPane scrollLista = new JScrollPane(listaAlunos);
        scrollLista.setBorder(new TitledBorder("Alunos"));
        scrollLista.setPreferredSize(new Dimension(200, 0));

        areaBoletim.setEditable(false);
        areaBoletim.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        JScrollPane scrollBoletim = new JScrollPane(areaBoletim);
        scrollBoletim.setBorder(new TitledBorder("Boletim do Aluno"));

        listaAlunos.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && boletinsGerados != null) {
                String selecionado = listaAlunos.getSelectedValue();
                if (selecionado != null) {
                    Boletim b = boletinsGerados.get(selecionado);
                    if (b != null) areaBoletim.setText(gerador.formatarBoletim(b));
                }
            }
        });

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, scrollLista, scrollBoletim);
        split.setDividerLocation(200);

        // Log de status
        areaStatus.setEditable(false);
        areaStatus.setRows(4);
        areaStatus.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 11));
        areaStatus.setBackground(new Color(240, 240, 240));
        JScrollPane scrollStatus = new JScrollPane(areaStatus);
        scrollStatus.setBorder(new TitledBorder("Log"));

        add(painelDirs, BorderLayout.NORTH);
        add(split, BorderLayout.CENTER);
        add(scrollStatus, BorderLayout.SOUTH);
    }

    private void selecionarDirResultados() {
        JFileChooser fc = new JFileChooser();
        fc.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
        fc.setDialogTitle("Selecionar diretório com arquivos de resultado");
        if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            dirResultados = fc.getSelectedFile();
            lblDirResultados.setText(dirResultados.getAbsolutePath());
        }
    }

    private void selecionarDirSaida() {
        JFileChooser fc = new JFileChooser();
        fc.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
        fc.setDialogTitle("Selecionar diretório de saída dos boletins");
        if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            dirSaida = fc.getSelectedFile();
            lblDirSaida.setText(dirSaida.getAbsolutePath());
        }
    }

    private void gerarBoletins() {
        if (dirResultados == null) {
            JOptionPane.showMessageDialog(this,
                    "Selecione o diretório com os arquivos de resultado.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            boletinsGerados = gerador.gerarBoletins(dirResultados);
            DefaultListModel<String> model = new DefaultListModel<>();
            boletinsGerados.keySet().forEach(model::addElement);
            listaAlunos.setModel(model);
            areaBoletim.setText("");
            log("Boletins gerados para " + boletinsGerados.size() + " aluno(s).");
            if (!boletinsGerados.isEmpty()) {
                listaAlunos.setSelectedIndex(0);
            }
        } catch (Exception ex) {
            log("Erro: " + ex.getMessage());
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void salvarBoletins() {
        if (boletinsGerados == null || boletinsGerados.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Gere os boletins primeiro.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (dirSaida == null) {
            JOptionPane.showMessageDialog(this, "Selecione o diretório de saída.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            gerador.salvarBoletins(boletinsGerados, dirSaida);
            log("Boletins salvos em: " + dirSaida.getAbsolutePath());
            JOptionPane.showMessageDialog(this,
                    boletinsGerados.size() + " boletim(ns) salvo(s) em:\n" + dirSaida.getAbsolutePath(),
                    "Sucesso", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            log("Erro ao salvar: " + ex.getMessage());
            JOptionPane.showMessageDialog(this, "Erro: " + ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void log(String msg) {
        areaStatus.append(msg + "\n");
        areaStatus.setCaretPosition(areaStatus.getDocument().getLength());
    }
}
