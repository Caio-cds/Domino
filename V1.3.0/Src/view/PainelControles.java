package view;

import java.awt.*;
import javax.swing.*;
import util.Pedras2;
import util.SoundPlayer;

// Painel com botões de ações de jogo: jogar, comprar, passar, histórico e sair.
public class PainelControles extends JPanel {

    private JButton btnEsquerda;
    private JButton btnDireita;
    private JButton btnComprar;
    private JButton btnPassar;
    private JButton btnHistorico;
    private JButton btnNovoJogo;
    private JButton btnSair;

    private JanelaJogo janela;

    public PainelControles(JanelaJogo janela) {
        this.janela = janela;
        configurarPainel();
        inicializarComponentes();
    }

    private void configurarPainel() {
        setBackground(new Color(12, 14, 12));
        setPreferredSize(new Dimension(240, 400));
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(BorderFactory.createEmptyBorder(18, 14, 18, 14));
    }

    private void inicializarComponentes() {
        btnEsquerda = new JButton("Jogar na Esquerda");
        btnDireita = new JButton("Jogar na Direita");
        btnComprar = new JButton("Comprar");
        btnPassar = new JButton("Passar a Vez");
        btnHistorico = new JButton("Ver Historico");
        btnNovoJogo = new JButton("Novo Jogo");
        btnSair = new JButton("Sair");

        estilizarBotao(btnEsquerda);
        estilizarBotao(btnDireita);
        estilizarBotao(btnComprar);
        estilizarBotao(btnPassar);
        estilizarBotao(btnHistorico);
        estilizarBotao(btnNovoJogo);
        estilizarBotao(btnSair);

        btnEsquerda.addActionListener(e -> jogarSelecionada(true));
        btnDireita.addActionListener(e -> jogarSelecionada(false));

        btnComprar.addActionListener(e -> {
            SoundPlayer.tocar("click.wav", false);
            janela.comprarPedra();
        });

        btnPassar.addActionListener(e -> {
            SoundPlayer.tocar("aviso.wav", false);

            int confirm = JOptionPane.showConfirmDialog(
                    janela,
                    "Tem certeza que deseja passar a vez?",
                    "Confirmar",
                    JOptionPane.YES_NO_OPTION
            );

            if (confirm == JOptionPane.YES_OPTION) {
                janela.passarVez();
                janela.getPainelMao().limparSelecao();
            }
        });

        btnHistorico.addActionListener(e -> {
            SoundPlayer.tocar("click.wav", false);
            new Historico().setVisible(true);
        });

        btnNovoJogo.addActionListener(e -> {
            SoundPlayer.tocar("click.wav", false);
            janela.novoJogo();
        });

        btnSair.addActionListener(e -> {
            SoundPlayer.tocar("click.wav", false);
            SoundPlayer.parar();
            System.exit(0);
        });

        adicionarBotao(btnEsquerda);
        adicionarBotao(btnDireita);

        if (janela.getQtdJogadores() <= 3) {
            adicionarBotao(btnComprar);
        }

        adicionarBotao(btnPassar);
        add(Box.createVerticalStrut(20));
        adicionarBotao(btnHistorico);
        adicionarBotao(btnNovoJogo);
        adicionarBotao(btnSair);
        add(Box.createVerticalGlue());
    }

    private void jogarSelecionada(boolean esquerda) {
        Pedras2 selecionada = janela.getPainelMao().getPedraSelecionada();

        if (selecionada != null) {
            janela.jogarPedra(selecionada, esquerda);
            janela.getPainelMao().limparSelecao();
            return;
        }

        SoundPlayer.tocar("aviso.wav", false);
        JOptionPane.showMessageDialog(
                janela,
                "Selecione uma pedra primeiro!",
                "Aviso",
                JOptionPane.WARNING_MESSAGE
        );
    }

    private void estilizarBotao(JButton botao) {
        botao.setAlignmentX(Component.CENTER_ALIGNMENT);
        botao.setMaximumSize(new Dimension(190, 46));
        botao.setPreferredSize(new Dimension(190, 46));
        botao.setFont(new Font("Arial", Font.BOLD, 14));
        botao.setForeground(Color.WHITE);
        botao.setBackground(new Color(20, 130, 55));
        botao.setFocusPainted(false);
        botao.setBorderPainted(false);
        botao.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    private void adicionarBotao(JButton botao) {
        add(botao);
        add(Box.createVerticalStrut(10));
    }

    public void habilitarControles(boolean habilitar) {
        btnEsquerda.setEnabled(habilitar);
        btnDireita.setEnabled(habilitar);
        btnComprar.setEnabled(habilitar);
        btnPassar.setEnabled(habilitar);
        btnHistorico.setEnabled(habilitar);
        btnNovoJogo.setEnabled(habilitar);
        btnSair.setEnabled(habilitar);
    }

    public void setComprarEnabled(boolean habilitar) {
        btnComprar.setEnabled(habilitar);
    }

    public void setPassarEnabled(boolean habilitar) {
        btnPassar.setEnabled(habilitar);
    }

}
