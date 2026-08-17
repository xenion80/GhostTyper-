package src;
import javax.swing.JFrame;

import java.awt.*;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;

public class keypressDectector extends JFrame implements KeyListener {
    public keypressDectector() {
        this.setTitle("Key Press Detector");
        this.setSize(400, 200);
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        this.addKeyListener(this);
        this.setVisible(true);
    }
    private String shot="universfield-shotgun-blast-352038.wav";

    @Override
    public void keyTyped(KeyEvent e) {
        // TODO Auto-generated method stub
    }

    @Override
    public void keyPressed(KeyEvent e) {
        if(e.getKeyCode()==KeyEvent.VK_A||e.getKeyCode()==KeyEvent.VK_SPACE||e.getKeyCode()==KeyEvent.VK_ENTER){
        System.out.println("Key pressed: " + KeyEvent.getKeyText(e.getKeyCode()));
        AudioPlayer.playSound(shot);
        }
        else{
            System.out.println("OtherKey: "+KeyEvent.getKeyText(e.getKeyCode()));
            
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {
        if(e.getKeyCode()==KeyEvent.VK_A||e.getKeyCode()==KeyEvent.VK_SPACE||e.getKeyCode()==KeyEvent.VK_ENTER)
        System.out.println("Key released: " + KeyEvent.getKeyText(e.getKeyCode()));
        else{
            System.out.println("OtherKey: "+KeyEvent.getKeyText(e.getKeyCode()));
        }
    }

    public static void main(String[] args) {
        new keypressDectector();
        
    }

}
