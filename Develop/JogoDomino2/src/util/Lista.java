package util;

public class Lista<T>{
    // Dar um jeito de não deixar public
    public Node<T> head = new Node();
    public Node<T> tail = new Node();
    
    public Node<T> getHead(){
        return head;
    }
    public Node<T> getTail(){
        return tail;
    }

    public void addFim(T valor){
        // Checando se a lista está vazia
        if (head.getNext() == null){
            // Primeiro elemento agora está em cauda
            // Prox elemento é nulo
            tail.setValue(valor);
            tail.setNext(null);
            // Prox cabeça aponta para cauda
            head.setNext(tail);
        }
        
        else{
            //Caso já exista elementos na lista
            Node<T> atual = new Node<>();
            atual.setValue(valor);
            atual.setNext(null);
            tail.setNext(atual);
            tail = atual;
        }
    }
    
    public void addInicio(T valor){
        // Checando se a lista está vazia
        if (head.getNext() == null){
            // Atribuindo o primeiro valor em cauda
            tail.setValue(valor);
            // Cauda é o último da lista
            tail.setNext(null);
            // Prox cabeça aponta para cauda
            head.setNext(tail);
        }
        
        else{
            Node<T> atual = new Node<>();
            atual.setValue(valor);
            // guardando o antigo próximo de cabeça
            Node<T> antigoProx = new Node<>();
            antigoProx = head.getNext();
            // tornando atual o prox elem. de cabeça
            head.setNext(atual);
            // tornando prox atual antigo prox cabeça
            atual.setNext(antigoProx);
        }
    }
    
    public void showListFim (){
        if (head.getNext() == null){
            System.out.println("Lista vazia...");
        }
        else{
            // POG INFINITA
            if (head.getNext().getValue() instanceof Pedras2) {
                Node<T> aux = new Node<>();
                aux = head.getNext();
                do{
                    System.out.print("-[" + ((Pedras2)aux.getValue()).getLadoA() + "|" + ((Pedras2)aux.getValue()).getLadoB() + "]-");
                    aux = aux.getNext();
                }
                while(aux != null);
                System.out.println();   // Só p quebrar a linha no final
            }
            else{
                System.out.println("Imprimindo a Lista");
                // Criando um auxiliar para percorrer a lista
                // funciona tipo o index de um laço
                Node<T> aux = new Node<>();
                aux = head.getNext();
                do{
                    // ao invés de setar na variável auxiliar
                    // o que mudaria a construção da lista
                    // fazer com que aux somente aponte para
                    // os elementos.
                    System.out.println(aux.getValue());
                    aux = aux.getNext();
                }
                while(aux != null);
            }
        }
    }
    public String mostraMesa(){
        // String a ser mostrada na tela
        String mensagem = "";
        Node headAux = this.head;
        if (headAux.getNext() == null){
            System.out.println("Lista vazia...");
        }
        else{
            // POG INFINITA
            if (headAux.getNext().getValue() instanceof Pedras2) {
                Node aux = new Node<>();
                aux = headAux.getNext();
                Pedras2 pedraAtual;
                do{
                    pedraAtual = (Pedras2) aux.getValue();
                    mensagem += ("-[" + ((Pedras2)aux.getValue()).getLadoA() +
                    "|" + ((Pedras2)aux.getValue()).getLadoB() + "]-");
                    aux = aux.getNext();
                }
                while(aux != null);
                System.out.println();   // Só p quebrar a linha no final
            }
        }
        return mensagem;
    }
    
}