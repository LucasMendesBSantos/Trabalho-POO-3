package gui;

import javax.swing.*;
import javax.swing.plaf.nimbus.NimbusLookAndFeel;
import java.awt.*;

public class MainFrame extends JFrame {

    public MainFrame() {
        setTitle("Sistema de Provas - POO");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1100, 750);
        setLocationRelativeTo(null);
        setMinimumSize(new Dimension(1000, 650));

        // Configurar ícone da aplicação
        try {
            setIconImage(createAppIcon());
        } catch (Exception e) {
            // Ignora se não conseguir criar o ícone
        }

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("Segoe UI", Font.BOLD, 13));
        tabs.setBackground(new Color(245, 245, 245));

        // Adicionar painéis com ícones personalizados
        tabs.addTab("  Criar Disciplina  ", createIcon("📚", new Color(52, 152, 219)),
                new CriarDisciplinaPanel());
        tabs.addTab("  Criar Gabarito  ", createIcon("✏️", new Color(46, 204, 113)),
                new CriarGabaritoPanel());
        tabs.addTab("  Gerar Resultado  ", createIcon("📊", new Color(155, 89, 182)),
                new GerarResultadoPanel());
        tabs.addTab("  Gerar Boletins  ", createIcon("📄", new Color(243, 156, 18)),
                new GerarBoletimPanel());

        // Estilizar o JTabbedPane
        tabs.setPreferredSize(new Dimension(getWidth(), getHeight()));
        tabs.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        add(tabs);

        // Aplicar tema moderno
        applyModernTheme();
    }

    private void applyModernTheme() {
        try {
            // Tentar usar Nimbus look and feel
            UIManager.setLookAndFeel(new NimbusLookAndFeel());

            // Customizações adicionais
            UIManager.put("control", new Color(245, 245, 245));
            UIManager.put("nimbusBase", new Color(70, 130, 180));
            UIManager.put("nimbusBlueGrey", new Color(100, 120, 140));
            UIManager.put("nimbusFocus", new Color(52, 152, 219));
            UIManager.put("nimbusSelectionBackground", new Color(52, 152, 219));

            SwingUtilities.updateComponentTreeUI(this);
        } catch (Exception e) {
            // Se falhar, usar o look and feel padrão do sistema
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }
    }

    private Icon createIcon(String emoji, Color color) {
        return new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                // Desenhar círculo colorido
                g2.setColor(color);
                g2.fillOval(x, y, 16, 16);

                // Adicionar borda
                g2.setColor(color.darker());
                g2.drawOval(x, y, 16, 16);

                g2.dispose();
            }

            @Override
            public int getIconWidth() {
                return 16;
            }

            @Override
            public int getIconHeight() {
                return 16;
            }
        };
    }

    private Image createAppIcon() {
        // Criar um ícone simples para a aplicação
        int size = 64;
        java.awt.image.BufferedImage img = new java.awt.image.BufferedImage(
                size, size, java.awt.image.BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Fundo gradiente
        GradientPaint gradient = new GradientPaint(0, 0, new Color(52, 152, 219),
                size, size, new Color(41, 128, 185));
        g2.setPaint(gradient);
        g2.fillRoundRect(0, 0, size, size, 12, 12);

        // Letra "P"
        g2.setColor(Color.WHITE);
        g2.setFont(new Font("Segoe UI", Font.BOLD, 40));
        FontMetrics fm = g2.getFontMetrics();
        String letter = "P";
        int x = (size - fm.stringWidth(letter)) / 2;
        int y = ((size - fm.getHeight()) / 2) + fm.getAscent();
        g2.drawString(letter, x, y);

        g2.dispose();
        return img;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame();
            frame.setVisible(true);
        });
    }
}