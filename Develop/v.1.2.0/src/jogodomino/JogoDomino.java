package jogodomino;

import util.Pedras2;
import util.Cava;
import util.Jogador2;
import util.Lista;
import util.Node;

import java.util.Scanner;
import java.util.Random;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class JogoDomino {

    public static void main(String[] args) {
        System.out.print("\033[H\033[2J");
        System.out.flush();

        
        Random rdm = new Random();

        try (Scanner input = new Scanner(System.in)) {

            int qtdJogadores = qtdJogadores(input);

            Cava domino = new Cava();
            domino.criarDomino();

            // Monta uma lista circular para percorrer os jogadores em ordem de turno.
            Node<Jogador2> primeiroJogador = null;
            Node<Jogador2> atual = null;

            for (int i = 0; i < qtdJogadores; i++) {
                Jogador2 jogador = new Jogador2();
                jogador.setId(i + 1);

                Node<Jogador2> novoNo = new Node<>();
                novoNo.setValue(jogador);

                if (primeiroJogador == null) {
                    primeiroJogador = novoNo;
                    atual = primeiroJogador;
                } else {
                    atual.setNext(novoNo);
                    atual = novoNo;
                }
            }

            atual.setNext(primeiroJogador);

            Node<Jogador2> distribuidor = primeiroJogador;

            // Distribui 7 pedras aleatorias para cada jogador e remove essas pedras da cava.
            for (int j = 0; j < qtdJogadores; j++) {
                for (int i = 0; i < 7; i++) {
                    int indiceDaPeca;

                    do {
                        indiceDaPeca = rdm.nextInt(28);
                    } while (domino.getDomino()[indiceDaPeca].getStatus() == false);

                    distribuidor.getValue().setPedra(domino.getDomino()[indiceDaPeca]);
                    domino.getDomino()[indiceDaPeca].setStatus(false);
                }

                distribuidor = distribuidor.getNext();
            }

            Lista<Pedras2> mesa = new Lista<>();

            int continuar = 1;
            int lado;

            Node<Jogador2> turnoAtual = primeiroJogador;

            Node<Jogador2> impressora = primeiroJogador;

            for (int i = 0; i < qtdJogadores; i++) {
                System.out.println("Mão do jogador " + impressora.getValue().getId());
                impressora.getValue().mostraMao();
                impressora = impressora.getNext();
            }
            
            int contadorPassesSeguidos = 0; // Variável para controlar o trancamento (empate)

            while (continuar == 1) {
                Jogador2 jogadorVez = turnoAtual.getValue();

                if (mesa.head.getNext() == null) {
                    // A primeira pedra apenas inicia a mesa; as proximas precisam encaixar nas pontas.
                    System.out.println("=~=~=~=~=~=~=~=~=~=~=~=~=~=~=~=~=~=~=~");
                    System.out.println("          Iniciando o jogo");
                    System.out.println("=~=~=~=~=~=~=~=~=~=~=~=~=~=~=~=~=~=~=~");

                    int indiceMao = entradaJogador(jogadorVez, input);
                    Pedras2 pedraDaMao = jogadorVez.getPedraMao(indiceMao);

                    mesa.addFim(pedraDaMao);
                    pedraDaMao.setJogada(true);

                    contadorPassesSeguidos = 0;// Reinicia o contador de passes seguidos após uma jogada bem-sucedida
                  
                } else {
                    Pedras2 pedraCabeca = mesa.head.getNext().getValue();
                    Pedras2 pedraCauda = mesa.tail.getValue();

                    // Se nao houver peca compativel, o jogador passa automaticamente.
                    if (jogadorVez.checaSePodeJogar(pedraCabeca, pedraCauda) == false) {
                        System.out.println("Jogador " + jogadorVez.getId() + " passou a vez!");                    
                        
                        contadorPassesSeguidos++; // Incrementa o contador de passes seguidos
                    
                    } else {
                        int indiceMao = entradaJogador(jogadorVez, input);
                        Pedras2 pedraDaMao = jogadorVez.getPedraMao(indiceMao);

                        while (pedraDaMao.getLadoA() != pedraCabeca.getLadoA()
                                && pedraDaMao.getLadoB() != pedraCabeca.getLadoA()
                                && pedraDaMao.getLadoA() != pedraCauda.getLadoB()
                                && pedraDaMao.getLadoB() != pedraCauda.getLadoB()) {

                            System.out.println("Pedra Cabeça: " + pedraCabeca.getLadoA()
                                    + ", Pedra Cauda: " + pedraCauda.getLadoB());

                            System.out.println("Pedra não cola com a mesa!");
                            System.out.println("Selecione uma nova pedra...");
                            System.out.println("Escolha a pedra a ser jogada (pelo índice):");

                            indiceMao = input.nextInt();
                            pedraDaMao = jogadorVez.getPedraMao(indiceMao);
                        }

                        if ((pedraDaMao.getLadoB() == pedraCabeca.getLadoA()
                                && pedraDaMao.getLadoA() == pedraCauda.getLadoB())
                                || (pedraDaMao.getLadoA() == pedraCabeca.getLadoA()
                                && pedraDaMao.getLadoB() == pedraCauda.getLadoB())) {

                            System.out.println("Posição da pedra (0) esquerda / (1) direita:");
                            // Quando a pedra encaixa nos dois lados, o jogador escolhe a ponta.
                            lado = input.nextInt();

                            if (lado == 0) {
                                if (pedraDaMao.getLadoB() != pedraCabeca.getLadoA()) {
                                    pedraDaMao.swap();
                                }

                                mesa.addInicio(pedraDaMao);
                                pedraDaMao.setJogada(true);
                            }

                            if (lado == 1) {
                                if (pedraDaMao.getLadoA() != pedraCauda.getLadoB()) {
                                    pedraDaMao.swap();
                                }

                                mesa.addFim(pedraDaMao);
                                pedraDaMao.setJogada(true);
                            }
                        } else {
                            if (pedraDaMao.getLadoB() == pedraCabeca.getLadoA()) {
                                mesa.addInicio(pedraDaMao);
                                pedraDaMao.setJogada(true);
                            } else if (pedraDaMao.getLadoA() == pedraCabeca.getLadoA()) {
                                pedraDaMao.swap();
                                mesa.addInicio(pedraDaMao);
                                pedraDaMao.setJogada(true);
                            } else if (pedraDaMao.getLadoA() == pedraCauda.getLadoB()) {
                                mesa.addFim(pedraDaMao);
                                pedraDaMao.setJogada(true);
                            } else if (pedraDaMao.getLadoB() == pedraCauda.getLadoB()) {
                                pedraDaMao.swap();
                                mesa.addFim(pedraDaMao);
                                pedraDaMao.setJogada(true);
                            }
                        }

                        contadorPassesSeguidos = 0; // Reinicia o contador de passes seguidos após uma jogada bem-sucedida
                    }
                }

                if (contadorPassesSeguidos >= qtdJogadores) {
                    exibirRankingVencedorPorPontos(primeiroJogador, qtdJogadores);
                    break; 
                }

                System.out.println("Fim da jogada!");
                

                if (jogadorVez.checaVitoria() == true) {
                    System.out.println("Jogador " + jogadorVez.getId() + " venceu!!!");
                    System.out.println("GAMEOVER");
                    break;
                } else {
                    turnoAtual = turnoAtual.getNext();

                    System.out.println("Deseja continuar? (0 = não, 1 = sim)");
                    continuar = input.nextInt();

                    System.out.println("Mão do jogador " + turnoAtual.getValue().getId());
                    turnoAtual.getValue().mostraMao();
                }
            }
        }
    }

    static void exibirRankingVencedorPorPontos(Node<Jogador2> primeiro, int total) {
        System.out.println("\nxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxx");
        System.out.println("   JOGO TRANCADO! NINGUÉM PODE JOGAR.   ");
        System.out.println("xxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxx");

        List<Jogador2> listaParaRanking = new ArrayList<>();
        Node<Jogador2> aux = primeiro;
        
        // Adiciona todos os jogadores na lista para ordenação
        for (int i = 0; i < total; i++) {
            listaParaRanking.add(aux.getValue());
            aux = aux.getNext();
        }

        // Ordena os jogadores: quem tem MENOS pontos restantes fica em primeiro
        Collections.sort(listaParaRanking, Comparator.comparingInt(Jogador2::getPontuacaoRestante));

        System.out.println("\n--- PONTUAÇÃO FINAL (MENOR PONTUAÇÃO VENCE) ---");
        for (int i = 0; i < listaParaRanking.size(); i++) {
            Jogador2 j = listaParaRanking.get(i);
            System.out.println((i + 1) + "º Lugar: Jogador " + j.getId() + " com " + j.getPontuacaoRestante() + " pontos.");
        }

        System.out.println("\nO VENCEDOR É O JOGADOR " + listaParaRanking.get(0).getId() + "!");
        System.out.println("==============================================");
    }

    static int qtdJogadores(Scanner input) {
        int valido = 0;
        int qtdJogadores;

        // O jogo suporta partidas de 2, 3 ou 4 jogadores.
        do {
            System.out.println("Informe a quantidade de jogadores: ");
            qtdJogadores = input.nextInt();

            if (qtdJogadores != 2 && qtdJogadores != 3 && qtdJogadores != 4) {
                System.out.println("Quantidade informada inválida!!!\n");
            } else {
                valido = 1;
            }
        } while (valido == 0);

        return qtdJogadores;
    }

    static int entradaJogador(Jogador2 jogadorVez, Scanner input) {
        System.out.println("=~=~=~=~=~=~=~=~=~=~=~=~=~=~=~=~=~=~=~");
        System.out.println("Vez do Jogador " + jogadorVez.getId());
        System.out.println("Escolha a pedra a ser jogada (pelo índice):");

        int indiceMao = input.nextInt();

        Pedras2 pedraDaMao = jogadorVez.getPedraMao(indiceMao);

        // Impede selecionar uma pedra ja usada em rodadas anteriores.
        while (pedraDaMao.getJogada() == true) {
            System.out.println("A pedra selecionada já foi jogada!");
            System.out.println("Selecione uma nova pedra (pelo índice):");

            indiceMao = input.nextInt();
            pedraDaMao = jogadorVez.getPedraMao(indiceMao);
        }

        return indiceMao;
    }
}
