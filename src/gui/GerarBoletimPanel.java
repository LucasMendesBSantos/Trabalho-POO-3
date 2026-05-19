package gui;

import model.Boletim;
import service.GeradorBoletim;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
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
    private final JLabel lblContador = new JLabel("0 boletins gerados");
    private final GeradorBoletim gerador = new GeradorBoletim();

    public GerarBoletimPanel() {
        setLayout(new BorderLayout(15, 15));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        setBackground(new Color(250, 250, 250));

        // ===== Painel de seleção de diretórios =====
        JPanel painelDirs = createStyledPanel("📂 Configuração de Diretórios", new Color(155, 89, 182));
        painelDirs.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JButton btnResultados = createDirButton("📊 Diretório dos Resultados", new Color(52, 152, 219));
        JButton btnSaida = createDirButton("💾 Diretório de Saída", new Color(46, 204, 113));
        JButton btnGerar = createStyledButton("⚡ Gerar Boletins", new Color(155, 89, 182));
        btnGerar.setPreferredSize(new Dimension(180, 45));

        JButton btnSalvar = createStyledButton("💾 Salvar Todos", new Color(46, 204, 113));
        btnSalvar.setPreferredSize(new Dimension(150, 45));

        lblDirResultados.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblDirResultados.setForeground(new Color(120, 120, 120));
        lblDirSaida.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblDirSaida.setForeground(new Color(120, 120, 120));

        // Linha 1: Diretório de resultados
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        painelDirs.add(btnResultados, gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        painelDirs.add(createDirLabelPanel(lblDirResultados), gbc);

        // Linha 2: Diretório de saída
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        painelDirs.add(btnSaida, gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        painelDirs.add(createDirLabelPanel(lblDirSaida), gbc);

        // Linha 3: Botões de ação
        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 1;
        gbc.anchor = GridBagConstraints.CENTER; gbc.fill = GridBagConstraints.NONE;
        gbc.insets = new Insets(15, 8, 8, 8);
        painelDirs.add(btnGerar, gbc);
        gbc.gridx = 1;
        painelDirs.add(btnSalvar, gbc);

        btnResultados.addActionListener(e -> selecionarDirResultados());
        btnSaida.addActionListener(e -> selecionarDirSaida());
        btnGerar.addActionListener(e -> gerarBoletins());
        btnSalvar.addActionListener(e -> salvarBoletins());

        // ===== Painel de contador =====
        JPanel painelContador = new JPanel(new BorderLayout());
        painelContador.setOpaque(false);
        painelContador.setBorder(BorderFactory.createEmptyBorder(5, 0, 5, 0));

        lblContador.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblContador.setForeground(new Color(100, 100, 100));
        lblContador.setIcon(createStatusIcon(new Color(155, 89, 182)));
        painelContador.add(lblContador, BorderLayout.WEST);

        // ===== Lista de alunos =====
        listaAlunos.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        listaAlunos.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        listaAlunos.setFixedCellHeight(30);
        listaAlunos.setSelectionBackground(new Color(155, 89, 182, 100));
        listaAlunos.setSelectionForeground(Color.BLACK);
        listaAlunos.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        // Renderizador customizado para a lista
        listaAlunos.setCellRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value,
                                                          int index, boolean isSelected, boolean cellHasFocus) {
                JLabel label = (JLabel) super.getListCellRendererComponent(
                        list, value, index, isSelected, cellHasFocus);
                label.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
                label.setIcon(createStudentIcon());
                if (isSelected) {
                    label.setBackground(new Color(155, 89, 182, 100));
                    label.setForeground(Color.BLACK);
                } else {
                    label.setBackground(index % 2 == 0 ? Color.WHITE : new Color(248, 248, 248));
                }
                return label;
            }
        });

        JScrollPane scrollLista = new JScrollPane(listaAlunos);
        scrollLista.setBorder(createStyledBorder("👥 Alunos", new Color(52, 152, 219)));
        scrollLista.setPreferredSize(new Dimension(250, 0));

        // ===== Área de visualização do boletim =====
        areaBoletim.setEditable(false);
        areaBoletim.setFont(new Font("Consolas", Font.PLAIN, 12));
        areaBoletim.setBackground(new Color(250, 250, 250));
        areaBoletim.setMargin(new Insets(15, 15, 15, 15));
        areaBoletim.setLineWrap(false);

        JScrollPane scrollBoletim = new JScrollPane(areaBoletim);
        scrollBoletim.setBorder(createStyledBorder("📄 Boletim Individual", new Color(46, 204, 113)));

        listaAlunos.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && boletinsGerados != null) {
                String selecionado = listaAlunos.getSelectedValue();
                if (selecionado != null) {
                    Boletim b = boletinsGerados.get(selecionado);
                    if (b != null) {
                        areaBoletim.setText(gerador.formatarBoletim(b));
                        areaBoletim.setCaretPosition(0);
                    }
                }
            }
        });

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, scrollLista, scrollBoletim);
        split.setDividerLocation(250);
        split.setDividerSize(8);
        split.setOneTouchExpandable(true);

        // ===== Log de status =====
        areaStatus.setEditable(false);
        areaStatus.setRows(4);
        areaStatus.setFont(new Font("Consolas", Font.PLAIN, 11));
        areaStatus.setBackground(new Color(245, 245, 245));
        areaStatus.setForeground(new Color(80, 80, 80));
        areaStatus.setMargin(new Insets(8, 8, 8, 8));

        JScrollPane scrollStatus = new JScrollPane(areaStatus);
        scrollStatus.setBorder(createStyledBorder("📋 Log de Atividades", new Color(243, 156, 18)));
        scrollStatus.setPreferredSize(new Dimension(0, 100));

        // ===== Montagem final =====
        JPanel painelSuperior = new JPanel(new BorderLayout(5, 5));
        painelSuperior.setOpaque(false);
        painelSuperior.add(painelDirs, BorderLayout.CENTER);
        painelSuperior.add(painelContador, BorderLayout.SOUTH);

        add(painelSuperior, BorderLayout.NORTH);
        add(split, BorderLayout.CENTER);
        add(scrollStatus, BorderLayout.SOUTH);

        log("Sistema iniciado. Aguardando seleção de diretórios...");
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

    private JButton createDirButton(String text, Color color) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setBackground(color);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(230, 40));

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

    private JPanel createDirLabelPanel(JLabel label) {
        JPanel panel = new JPanel(new BorderLayout(5, 0));
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 220, 220), 1, true),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)
        ));
        panel.setBackground(new Color(245, 245, 245));

        JLabel iconLabel = new JLabel("📁");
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

    private Icon createStudentIcon() {
        return new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                // Cabeça
                g2.setColor(new Color(52, 152, 219));
                g2.fillOval(x + 3, y, 10, 10);

                // Corpo
                g2.fillRoundRect(x, y + 8, 16, 8, 4, 4);

                g2.dispose();
            }

            @Override
            public int getIconWidth() { return 16; }

            @Override
            public int getIconHeight() { return 16; }
        };
    }

    private void selecionarDirResultados() {
        JFileChooser fc = new JFileChooser();
        fc.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
        fc.setDialogTitle("Selecionar diretório com arquivos de resultado (*_notas.txt)");

        if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            dirResultados = fc.getSelectedFile();
            lblDirResultados.setText(dirResultados.getAbsolutePath());
            lblDirResultados.setForeground(new Color(46, 204, 113));
            log("Diretório de resultados selecionado: " + dirResultados.getName());
        }
    }

    private void selecionarDirSaida() {
        JFileChooser fc = new JFileChooser();
        fc.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
        fc.setDialogTitle("Selecionar diretório de saída dos boletins");

        if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            dirSaida = fc.getSelectedFile();
            lblDirSaida.setText(dirSaida.getAbsolutePath());
            lblDirSaida.setForeground(new Color(46, 204, 113));
            log("Diretório de saída selecionado: " + dirSaida.getName());
        }
    }

    private void gerarBoletins() {
        if (dirResultados == null) {
            showStyledMessage("⚠️ Atenção",
                    "Selecione o diretório com os arquivos de resultado.",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            log("Iniciando geração de boletins...");
            boletinsGerados = gerador.gerarBoletins(dirResultados);

            DefaultListModel<String> model = new DefaultListModel<>();
            boletinsGerados.keySet().stream()
                    .sorted()
                    .forEach(model::addElement);
            listaAlunos.setModel(model);
            areaBoletim.setText("");

            lblContador.setText(boletinsGerados.size() +
                    (boletinsGerados.size() == 1 ? " boletim gerado" : " boletins gerados"));
            lblContador.setIcon(createStatusIcon(new Color(46, 204, 113)));
            lblContador.setForeground(new Color(46, 204, 113));

            log("✓ Boletins gerados para " + boletinsGerados.size() + " aluno(s).");

            if (!boletinsGerados.isEmpty()) {
                listaAlunos.setSelectedIndex(0);
                showStyledMessage("✓ Sucesso",
                        String.format("Boletins gerados com sucesso!\n\nTotal: %d aluno(s)\n\n" +
                                        "Selecione um aluno na lista para visualizar o boletim.",
                                boletinsGerados.size()),
                        JOptionPane.INFORMATION_MESSAGE);
            }

        } catch (Exception ex) {
            log("✕ Erro: " + ex.getMessage());
            showStyledMessage("✕ Erro",
                    "Erro ao gerar boletins:\n" + ex.getMessage(),
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void salvarBoletins() {
        if (boletinsGerados == null || boletinsGerados.isEmpty()) {
            showStyledMessage("⚠️ Atenção",
                    "Gere os boletins primeiro antes de salvar.",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (dirSaida == null) {
            showStyledMessage("⚠️ Atenção",
                    "Selecione o diretório de saída para os boletins.",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            log("Salvando boletins...");
            gerador.salvarBoletins(boletinsGerados, dirSaida);
            log("✓ Boletins salvos em: " + dirSaida.getAbsolutePath());

            showStyledMessage("✓ Sucesso",
                    String.format("%d boletim(ns) salvo(s) com sucesso!\n\n" +
                                    "Local: %s",
                            boletinsGerados.size(),
                            dirSaida.getAbsolutePath()),
                    JOptionPane.INFORMATION_MESSAGE);

        } catch (Exception ex) {
            log("✕ Erro ao salvar: " + ex.getMessage());
            showStyledMessage("✕ Erro",
                    "Erro ao salvar boletins:\n" + ex.getMessage(),
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void log(String msg) {
        String timestamp = new java.text.SimpleDateFormat("HH:mm:ss").format(new java.util.Date());
        areaStatus.append("[" + timestamp + "] " + msg + "\n");
        areaStatus.setCaretPosition(areaStatus.getDocument().getLength());
    }

    private void showStyledMessage(String title, String message, int messageType) {
        JOptionPane.showMessageDialog(this, message, title, messageType);
    }
}