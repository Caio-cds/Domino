package util;

import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.SwingConstants;

public class Tela extends JFrame {

    JLabel label = new JLabel();

    public Tela(){
        setTitle("Dominó de cria");
        setSize(1200, 200);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setVisible(true);
        this.label.setFont(label.getFont().deriveFont(30f));
    }

    public void setTela(String msg){
        this.label.setText(msg);
        label.setHorizontalAlignment(SwingConstants.CENTER);
        label.setSize(50, 20);
        add(label);
    }
}
