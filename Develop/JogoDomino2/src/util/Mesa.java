package util;

public class Mesa {
    Lista mesa = new Lista();

    public void setPedraMesa(Pedras2 pedra){
        this.mesa.addFim(pedra);
        pedra.setStatus(false);
    }

    public void mostraMesa(){
        System.out.println("Mostrando a Mesa");
        this.mesa.showListFim();
    }
}
