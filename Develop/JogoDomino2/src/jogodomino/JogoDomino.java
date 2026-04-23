package jogodomino;

import util.Pedras2;
import util.Tela;
import util.Cava;
import util.Jogador2;
import util.Lista;
import java.util.Scanner;
import java.util.Random;

public class JogoDomino {

    public static void main(String[] args) {
        // Limpando o terminal
        System.out.print("\033[H\033[2J");
        System.out.flush();
        
        // Testando tela
        Tela tela = new Tela();

        // Entrada de dados
        Scanner input = new Scanner(System.in);

        // Função de randomizar
        Random rdm = new Random();

        // Definindo a quantidade de jogadores
        int qtdJogadores = qtdJogadores();

        // Criando o dominó
        Cava domino = new Cava();
        domino.criarDomino();

        // Criando os jogadores
        int aux = 0; 
        Jogador2[] jogadores = new Jogador2[qtdJogadores];  // Lista circular dps*
        while (aux < qtdJogadores){
            Jogador2 jogador = new Jogador2();
            jogadores[aux] = jogador;
            aux++;
        }

        // Embaralhando as peças
        // A ideia é randomizar o índice do objeto pedra
        // e associar a pedra a cada jogador (7 pedras cada)
        for (int j = 0; j < qtdJogadores; j++){
            for (int i = 0; i < 7; i++){
                int indiceDaPeca;
                // Enquanto a disponibilidade da peça for falsa...
                do{
                    // randomizando um índice (sem pedras repetidas)!
                    indiceDaPeca = rdm.nextInt(28);

                }while(domino.getDomino()[indiceDaPeca].getStatus() == false);
                // Adicionando pedras à mão do jogador!!!
                jogadores[j].setPedra(domino.getDomino()[indiceDaPeca]);
                // Como a pedra foi coletada, tornando-a indisponível
                domino.getDomino()[indiceDaPeca].setStatus(false);
            }
        }
        
        Lista mesa = new Lista();
        
        int vezDoJogador = 0; //Jogador 0 (1 / primeiro) começa
        int continuar = 1;
        int lado;

        // Não tá elegante mas é só pra ajudar a debuggar
        for (int i = 0; i < qtdJogadores; i++){
            System.out.println("Mão do jogador " + (i+1));
            jogadores[i].mostraMao();
        }

        while(continuar == 1){
            // // Jogador deve escolher (scanner)
            // System.out.println("=~=~=~=~=~=~=~=~=~=~=~=~=~=~=~=~=~=~=~");
            // System.out.println("Vez do Jogador " + (vezDoJogador+1));
            // System.out.println("Escolha a pedra a ser jogada (pelo índice):");
            // int indiceMao = input.nextInt();
            
            // // Associando a pedra escolhida da mão do jogador a p!
            // Pedras2 pedraDaMao;
            // pedraDaMao = jogadores[vezDoJogador].getPedraMao(indiceMao);
            // // Testando se a pedra já foi usada
            // while(pedraDaMao.getJogada() == true){
            //     System.out.println("A pedra selecionada já foi jogada!");
            //     System.out.println("Selecione uma nova pedra (pelo índice):");
            //     indiceMao = input.nextInt();
            //     pedraDaMao = jogadores[vezDoJogador].getPedraMao(indiceMao);
            // }

            // Testando se a mesa está vazia
            if(mesa.head.getNext() == null){
                System.out.println("=~=~=~=~=~=~=~=~=~=~=~=~=~=~=~=~=~=~=~");
                System.out.println("          Iniciando o jogo");
                System.out.println("=~=~=~=~=~=~=~=~=~=~=~=~=~=~=~=~=~=~=~");
                
                int indiceMao = entradaJogador(vezDoJogador, jogadores);
                Pedras2 pedraDaMao;
                pedraDaMao = jogadores[vezDoJogador].getPedraMao(indiceMao);

                // Se a mesa estiver vazia não faz sentido pedir
                // o lado da mesa pro jogador
                mesa.addFim(pedraDaMao);
                pedraDaMao.setJogada(true);
                // Pog para atualizar o label de tela
                tela.setTela("");
            }
            else{   //Caso o jogo haja iniciado...
                // Comparar pedra com mesa.head e mesa.tail
                Pedras2 pedraCabeca = (Pedras2)mesa.head.getNext().getValue();
                Pedras2 pedraCauda = (Pedras2)mesa.tail.getValue();
                
                // Conferindo se o jogador atual pode jogar na mesa
                if (jogadores[vezDoJogador].checaSePodeJogar(pedraCabeca, pedraCauda) == false){
                    // Pulando a vez
                    System.out.println("Jogador "+(vezDoJogador+1)+" passou a vez!");
                }
                else{

                    int indiceMao = entradaJogador(vezDoJogador, jogadores);
                    Pedras2 pedraDaMao;
                    pedraDaMao = jogadores[vezDoJogador].getPedraMao(indiceMao);

                    // Conferindo se a pedra escolhida pode ser jogada
                    while(pedraDaMao.getLadoA() != pedraCabeca.getLadoA() & 
                        pedraDaMao.getLadoB() != pedraCabeca.getLadoA() &
                        pedraDaMao.getLadoA() != pedraCauda.getLadoB() &
                        pedraDaMao.getLadoB() != pedraCauda.getLadoB()){
                    
                        System.out.println("Pedra Cabeça: " + pedraCabeca.getLadoA() +
                        ", Pedra Cauda: " + pedraCauda.getLadoB());
                        
                        System.out.println("Pedra não cola com a mesa!");
                        System.out.println("Selecione uma nova pedra...");
                        System.out.println("Escolha a pedra a ser jogada (pelo índice):");
                        indiceMao = input.nextInt();
                                
                        pedraDaMao = jogadores[vezDoJogador].getPedraMao(indiceMao);
                    }

                    // Jogando a pedra escolhida na mesa
                    if ((pedraDaMao.getLadoB() == pedraCabeca.getLadoA()
                        & pedraDaMao.getLadoA() == pedraCauda.getLadoB()) ||
                        (pedraDaMao.getLadoA() == pedraCabeca.getLadoA()
                        & pedraDaMao.getLadoB() == pedraCauda.getLadoB())){

                        // Se a pedra cola em ambos os lados da mesa...    
                            System.out.println("Posição da pedra (0)esquerda / (1)direita:");
                            lado = input.nextInt();

                            // Implementar lógica de virar o lado da pedra
                            if (lado == 0){
                                // Swapar!!!!
                                if(pedraDaMao.getLadoB() != pedraCabeca.getLadoA()){
                                    pedraDaMao.swap();
                                }
                                mesa.addInicio(pedraDaMao);
                                pedraDaMao.setJogada(true);
                            }

                            if (lado == 1){
                                if (pedraDaMao.getLadoA() != pedraCauda.getLadoB()){
                                    pedraDaMao.swap();
                                }
                                mesa.addFim(pedraDaMao);
                                pedraDaMao.setJogada(true);
                            } 
                    }
                    else{   //Caso a pedra só cole de um lado!
                        if(pedraDaMao.getLadoB() == pedraCabeca.getLadoA()){
                        // Se pedra compatível com cabeça
                        mesa.addInicio(pedraDaMao);
                        pedraDaMao.setJogada(true);
                        }
                        else if (pedraDaMao.getLadoA() == pedraCabeca.getLadoA()){
                            // Swap
                                pedraDaMao.swap();
                                mesa.addInicio(pedraDaMao);
                                pedraDaMao.setJogada(true);
                        }
                        else if(pedraDaMao.getLadoA() == pedraCauda.getLadoB()){
                            // Se pedra compatível com cauda
                            mesa.addFim(pedraDaMao);
                            pedraDaMao.setJogada(true);
                        }
                        else if(pedraDaMao.getLadoB() == pedraCauda.getLadoB()){
                            // Swap
                                pedraDaMao.swap();
                                mesa.addFim(pedraDaMao);
                                pedraDaMao.setJogada(true);
                        }
                    }
                } 
            }
        
        System.out.println("Fim da jogada!");
        tela.setTela(mesa.mostraMesa());

        if(jogadores[vezDoJogador].checaVitoria() == true){
            System.out.println("Jogador " + (vezDoJogador+1) + "venceu!!!");
            System.out.println("GAMEOVER");
            break;
        }
        else{
            if(vezDoJogador+1 < qtdJogadores){
                vezDoJogador++;
            }
            else{
                vezDoJogador = 0;
                // Podia ser a lista circular*
            }

            System.out.println("Deseja continuar? (0 = não, 1 = sim)");
            continuar = input.nextInt();

            System.out.println("Mão do jogador " + (vezDoJogador+1));
            jogadores[vezDoJogador].mostraMao();
        }
    }
    }

    static int qtdJogadores(){
        int valido = 0;
        int qtdJogadores;
        Scanner input = new Scanner(System.in);
        do{
            System.out.println("Informe a quantidade de jogadores: ");
            qtdJogadores = input.nextInt();
            
            if(qtdJogadores != 2 & qtdJogadores != 3 & qtdJogadores != 4){
                System.out.println("Quantidade informada inválida!!!\n");
            }
            else{
                valido = 1;
            }
        } while(valido == 0);
        return qtdJogadores;
    }

    static int entradaJogador(int vezDoJogador, Jogador2[] jogadores){
        Scanner input = new Scanner(System.in);
        System.out.println("=~=~=~=~=~=~=~=~=~=~=~=~=~=~=~=~=~=~=~");
        System.out.println("Vez do Jogador " + (vezDoJogador+1));
        System.out.println("Escolha a pedra a ser jogada (pelo índice):");
        int indiceMao = input.nextInt();
        
        // Associando a pedra escolhida da mão do jogador a p!
        Pedras2 pedraDaMao;
        pedraDaMao = jogadores[vezDoJogador].getPedraMao(indiceMao);
        // Testando se a pedra já foi usada
        while(pedraDaMao.getJogada() == true){
            System.out.println("A pedra selecionada já foi jogada!");
            System.out.println("Selecione uma nova pedra (pelo índice):");
            indiceMao = input.nextInt();
            pedraDaMao = jogadores[vezDoJogador].getPedraMao(indiceMao);
        }
        return indiceMao;
    }
}