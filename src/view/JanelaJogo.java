package view;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import javax.swing.*;
import util.*;

// Janela de jogo principal que controla o fluxo de partida e a interface do jogo.
public class JanelaJogo extends JFrame {

    private PainelMesa painelMesa;
    private PainelMao painelMao;
    private PainelControles painelControles;
    private PainelStatus painelStatus;

    private Cava cava;
    private Lista<Pedras2> mesa;
    private Lista<Jogador2> jogadores;

    private int qtdJogadores = 2;
    private int indiceAtual = 0;
    private int passesConsecutivos = 0;
    private int ultimoJogadorQueJogou = -1;

    public JanelaJogo() {
        this(2);
    }

    public JanelaJogo(int qtdJogadores) {
        this.qtdJogadores = validarQuantidadeJogadores(qtdJogadores);
        configurarJanela();
        iniciarJogo();
        montarInterface();
        atualizarTela();
    }

    private int validarQuantidadeJogadores(int qtdJogadores) {
        if (qtdJogadores < 2 || qtdJogadores > 4) {
            return 2;
        }

        return qtdJogadores;
    }

    private int getDupla(int jogadorId) {
        if (qtdJogadores == 4) {
            if (jogadorId == 1 || jogadorId == 3) return 1;
            if (jogadorId == 2 || jogadorId == 4) return 2;
        }
        return 0; // para 2 e 3 jogadores, não há duplas
    }

    private String getNomeDupla(int jogadorId) {
        if (qtdJogadores == 4) {
            return (jogadorId == 1 || jogadorId == 3)
                    ? "Jogadores 1 e 3"
                    : "Jogadores 2 e 4";
        }
        return "Jogador " + jogadorId;
    }

    private int calcularPontuacaoDupla(int duplaId) {
        int pontuacao = 0;
        for (int i = 0; i < qtdJogadores; i++) {
            Jogador2 j = getJogadorPorIndice(i);
            if (getDupla(j.getId()) == duplaId) {
                pontuacao += j.getPontuacaoRestante();
            }
        }
        return pontuacao;
    }

    private void mostrarPecasRestantes() {
        StringBuilder sb = new StringBuilder("Peças restantes:\n");
        for (int i = 0; i < qtdJogadores; i++) {
            Jogador2 j = getJogadorPorIndice(i);
            sb.append("Jogador ").append(j.getId()).append(": ");
            List<Pedras2> restantes = j.getPedrasDisponiveis();
            if (restantes.isEmpty()) {
                sb.append("Nenhuma - total = 0 pontos.\n");
            } else {
                for (Pedras2 p : restantes) {
                    sb.append("-[").append(p.getLadoA()).append("|").append(p.getLadoB()).append("]- ");
                }
                sb.append("total = ").append(j.getPontuacaoRestante()).append(" pontos.\n");
            }
        }

        // Adicionar sobras no cava apenas para modos 2 e 3 jogadores
        if (qtdJogadores != 4) {
            sb.append("\nSobras no cava:\n");
            boolean temSobras = false;
            for (Pedras2 p : cava.getDomino()) {
                if (p.isDisponivel()) {
                    sb.append("-[").append(p.getLadoA()).append("|").append(p.getLadoB()).append("]- ");
                    temSobras = true;
                }
            }
            if (!temSobras) {
                sb.append("Nenhuma");
            }
            sb.append("\n");
        }

        JTextArea textArea = new JTextArea(sb.toString());
        textArea.setEditable(false);
        textArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JScrollPane scrollPane = new JScrollPane(textArea);
        scrollPane.setPreferredSize(new Dimension(600, 300)); // Pop-up mais largo

        JOptionPane.showMessageDialog(this, scrollPane, "Contagem de Peças", JOptionPane.INFORMATION_MESSAGE);
    }

    private void configurarJanela() {
        setTitle("Jogo de Dominó");
        setSize(1200, 760);
        setMinimumSize(new Dimension(980, 640));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setLayout(new BorderLayout());
        getContentPane().setBackground(Color.BLACK);
    }

    private void iniciarJogo() {
        // Cada nova partida comeca com historico limpo, domino completo e mesa vazia.
        HistoricoXML.limpar();

        cava = new Cava();
        cava.criarDomino();

        mesa = new Lista<>();
        jogadores = new Lista<>();

        for (int i = 0; i < qtdJogadores; i++) {
            Jogador2 jogador = new Jogador2();
            jogador.setId(i + 1);
            jogadores.addFim(jogador);
        }

        distribuirPedras();
    }

    private void distribuirPedras() {
        Node<Jogador2> aux = jogadores.getHead().getNext();

        // Distribui 7 pedras aleatorias para cada jogador e marca essas pedras como fora da cava.
        for (int j = 0; j < qtdJogadores; j++) {
            Jogador2 jogador = aux.getValue();

            for (int i = 0; i < 7; i++) {
                Pedras2 pedra = sortearPedra();
                jogador.setPedra(pedra);
                pedra.setDisponivel(false);
            }

            aux = aux.getNext();
        }
    }

    private Pedras2 sortearPedra() {
        Random random = new Random();
        Pedras2[] domino = cava.getDomino();

        int indice;

        do {
            indice = random.nextInt(domino.length);
        } while (!domino[indice].isDisponivel());

        return domino[indice];
    }

    private Jogador2 getJogadorAtual() {
        return getJogadorPorIndice(indiceAtual);
    }

    private Jogador2 getJogadorPorIndice(int indice) {
        Node<Jogador2> aux = jogadores.getHead().getNext();

        for (int i = 0; i < indice; i++) {
            aux = aux.getNext();
        }

        return aux.getValue();
    }

    private int getIdJogadorAtual() {
        return getJogadorAtual().getId();
    }

    private void proximoJogador() {
        indiceAtual = (indiceAtual + 1) % qtdJogadores;
    }

    private void montarInterface() {
        painelStatus = new PainelStatus();
        painelMesa = new PainelMesa();

        painelMao = new PainelMao(getMaoJogadorAtual());

        JScrollPane scrollMao = new JScrollPane(
                painelMao,
                JScrollPane.VERTICAL_SCROLLBAR_NEVER,
                JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED
        );
        scrollMao.setBorder(null);
        scrollMao.getViewport().setBackground(new Color(16, 18, 16));

        painelControles = new PainelControles(this);

        add(painelStatus, BorderLayout.NORTH);
        add(painelMesa, BorderLayout.CENTER);
        add(scrollMao, BorderLayout.SOUTH);
        add(painelControles, BorderLayout.EAST);
    }

    private List<Pedras2> getMaoJogadorAtual() {
        return new ArrayList<>(getJogadorAtual().getPedrasDisponiveis());
    }

    private void atualizarTela() {
        painelMesa.limparMesa();

        // Recria a representacao visual a partir da lista oficial de pedras na mesa.
        Node<Pedras2> atual = mesa.getHead().getNext();

        while (atual != null) {
            painelMesa.adicionarPedra(atual.getValue(), false);
            atual = atual.getNext();
        }

        painelMao.setMao(getMaoJogadorAtual());

        painelStatus.atualizarJogador(getIdJogadorAtual());
        painelStatus.atualizarVez(true);
        painelStatus.atualizarMensagem("Cava: " + contarDisponiveis() + " pedras");
        atualizarControles();
    }

    private void atualizarControles() {
        Jogador2 jogadorAtual = getJogadorAtual();
        boolean temJogada = podeJogar(jogadorAtual);
        boolean cavaVazia = contarDisponiveis() == 0;
        boolean mesaVazia = mesa.getHead().getNext() == null;

        painelControles.setComprarEnabled(!temJogada && !cavaVazia && !mesaVazia);
        painelControles.setPassarEnabled(!temJogada && cavaVazia && !mesaVazia);
    }

    private int contarDisponiveis() {
        int contador = 0;

        for (Pedras2 pedra : cava.getDomino()) {
            if (pedra.isDisponivel()) {
                contador++;
            }
        }

        return contador;
    }

    public PainelMao getPainelMao() {
        return painelMao;
    }

    public int getQtdJogadores() {
        return qtdJogadores;
    }

    public void jogarPedra(Pedras2 pedra, boolean esquerda) {
        Jogador2 jogadorAtual = getJogadorAtual();

        if (pedra == null) {
            JOptionPane.showMessageDialog(this, "Selecione uma pedra primeiro!");
            return;
        }

        if (mesa.getHead().getNext() == null) {
            // Primeira jogada nao precisa validar encaixe, pois ainda nao ha pontas na mesa.
            mesa.addFim(pedra);
            painelMesa.adicionarPedraAnimada(pedra, false);
            HistoricoXML.salvarJogada(getIdJogadorAtual(), pedra, "inicio");
            finalizarJogada(jogadorAtual, pedra);
            return;
        }

        Pedras2 cabeca = mesa.getHead().getNext().getValue();
        Pedras2 cauda = mesa.getTail().getValue();

        // Valida primeiro contra as duas pontas; depois confirma o lado escolhido pelo jogador.
        if (!encaixa(pedra, cabeca, cauda)) {
            SoundPlayer.tocar("erro.wav", false);
            JOptionPane.showMessageDialog(this, "Essa pedra não encaixa na mesa!");
            return;
        }

        if (esquerda) {
            if (!encaixaEsquerda(pedra, cabeca)) {
                SoundPlayer.tocar("erro.wav", false);
                JOptionPane.showMessageDialog(this, "Essa pedra não encaixa à esquerda!");
                return;
            }

            if (pedra.getLadoB() != cabeca.getLadoA()) {
                // Inverte a pedra para manter o valor compativel encostado na ponta esquerda.
                pedra.swap();
            }

            mesa.addInicio(pedra);
            painelMesa.adicionarPedraAnimada(pedra, true);
            HistoricoXML.salvarJogada(getIdJogadorAtual(), pedra, "esquerda");

        } else {
            if (!encaixaDireita(pedra, cauda)) {
                SoundPlayer.tocar("erro.wav", false);
                JOptionPane.showMessageDialog(this, "Essa pedra não encaixa à direita!");
                return;
            }

            if (pedra.getLadoA() != cauda.getLadoB()) {
                // Inverte a pedra para manter o valor compativel encostado na ponta direita.
                pedra.swap();
            }

            mesa.addFim(pedra);
            painelMesa.adicionarPedraAnimada(pedra, false);
            HistoricoXML.salvarJogada(getIdJogadorAtual(), pedra, "direita");
        }

        finalizarJogada(jogadorAtual, pedra);
    }

    private void finalizarJogada(Jogador2 jogadorAtual, Pedras2 pedra) {
        // Uma pedra jogada sai da mao disponivel do jogador e reinicia a contagem de passes.
        pedra.setJogada(true);
        passesConsecutivos = 0;
        ultimoJogadorQueJogou = getIdJogadorAtual();
        SoundPlayer.tocar("jogada_correta.wav", false);

        if (venceu(jogadorAtual)) {
            SoundPlayer.tocar("vitoria.wav", false);
            if (qtdJogadores == 4) {
                String duplaNome = getNomeDupla(getIdJogadorAtual());
                JOptionPane.showMessageDialog(
                        this,
                        duplaNome + " ganharam.",
                        "Vitória da dupla!",
                        JOptionPane.INFORMATION_MESSAGE
                );
            } else {
                JOptionPane.showMessageDialog(
                        this,
                        "Jogador " + getIdJogadorAtual() + " venceu!",
                        "Vitória!",
                        JOptionPane.INFORMATION_MESSAGE
                );
            }
            mostrarPecasRestantes();
            novoJogo();
            return;
        }

        proximoJogador();
        atualizarTela();
    }

    public void comprarPedra() {
        Jogador2 jogadorAtual = getJogadorAtual();

        // Pela regra usada aqui, so compra quando nao ha jogada possivel na mao.
        if (mesa.getHead().getNext() == null) {
            JOptionPane.showMessageDialog(this, "A mesa ainda esta vazia. Jogue qualquer pedra.");
            return;
        }

        if (podeJogar(jogadorAtual)) {
            JOptionPane.showMessageDialog(this, "Você já tem pedra para jogar!");
            return;
        }

        if (contarDisponiveis() <= 0) {
            JOptionPane.showMessageDialog(this, "Cava vazia. Você deve passar.");
            return;
        }

        Pedras2 comprada = sortearPedra();
        comprada.setDisponivel(false);
        jogadorAtual.setPedra(comprada);
        passesConsecutivos = 0;

        SoundPlayer.tocar("peca_recebida.wav", false);
        atualizarTela();
    }

    public void passarVez() {
        Jogador2 jogadorAtual = getJogadorAtual();

        // O passe so e permitido quando o jogador nao consegue encaixar nenhuma pedra.
        if (mesa.getHead().getNext() == null) {
            JOptionPane.showMessageDialog(this, "A mesa ainda esta vazia. Jogue qualquer pedra.");
            return;
        }

        if (podeJogar(jogadorAtual)) {
            JOptionPane.showMessageDialog(this, "Você tem pedra para jogar. Não pode passar!");
            return;
        }

        SoundPlayer.tocar("passar.wav", false);
        passesConsecutivos++;

        if (contarDisponiveis() == 0 && passesConsecutivos >= qtdJogadores) {
            finalizarJogoTrancado();
            return;
        }

        proximoJogador();
        atualizarTela();
    }

    private boolean podeJogar(Jogador2 jogador) {
        if (mesa.getHead().getNext() == null) {
            return !jogador.getPedrasDisponiveis().isEmpty();
        }

        // Compara cada pedra disponivel com as duas pontas atuais da mesa.
        Pedras2 cabeca = mesa.getHead().getNext().getValue();
        Pedras2 cauda = mesa.getTail().getValue();

        for (Pedras2 pedra : jogador.getPedrasDisponiveis()) {
            if (encaixa(pedra, cabeca, cauda)) {
                return true;
            }
        }

        return false;
    }

    private boolean venceu(Jogador2 jogador) {
        return jogador.getPedrasDisponiveis().isEmpty();
    }

    private void finalizarJogoTrancado() {
        if (qtdJogadores == 4) {
            int pontDupla1 = calcularPontuacaoDupla(1);
            int pontDupla2 = calcularPontuacaoDupla(2);
            int vencedorDupla;
            if (pontDupla1 < pontDupla2) {
                vencedorDupla = 1;
            } else if (pontDupla2 < pontDupla1) {
                vencedorDupla = 2;
            } else {
                // empate, último jogador que jogou perde
                int duplaUltimo = getDupla(ultimoJogadorQueJogou);
                vencedorDupla = (duplaUltimo == 1) ? 2 : 1;
            }
            SoundPlayer.tocar("game_over.wav", false);
            JOptionPane.showMessageDialog(
                    this,
                    "Jogo trancado! Dupla " + vencedorDupla + " venceu."
            );
        } else {
            // lógica original para 2 e 3 jogadores
            Jogador2 vencedor = getJogadorPorIndice(0);
            for (int i = 1; i < qtdJogadores; i++) {
                Jogador2 jogador = getJogadorPorIndice(i);
                if (jogador.getPontuacaoRestante() < vencedor.getPontuacaoRestante()) {
                    vencedor = jogador;
                }
            }
            SoundPlayer.tocar("game_over.wav", false);
            JOptionPane.showMessageDialog(
                    this,
                    "Jogo trancado! Jogador " + vencedor.getId()
                            + " venceu com " + vencedor.getPontuacaoRestante() + " pontos restantes."
            );
        }
        mostrarPecasRestantes();
        novoJogo();
    }

    private boolean encaixa(Pedras2 pedra, Pedras2 cabeca, Pedras2 cauda) {
        return encaixaEsquerda(pedra, cabeca) || encaixaDireita(pedra, cauda);
    }

    private boolean encaixaEsquerda(Pedras2 pedra, Pedras2 cabeca) {
        return pedra.getLadoA() == cabeca.getLadoA()
                || pedra.getLadoB() == cabeca.getLadoA();
    }

    private boolean encaixaDireita(Pedras2 pedra, Pedras2 cauda) {
        return pedra.getLadoA() == cauda.getLadoB()
                || pedra.getLadoB() == cauda.getLadoB();
    }

    public void novoJogo() {
        dispose();
        new Menu().setVisible(true);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Menu().setVisible(true));
    }
}
