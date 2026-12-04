/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */


import java.awt.*;
import javax.swing.*;

/**
 *
 * @author Windows
 */
public class MiniTabuleiroRegras extends JPanel {
    private final int CASA = 40; // 8 x 40 = 320px
    private String pecaAtual = "♙";

    public MiniTabuleiroRegras() {
        Dimension dim = new Dimension(CASA * 8, CASA * 8);
        setPreferredSize(dim);
        setMinimumSize(dim);
        setMaximumSize(dim);
        setBorder(BorderFactory.createLineBorder(Color.DARK_GRAY, 2));
    }

    public void mostrarPeca(String peca) {
        this.pecaAtual = peca;
        repaint();
    }
    
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int lOrigem = 4, cOrigem = 3; // Posição central da peça de exemplo

        for (int l = 0; l < 8; l++) {
            for (int c = 0; c < 8; c++) {
                int x = c * CASA;
                int y = l * CASA;

                // Cor base da casa
                if ((l + c) % 2 == 0) {
                    g2.setColor(new Color(240, 217, 181));
                } else {
                    g2.setColor(new Color(181, 136, 99));
                }
                g2.fillRect(x, y, CASA, CASA);
                
                // Destaca movimentos válidos (Verde) e capturas especiais (Vermelho)
                int tipoCasa = verificarDestaque(l, c, lOrigem, cOrigem);
                if (tipoCasa == 1) { // Movimento normal
                    g2.setColor(new Color(46, 204, 113, 160));
                    g2.fillRect(x, y, CASA, CASA);
                } else if (tipoCasa == 2) { // Captura diagonal do Peão
                    g2.setColor(new Color(231, 76, 60, 160));
                    g2.fillRect(x, y, CASA, CASA);
                }

                // Desenha a peça no centro
                if (l == lOrigem && c == cOrigem) {
                    g2.setColor(Color.BLACK);
                    g2.setFont(new Font("Segoe UI Symbol", Font.PLAIN, 30));
                    g2.drawString(pecaAtual, x + 5, y + 31);
                }
            }
        }
    }
    
    // Retorna: 0 = nada, 1 = movimento válido, 2 = captura especial
    private int verificarDestaque(int l, int c, int lo, int co) {
        if (l == lo && c == co) return 0;
        int dL = Math.abs(l - lo);
        int dC = Math.abs(c - co);

        switch (pecaAtual) {
            case "\u2659": // Peão
                if (c == co && (l == lo - 1 || l == lo - 2)) return 1; // Anda para frente
                if (l == lo - 1 && dC == 1) return 2; // Captura na diagonal
                break;
            case "\u2656": // Torre
                if (l == lo || c == co) return 1;
                break;
            case "\u2658": // Cavalo
                if ((dL == 2 && dC == 1) || (dL == 1 && dC == 2)) return 1;
                break;
            case "\u2657": // Bispo
                if (dL == dC) return 1;
                break;
            case "\u2655": // Rainha
                if (l == lo || c == co || dL == dC) return 1;
                break;
            case "\u2654": // Rei
                if (dL <= 1 && dC <= 1) return 1;
                break;
        }
        return 0;
    }

}
