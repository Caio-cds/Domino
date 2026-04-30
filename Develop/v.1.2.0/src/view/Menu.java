package view;

import util.SoundPlayer;
import javax.swing.*;
import java.awt.*;

public class Menu extends JFrame {

    private BackgroundPanel fundo;

    public Menu() {
        setTitle("Domino Premium");
        setSize(1000, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        fundo = new BackgroundPanel("/images/domino.jpg");
        fundo.setLayout(new GridBagLayout());
        add(fundo);

        mostrarMenuPrincipal();
        SoundPlayer.tocar("game_start.wav", true);
    }

    private void mostrarMenuPrincipal() {
        fundo.removeAll();

        JPanel card = new JPanel(new GridBagLayout());
        card.setPreferredSize(new Dimension(430, 360));
        card.setOpaque(false);

        JButton iniciar = criarBotao("INICIAR JOGO");
        JButton sair = criarBotao("SAIR");

        iniciar.addActionListener(e -> mostrarEscolhaJogadores());
        sair.addActionListener(e -> System.exit(0));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;

        adicionarCabecalho(card, gbc, "DOMIN\u00d3", "Estruturas de Dados \u2022 Java Swing");

        gbc.gridy = 3;
        gbc.insets = new Insets(45, 0, 12, 0);
        card.add(iniciar, gbc);

        gbc.gridy = 4;
        gbc.insets = new Insets(12, 0, 12, 0);
        card.add(sair, gbc);

        fundo.add(card);
        atualizarFundo();
    }

    private void mostrarEscolhaJogadores() {
        fundo.removeAll();

        JPanel card = new JPanel(new GridBagLayout());
        card.setPreferredSize(new Dimension(430, 430));
        card.setOpaque(false);

        JButton doisJogadores = criarBotao("2 JOGADORES");
        JButton tresJogadores = criarBotao("3 JOGADORES");
        JButton quatroJogadores = criarBotao("4 JOGADORES");
        JButton voltar = criarBotao("VOLTAR");

        doisJogadores.addActionListener(e -> iniciarJogo(2));
        tresJogadores.addActionListener(e -> iniciarJogo(3));
        quatroJogadores.addActionListener(e -> iniciarJogo(4));
        voltar.addActionListener(e -> mostrarMenuPrincipal());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;

        adicionarCabecalho(card, gbc, "DOMIN\u00d3", "Escolha a quantidade de jogadores");

        gbc.gridy = 3;
        gbc.insets = new Insets(35, 0, 10, 0);
        card.add(doisJogadores, gbc);

        gbc.gridy = 4;
        gbc.insets = new Insets(10, 0, 10, 0);
        card.add(tresJogadores, gbc);

        gbc.gridy = 5;
        card.add(quatroJogadores, gbc);

        gbc.gridy = 6;
        gbc.insets = new Insets(22, 0, 10, 0);
        card.add(voltar, gbc);

        fundo.add(card);
        atualizarFundo();
    }

    private void adicionarCabecalho(JPanel card, GridBagConstraints gbc, String tituloTexto, String subtituloTexto) {
        JLabel titulo = new JLabel(tituloTexto);
        titulo.setFont(new Font("Arial", Font.BOLD, 60));
        titulo.setForeground(Color.WHITE);

        JLabel subtitulo = new JLabel(subtituloTexto);
        subtitulo.setFont(new Font("Arial", Font.BOLD, 16));
        subtitulo.setForeground(new Color(230, 230, 230));

        gbc.gridy = 0;
        gbc.insets = new Insets(12, 0, 12, 0);
        card.add(titulo, gbc);

        gbc.gridy = 1;
        card.add(subtitulo, gbc);
    }

    private void iniciarJogo(int qtdJogadores) {
        SoundPlayer.parar();
        dispose();
        new JanelaJogo(qtdJogadores).setVisible(true);
    }

    private void atualizarFundo() {
        fundo.revalidate();
        fundo.repaint();
    }

    private JButton criarBotao(String texto) {
        JButton btn = new JButton(texto);
        btn.setPreferredSize(new Dimension(270, 60));
        btn.setFont(new Font("Arial", Font.BOLD, 18));
        btn.setForeground(Color.WHITE);
        btn.setBackground(new Color(20, 130, 55));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent e) {
                btn.setBackground(new Color(30, 170, 75));
                SoundPlayer.tocar("click.wav", false);
            }

            public void mouseExited(java.awt.event.MouseEvent e) {
                btn.setBackground(new Color(20, 130, 55));
            }
        });

        return btn;
    }

    class BackgroundPanel extends JPanel {
        private Image imagem;

        public BackgroundPanel(String caminho) {
            java.net.URL url = getClass().getResource(caminho);

            if (url != null) {
                imagem = new ImageIcon(url).getImage();
            } else {
                imagem = new ImageIcon("src/images/domino.jpg").getImage();
            }
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);

            if (imagem != null) {
                g.drawImage(imagem, 0, 0, getWidth(), getHeight(), this);
            }

            Graphics2D g2 = (Graphics2D) g.create();
            g2.setColor(new Color(0, 0, 0, 160));
            g2.fillRect(0, 0, getWidth(), getHeight());
            g2.dispose();
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Menu().setVisible(true));
    }
}
