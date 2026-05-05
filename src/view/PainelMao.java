package view;

// Painel que exibe a mão do jogador e notifica seleções de peças.
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.border.TitledBorder;
import util.Pedras2;
import util.SoundPlayer;

public class PainelMao extends JPanel {

    private List<Pedras2> mao;
    private Pedras2 pedraSelecionada;
    private int indicePedraSelecionada = -1;

    private final List<PecaClickListener> listeners = new ArrayList<>();

    public PainelMao(List<Pedras2> maoInicial) {
        this.mao = new ArrayList<>(maoInicial);
        configurarPainel();
        atualizarMaoGUI();
    }

    public interface PecaClickListener {
        void onPecaClicada(int indice);
    }

    public void addPecaClickListener(PecaClickListener listener) {
        listeners.add(listener);
    }

    public void removePecaClickListener(PecaClickListener listener) {
        listeners.remove(listener);
    }

    private void notificarClique(int indice) {
        for (PecaClickListener listener : listeners) {
            listener.onPecaClicada(indice);
        }
    }

    private void configurarPainel() {
        setBackground(new Color(16, 18, 16));
        setPreferredSize(new Dimension(900, 132));

        TitledBorder border = BorderFactory.createTitledBorder("Sua Mão");
        border.setTitleFont(new Font("Arial", Font.BOLD, 18));
        border.setTitleColor(Color.WHITE);
        setBorder(border);

        setLayout(new FlowLayout(FlowLayout.CENTER, 10, 10));
    }

    private void selecionarPedra(int indice) {
        if (indice < 0 || indice >= mao.size()) {
            return;
        }

        // Clique na mesma pedra alterna entre selecionar e desselecionar.
        if (pedraSelecionada == mao.get(indice)) {
            pedraSelecionada = null;
            indicePedraSelecionada = -1;
        } else {
            pedraSelecionada = mao.get(indice);
            indicePedraSelecionada = indice;
        }

        SoundPlayer.tocar("click.wav", false);
        notificarClique(indice);
        atualizarMaoGUI();
    }

    public Pedras2 getPedraSelecionada() {
        return pedraSelecionada;
    }

    public int getIndicePedraSelecionada() {
        return indicePedraSelecionada;
    }

    public void setMao(List<Pedras2> novaMao) {
        this.mao = new ArrayList<>(novaMao);
        this.pedraSelecionada = null;
        this.indicePedraSelecionada = -1;
        atualizarMaoGUI();
    }

    public void limparSelecao() {
        this.pedraSelecionada = null;
        this.indicePedraSelecionada = -1;
        atualizarMaoGUI();
    }

    private void atualizarMaoGUI() {
        removeAll();

        // Recria os componentes para refletir compra, jogada ou troca de jogador.
        for (int i = 0; i < mao.size(); i++) {
            Pedras2 pedra = mao.get(i);
            int indiceAtual = i;

            JPanel painelPedra = criarPainelPedra(pedra, indiceAtual);

            JButton botao = new JButton(String.valueOf(i + 1));
            botao.setPreferredSize(new Dimension(75, 28));
            botao.setFocusPainted(false);
            botao.setCursor(new Cursor(Cursor.HAND_CURSOR));
            botao.setFont(new Font("Arial", Font.BOLD, 13));
            botao.setBackground(new Color(245, 245, 245));
            botao.setForeground(new Color(20, 20, 20));

            if (pedra == pedraSelecionada) {
                botao.setBackground(new Color(35, 150, 80));
                botao.setForeground(Color.WHITE);
            }

            botao.addActionListener(e -> selecionarPedra(indiceAtual));

            JPanel container = new JPanel(new BorderLayout(0, 5));
            container.setOpaque(false);
            container.add(painelPedra, BorderLayout.CENTER);
            container.add(botao, BorderLayout.SOUTH);

            add(container);
        }

        revalidate();
        repaint();
    }

    private JPanel criarPainelPedra(Pedras2 pedra, int indice) {
        JPanel painel = new JPanel(new GridLayout(1, 2));
        painel.setPreferredSize(new Dimension(92, 54));
        painel.setBackground(Color.WHITE);
        painel.setCursor(new Cursor(Cursor.HAND_CURSOR));

        aplicarBorda(painel, pedra == pedraSelecionada, false);

        ImageIcon imgA = carregarImagem(pedra.getLadoA());
        ImageIcon imgB = carregarImagem(pedra.getLadoB());

        JLabel ladoA = new JLabel(imgA);
        JLabel ladoB = new JLabel(imgB);

        ladoA.setHorizontalAlignment(SwingConstants.CENTER);
        ladoB.setHorizontalAlignment(SwingConstants.CENTER);

        painel.add(ladoA);
        painel.add(ladoB);

        painel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                selecionarPedra(indice);
            }

            @Override
            public void mouseEntered(MouseEvent e) {
                aplicarBorda(painel, pedra == pedraSelecionada, true);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                aplicarBorda(painel, pedra == pedraSelecionada, false);
            }
        });

        return painel;
    }

    private void aplicarBorda(JPanel painel, boolean selecionada, boolean hover) {
        if (selecionada) {
            painel.setBorder(BorderFactory.createLineBorder(new Color(35, 150, 80), 4));
        } else if (hover) {
            painel.setBorder(BorderFactory.createLineBorder(Color.WHITE, 3));
        } else {
            painel.setBorder(BorderFactory.createLineBorder(new Color(25, 25, 25), 2));
        }
    }

    private ImageIcon carregarImagem(int lado) {
        String caminho = "/images/" + lado + ".png";
        java.net.URL url = getClass().getResource(caminho);

        if (url == null) {
            System.out.println("Imagem não encontrada: " + caminho);
            return null;
        }

        ImageIcon icon = new ImageIcon(url);
        Image img = icon.getImage().getScaledInstance(38, 38, Image.SCALE_SMOOTH);

        return new ImageIcon(img);
    }
}
