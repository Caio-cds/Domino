package view;

// Gerencia desenho e posicionamento das peças jogadas na mesa.
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import util.Lista;
import util.Node;
import util.Pedras2;


public class GerenciadorMesa {

    private static class PecaDesenho {
        Pedras2 pedra;
        int x;
        int y;
        boolean vertical;
        boolean invertida;
        

        PecaDesenho(Pedras2 pedra, int x, int y, boolean vertical, boolean invertida) {
            this.pedra = pedra;
            this.x = x;
            this.y = y;
            this.vertical = vertical;
            this.invertida = invertida;
            
        }
    }

    public static void desenharMesa(Graphics2D g2d, Lista<Pedras2> lista, Image[] imgFaces,
                                    int larguraJanela, int alturaJanela) {
        Node<Pedras2> atual = lista.getHead().getNext();

        if (atual == null) {
            return;
        }

        int tam = 60;
        int larguraLinha = Math.max(300, Math.min(larguraJanela - 150, 1500));

        // Calcula as posicoes em coordenadas locais antes de centralizar o desenho no painel.
        List<PecaDesenho> pecas = calcularPecas(atual, tam, larguraLinha);
        Rectangle limites = calcularLimites(pecas, tam);

        int deslocamentoX = (larguraJanela - limites.width) / 2 - limites.x;
        int deslocamentoY = (alturaJanela - limites.height) / 2 - limites.y;

        for (PecaDesenho peca : pecas) {
            desenharPeca(
                    g2d,
                    imgFaces,
                    peca.pedra,
                    peca.x + deslocamentoX,
                    peca.y + deslocamentoY,
                    tam,
                    peca.vertical,
                    peca.invertida
            );
        }
    }

    private static List<PecaDesenho> calcularPecas(Node<Pedras2> inicio, int tam, int larguraLinha) {
        List<PecaDesenho> pecas = new ArrayList<>();
        Node<Pedras2> atual = inicio;

        int x = 0;
        int y = 0;
        int direcao = 1;
        int contagemLinha = 0;

        int gap = 4;
        int distanciaLinha = (tam * 2) + gap;

        // A trilha avanca em zigue-zague para caber mais pedras sem sair da area da mesa.
        while (atual != null) {
            Pedras2 pedra = atual.getValue();
            boolean bucha = pedra.getLadoA() == pedra.getLadoB();
            int larguraPeca = bucha ? tam : tam * 2;
            boolean curvaPorContagem = contagemLinha >= 7;

            if (direcao == 1 && (curvaPorContagem || x + larguraPeca > larguraLinha)) {
                pecas.add(new PecaDesenho(pedra, x, y, true, false));
                y += distanciaLinha;
                x += tam + 4;
                direcao = -1;
                contagemLinha = 0;
            } else if (direcao == -1 && (curvaPorContagem || x - larguraPeca < 0)) {
                x -= tam + gap;
                pecas.add(new PecaDesenho(pedra, x, y, true, false));
                y += distanciaLinha;
                x -= tam / 64;
                direcao = 1;
                contagemLinha = 0; 
            } else {
                int posY;
                boolean primeiraDaLinha = contagemLinha == 0;
                if (bucha) {
                    posY = primeiraDaLinha ? y : y - tam / 2;
                } else {
                    posY = y;
                }
                if (direcao == 1) {
                    pecas.add(new PecaDesenho(pedra, x, posY, bucha, false));
                    x += larguraPeca + gap;
                } else {
                    x -= larguraPeca + gap;
                    pecas.add(new PecaDesenho(pedra, x, posY, bucha, true));
                }

                contagemLinha++;
            }

            atual = atual.getNext();
        }

        return pecas;
    }

    private static Rectangle calcularLimites(List<PecaDesenho> pecas, int tam) {
        int minX = Integer.MAX_VALUE;
        int minY = Integer.MAX_VALUE;
        int maxX = Integer.MIN_VALUE;
        int maxY = Integer.MIN_VALUE;

        for (PecaDesenho peca : pecas) {
            // Buchas e viradas de linha ocupam a orientacao vertical; as demais ficam horizontais.
            int largura = peca.vertical ? tam : tam * 2;
            int altura = peca.vertical ? tam * 2 : tam;

            minX = Math.min(minX, peca.x);
            minY = Math.min(minY, peca.y);
            maxX = Math.max(maxX, peca.x + largura);
            maxY = Math.max(maxY, peca.y + altura);
        }

        return new Rectangle(minX, minY, maxX - minX, maxY - minY);
    }

    private static void desenharPeca(Graphics2D g2d, Image[] imgFaces, Pedras2 pedra,
                                     int x, int y, int tam, boolean vertical, boolean invertida) {
        int ladoA = invertida ? pedra.getLadoB() : pedra.getLadoA();
        int ladoB = invertida ? pedra.getLadoA() : pedra.getLadoB();

        if (vertical) {
            g2d.drawImage(imgFaces[ladoA], x, y, tam, tam, null);
            g2d.drawImage(imgFaces[ladoB], x, y + tam, tam, tam, null);
        } else {
            g2d.drawImage(imgFaces[ladoA], x, y, tam, tam, null);
            g2d.drawImage(imgFaces[ladoB], x + tam, y, tam, tam, null);
        }
    }
}
