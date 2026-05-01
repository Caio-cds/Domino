package view;

// Tela inicial do jogo com opções de configurar jogadores, volume e iniciar partida.
import java.awt.*;
import javax.swing.*;
import util.SoundPlayer;

public class Menu extends JFrame {

    private BackgroundPanel fundo;
    private JLabel lblVolumeValue;
    private JSlider sliderVolume;
    private boolean encerrando = false;

    public Menu() {
        setTitle("Domino Premium");
        setSize(1000, 700);
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                shutdown();
            }
        });

        fundo = new BackgroundPanel("/images/domino.jpg");
        fundo.setLayout(new GridBagLayout());
        add(fundo);

        mostrarMenuPrincipal();
        SoundPlayer.tocar("game_start.wav", true);
    }

    private void mostrarMenuPrincipal() {
        fundo.removeAll();

        JPanel card = new JPanel(new GridBagLayout());
        card.setPreferredSize(new Dimension(430, 420));
        card.setOpaque(false);

        JButton iniciar = criarBotao("INICIAR JOGO");
        JButton sair = criarBotao("SAIR");

        iniciar.addActionListener(e -> mostrarEscolhaJogadores());
        sair.addActionListener(e -> shutdown());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.weightx = 1.0;
        gbc.weighty = 1.0;

        adicionarCabecalho(card, gbc, "DOMIN\u00d3", "Estruturas de Dados \u2022 Java Swing");

        gbc.gridy = 1;
        gbc.insets = new Insets(35, 0, 10, 0);
        card.add(iniciar, gbc);

        gbc.gridy = 2;
        gbc.insets = new Insets(12, 0, 12, 0);
        card.add(sair, gbc);

        GridBagConstraints cardConstraints = new GridBagConstraints();
        cardConstraints.gridx = 0;
        cardConstraints.gridy = 0;
        cardConstraints.weightx = 1.0;
        cardConstraints.weighty = 1.0;
        cardConstraints.anchor = GridBagConstraints.CENTER;
        cardConstraints.fill = GridBagConstraints.NONE;

        fundo.add(card, cardConstraints);
        fundo.add(criarVolumeOverlay(), criarVolumeConstraints());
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

        GridBagConstraints cardConstraints = new GridBagConstraints();
        cardConstraints.gridx = 0;
        cardConstraints.gridy = 0;
        cardConstraints.weightx = 1.0;
        cardConstraints.weighty = 1.0;
        cardConstraints.anchor = GridBagConstraints.CENTER;
        cardConstraints.fill = GridBagConstraints.NONE;

        fundo.add(card, cardConstraints);
        fundo.add(criarVolumeOverlay(), criarVolumeConstraints());
        atualizarFundo();
    }

    private JPanel criarVolumeOverlay() {
        JPanel painel = new JPanel();
        painel.setLayout(new BoxLayout(painel, BoxLayout.Y_AXIS));
        painel.setOpaque(false);
        painel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel lblVolume = new JLabel("VOLUME");
        lblVolume.setFont(new Font("Arial", Font.BOLD, 14));
        lblVolume.setForeground(Color.WHITE);
        lblVolume.setAlignmentX(Component.CENTER_ALIGNMENT);

        sliderVolume = new JSlider(SwingConstants.VERTICAL, 0, 100, (int)(SoundPlayer.getVolumeGlobal() * 100));
        sliderVolume.setPreferredSize(new Dimension(40, 180));
        sliderVolume.setOpaque(false);
        sliderVolume.setMajorTickSpacing(25);
        sliderVolume.setPaintTicks(true);
        sliderVolume.setForeground(Color.WHITE);
        sliderVolume.setAlignmentX(Component.CENTER_ALIGNMENT);
        sliderVolume.setUI(new javax.swing.plaf.basic.BasicSliderUI(sliderVolume) {
            @Override
            public void paintThumb(Graphics g) {
                Graphics2D g2d = (Graphics2D) g;
                g2d.setColor(Color.WHITE);
                g2d.fillOval(thumbRect.x, thumbRect.y, thumbRect.width, thumbRect.height);
            }

            @Override
            public void paintTrack(Graphics g) {
                Graphics2D g2d = (Graphics2D) g;
                g2d.setColor(new Color(255, 255, 255, 150));
                g2d.fillRect(trackRect.x + trackRect.width / 2 - 2, trackRect.y,
                           4, trackRect.height);
            }
        });

        lblVolumeValue = new JLabel(sliderVolume.getValue() + "%");
        lblVolumeValue.setFont(new Font("Arial", Font.BOLD, 14));
        lblVolumeValue.setForeground(Color.WHITE);
        lblVolumeValue.setAlignmentX(Component.CENTER_ALIGNMENT);
        lblVolumeValue.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));

        sliderVolume.addChangeListener(e -> {
            int value = sliderVolume.getValue();
            lblVolumeValue.setText(value + "%");
            float volume = value / 100.0f;
            SoundPlayer.setVolumeGlobal(volume);
        });

        painel.add(lblVolume);
        painel.add(Box.createRigidArea(new Dimension(0, 6)));
        painel.add(sliderVolume);
        painel.add(lblVolumeValue);

        return painel;
    }

    private GridBagConstraints criarVolumeConstraints() {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 1.0;
        gbc.weighty = 1.0;
        gbc.anchor = GridBagConstraints.SOUTHEAST;
        gbc.insets = new Insets(0, 0, 20, 20);
        return gbc;
    }

    private void adicionarCabecalho(JPanel card, GridBagConstraints gbc, String tituloTexto, String subtituloTexto) {
        JLabel titulo = new JLabel(tituloTexto);
        titulo.setFont(new Font("Arial", Font.BOLD, 60));
        titulo.setForeground(Color.WHITE);

        JLabel subtitulo = new JLabel(subtituloTexto);
        subtitulo.setFont(new Font("Arial", Font.PLAIN, 16));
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

    private void shutdown() {
        if (encerrando) {
            return;
        }
        encerrando = true;
        SoundPlayer.parar();
        dispose();
        System.exit(0);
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
