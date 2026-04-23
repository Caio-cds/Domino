package util;

public class Pedras2 {
    int ladoA;
    int ladoB;
    // Se já foi cavada
    boolean disponivel = true;
    // Se já foi posta na mesa
    boolean jogada = false;

    public void setPedra(int ladoA, int ladoB) {
        this.ladoA = ladoA;
        this.ladoB = ladoB;
        this.disponivel = true;
    }

    public int getLadoA() {
        return ladoA;
    }

    public int getLadoB() {
        return ladoB;
    }

    public boolean getStatus() {
        return disponivel;
    }

    public void setJogada(boolean status){
        this.jogada = status;
    }

    public boolean getJogada(){
        return jogada;
    }

    public void setStatus(boolean status) {
        this.disponivel = status;
    }
    
    public void swap(){
        int aux = this.ladoA;
        this.ladoA = this.ladoB;
        this.ladoB = aux;
    }
}
