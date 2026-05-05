package view;

import java.awt.*;
import javax.swing.*;

// Mostra informações de status do jogo como jogador atual e mensagens.
public class PainelStatus extends JPanel {

    private JLabel lblJogador;
    private JLabel lblVez;
    private JLabel lblMensagem;

    public PainelStatus() {
        configurarPainel();
        inicializarComponentes();
    }

    private void configurarPainel() {
        setBackground(new Color(12, 14, 12));
        setBorder(BorderFactory.createEmptyBorder(12, 20, 12, 20));
        setPreferredSize(new Dimension(800, 64));
        setLayout(new GridLayout(1, 3, 10, 0));
    }

    private void inicializarComponentes() {

        lblJogador = new JLabel("Jogador: 1", SwingConstants.CENTER);
        lblJogador.setFont(new Font("Arial", Font.BOLD, 16));
        lblJogador.setForeground(Color.WHITE);

        lblVez = new JLabel("Sua vez!", SwingConstants.CENTER);
        lblVez.setFont(new Font("Arial", Font.BOLD, 18));

        lblMensagem = new JLabel("Bem-vindo ao jogo!", SwingConstants.CENTER);
        lblMensagem.setFont(new Font("Arial", Font.PLAIN, 14));
        lblMensagem.setForeground(new Color(230, 230, 230));

        add(lblJogador);
        add(lblVez);
        add(lblMensagem);
    }


    public void atualizarJogador(int id) {
        lblJogador.setText("Jogador: " + id);
    }

    public void atualizarVez(boolean suaVez) {
        lblVez.setText(suaVez ? "Sua vez!" : "Aguardando...");
        lblVez.setForeground(suaVez ? new Color(60, 210, 105) : new Color(230, 80, 80));
    }

    public void atualizarMensagem(String mensagem) {
        lblMensagem.setText(mensagem);
    }
}
