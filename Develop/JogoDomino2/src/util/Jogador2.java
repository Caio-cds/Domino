package util;

public class Jogador2 {
    Lista mao = new Lista();

    public void setPedra(Pedras2 pedra){
        this.mao.addFim(pedra);
    }

    public Pedras2 getPedra(int indiceMao){
        // Assumindo que a lista já foi iniciada (não vazia)
        Node aux;
        aux = mao.getHead();
        // Chamo o próximo até alcançar o índice da mão desejado
        for (int i = 0; i <= indiceMao; i++){
            aux = aux.getNext();
        }
        return (Pedras2) aux.getValue();
    }

    public void mostraMao(){
        System.out.println("Mostrando a mão do jogador");
        
        // this.mao.showListFim();
        // Preciso alterar aqui o método showListFim
        // exclusivo para mostrar a mão

        Node head = mao.head;
        if (head.getNext() == null){
            System.out.println("Lista vazia...");
        }
        else{
            // POG INFINITA
            if (head.getNext().getValue() instanceof Pedras2) {
                Node aux = new Node<>();
                aux = head.getNext();
                do{
                    Pedras2 pedraAtual = (Pedras2) aux.getValue();
                    if (pedraAtual.getJogada() == false){
                        System.out.print("-[" + ((Pedras2)aux.getValue()).getLadoA() +
                        "|" + ((Pedras2)aux.getValue()).getLadoB() + "]-");
                        aux = aux.getNext();
                    }
                    else{
                        // Ao invés de ocultar a pedra, printarei
                        // um espaço vazio
                        System.out.print("-[  ]-");
                        aux = aux.getNext();
                    }
                }
                while(aux != null);
                System.out.println();   // Só p quebrar a linha no final
            }
        }

        System.out.println();   // Quebra de linha apenas
    }

    public Pedras2 getPedraMao(int indice){
        Node atual = new Node();
        atual = mao.getHead().getNext();
        for(int x = 0; x < indice; x++){
            atual = atual.getNext();
        }
        return (Pedras2)atual.getValue();
    }

    // Este método percorre a mao do jogador e
    // compara a cabeça e a cauda da mesa. 
    // Caso nenhuma pedra da mão coincida com cabeca
    // e cauda -> retorna false (jogador passa a vez)
    public boolean checaSePodeJogar(Pedras2 cabeca, Pedras2 cauda){
        int pedraCabeca = cabeca.getLadoA();
        System.out.println("debug: cabeça atual = " + pedraCabeca);
        int pedraCauda = cauda.getLadoB();
        System.out.println("debug: cauda atual = " + pedraCauda);

        // Recebendo primeiro nó da mão
        Node atual = mao.getHead().getNext();
        // Recebendo primeira pedra da mão
        Pedras2 pedraAtual = (Pedras2)atual.getValue();

        int index = 0;
        while (index < 7){
            // Jogador não pode jogar uma pedra duas vezes:
            if(pedraAtual.getJogada() == true){
                // Passando para a próxima pedra
                System.out.println("debug: pedra atual foi jogada= " + pedraAtual.getLadoA()+pedraAtual.getLadoB());
                if(index < 6){
                    atual = atual.getNext();
                    pedraAtual = (Pedras2) atual.getValue();
                }
                index = index + 1;
            }
            else{
                // Caso ache uma pedra ainda não jogada
                int ladoA = pedraAtual.getLadoA();
                int ladoB = pedraAtual.getLadoB();
                if(
                    ladoA == pedraCabeca || ladoA == pedraCauda ||
                    ladoB == pedraCabeca || ladoB == pedraCauda
                ){
                    System.out.println("Possível jogar!");
                    return true;
                    
                }
                else{
                    // Para não chamar o valor de um nó nulo
                    if (index < 6){
                        atual = atual.getNext();
                        pedraAtual = (Pedras2) atual.getValue();
                    }
                    index = index + 1;
                }
            }
            // System.out.println("debug: index = " + index);
        }

        System.out.println("xxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxx");
        System.out.println("Jogador não tem pedra compatível com a mesa");
        System.out.println("xxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxx");
        System.out.println();
        return false;
    }

    public boolean checaVitoria (){
        // Percorredores de lista
        Node atual = mao.getHead().getNext();
        Pedras2 pedraAtual = (Pedras2) atual.getValue();

        // Se ainda houverem pedras não jogadas...
        for (int i = 0; i < 6; i++){
            // Pedra atual foi jogada?
            if(pedraAtual.getJogada()== false){
                return false;
            }
            // Pula para a próxima pedra e repete
            else{
                atual = atual.getNext();
                pedraAtual = (Pedras2)atual.getValue();
            }
        }
        // Se sair do for, todas as pedras foram jogadas!
        return true;
    }
}
