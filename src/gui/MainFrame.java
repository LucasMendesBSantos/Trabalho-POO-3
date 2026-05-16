package gui;

import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {

    public MainFrame() {
        setTitle("Sistema de Provas - POO");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 680);
        setLocationRelativeTo(null);
        setMinimumSize(new Dimension(900, 600));

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 13));

        tabs.addTab("1. Criar Disciplina", UIManager.getIcon("FileView.fileIcon"), new CriarDisciplinaPanel());
        tabs.addTab("2. Gerar Resultado", UIManager.getIcon("FileView.computerIcon"), new GerarResultadoPanel());
        tabs.addTab("3. Gerar Boletins", UIManager.getIcon("FileView.directoryIcon"), new GerarBoletimPanel());

        add(tabs);
    }
}
