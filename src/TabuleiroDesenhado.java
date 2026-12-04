
import java.awt.*;
import java.awt.event.*;
import javax.swing.*;

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author Windows
 */
public class TabuleiroDesenhado extends JPanel {
    
    private final int TAMANHO_CASA = 70;
    private final int MARGEM = 25;
    private boolean vezDasBrancas = true;
    
//    controle de seleção e arrasto
    private int linhaSelecionada = -1, colunaSelecionada = -1;
    private boolean arrastando = false;
    private int mouseX = 0, mouseY = 0;
    
    private PainelTabuleiro painelPai;
    
    private Color corCasaClara = new Color(240, 217, 181);  // Padrão Marrom claro
    private Color corCasaEscura = new Color(181, 136, 99);  // Padrão Marrom escuro
    
    private boolean jogoEncerrado = false;

    
    private String[][] pecas = {
        {"\u265C", "\u265E", "\u265D", "\u265B", "\u265A", "\u265D", "\u265E", "\u265C"},
        {"\u265F", "\u265F", "\u265F", "\u265F", "\u265F", "\u265F", "\u265F", "\u265F"},
        {"", "", "", "", "", "", "", ""},
        {"", "", "", "", "", "", "", ""},
        {"", "", "", "", "", "", "", ""},
        {"", "", "", "", "", "", "", ""},
        {"\u2659", "\u2659", "\u2659", "\u2659", "\u2659", "\u2659", "\u2659", "\u2659"},
        {"\u2656", "\u2658", "\u2657", "\u2655", "\u2654", "\u2657", "\u2656", "\u2658"}
    };

    public TabuleiroDesenhado(PainelTabuleiro painelPai) {
        this.painelPai = painelPai;
        
        int tamanhoTotal = (TAMANHO_CASA * 8) + (MARGEM * 2);
        java.awt.Dimension dimensao = new java.awt.Dimension(tamanhoTotal, tamanhoTotal);
        
        setPreferredSize(dimensao);
        setMinimumSize(dimensao);
        setMaximumSize(dimensao);
        
        setBackground(new Color(45, 45, 45));
        
        MouseAdapter mouseHandler = new MouseAdapter(){
            @Override
            public void mousePressed(MouseEvent e) {
                if (jogoEncerrado) return;

                int colunaVisual = (e.getX() - MARGEM) / TAMANHO_CASA;
                int linhaVisual = (e.getY() - MARGEM) / TAMANHO_CASA;
                if(!dentroDoTabuleiro(linhaVisual, colunaVisual)) return;
                
                
                int linhaReal = linhaVisual;
                int colunaReal = colunaVisual;

//                verifica se ja tem peça selecionada e se clicou em outra casa para mover
                if(linhaSelecionada != -1 && (linhaSelecionada != linhaReal || colunaSelecionada != colunaReal)) {
//                    Se clicou em outra peça da mesma cor, apenas troca a seleção
                    if(pecaEhDaVez(pecas[linhaReal][colunaReal])) {
                        linhaSelecionada = linhaReal;
                        colunaSelecionada = colunaReal;
                        arrastando = true;
                        mouseX = e.getX();
                        mouseY = e.getY();
                    } else {
                        if(movimentoValido(linhaSelecionada, colunaSelecionada,linhaReal,colunaReal)) {
                            executarMovimento(linhaSelecionada, colunaSelecionada, linhaReal, colunaReal);
                        }
                        linhaSelecionada = -1;
                        colunaSelecionada = -1;
                    }
                } else if(pecaEhDaVez(pecas[linhaReal][colunaReal])) {
//                    senão, seleciona a peça se ela pertecenter ao jogador da vez
                    linhaSelecionada = linhaReal;
                    colunaSelecionada = colunaReal;
                    arrastando = true;
                    mouseX = e.getX();
                    mouseY = e.getY();
                }
                repaint();
            }
            
            @Override
            public void mouseDragged(MouseEvent e) {
                if(arrastando) {
                    mouseX = e.getX();
                    mouseY = e.getY();
                    repaint(); // Atualiza a peça seguindo o cursor.
                }
            }
            
            @Override
            public void mouseReleased(MouseEvent e) {
                if(arrastando) {
                    arrastando = false;
                    int colunaVisual = (e.getX() - MARGEM) / TAMANHO_CASA;
                    int linhaVisual = (e.getY() - MARGEM) / TAMANHO_CASA;
                    
                    if(dentroDoTabuleiro(linhaVisual, colunaVisual)) {
                        int linhaReal = linhaVisual;
                        int colunaReal = colunaVisual;
                        
//                        Se soltou em uma casa diferente da origem, efetiva o movimento
                        if(linhaReal != linhaSelecionada || colunaReal != colunaSelecionada) {
                            if(!pecaEhDaVez(pecas[linhaReal][colunaReal])) {
                                if(movimentoValido(linhaSelecionada, colunaSelecionada, linhaReal, colunaReal)) {
                                    executarMovimento(linhaSelecionada, colunaSelecionada, linhaReal, colunaReal);
                                    linhaSelecionada = -1;
                                    colunaSelecionada = -1;
                                }
                            }
                        }
                    }
                    repaint();
                }
            }
        };
        
        addMouseListener(mouseHandler);
        addMouseMotionListener(mouseHandler);
    }
    
    private boolean dentroDoTabuleiro(int linha, int coluna) {
        return linha >= 0 && linha < 8 && coluna >= 0 && coluna < 8;
    }
    
//    verifica se a peça pertence ao jogador do turno atual
    private boolean pecaEhDaVez(String peca) {
        if(peca.isEmpty()) return false;
        boolean ehBranca = "\u2656\u2658\u2657\u2655\u2654\u2657\u2656\u2658\u2659".contains(peca);
        return vezDasBrancas == ehBranca;
    }
    
    private void executarMovimento(int linhaOriginal, int colunaOriginal, int linhaDestino, int colunaDestino) {
        String pecaMovida = pecas[linhaOriginal][colunaOriginal];
        String pecaCapturada = pecas[linhaDestino][colunaDestino];
        
//        Move a peça na matriz
        pecas[linhaDestino][colunaDestino] = pecaMovida;
        pecas[linhaOriginal][colunaOriginal] = "";
        
//        Formata o texto do movimento
        String colunas = "ABCDEFGH";
        String origemTxt = "" + colunas.charAt(colunaOriginal) + (8 - linhaOriginal);
        String destinoTxt = "" + colunas.charAt(colunaDestino) + (8 - linhaDestino);
        String jogador = vezDasBrancas ? "Brancas" : "Pretas";
        
//        Troca o turno e gira o tabuleiro
        vezDasBrancas = !vezDasBrancas;
        
//        atualiza os textos na tela principal do jogo
        if(painelPai != null) {
            painelPai.atualizarStatusJogo(jogador + ": " + pecaMovida + " " + origemTxt + " -> " + destinoTxt, vezDasBrancas, pecaCapturada);
        }
        
        // Verifica Promoção de Peão
        if (pecaMovida.equals("\u265F") && linhaDestino == 0) {
            pecas[linhaDestino][colunaDestino] = escolherPromocao(true);
        } else if (pecaMovida.equals("\u2659") && linhaDestino == 7) {
            pecas[linhaDestino][colunaDestino] = escolherPromocao(false);
        }
        
        // Verifica a situação do jogador que acabou de receber a vez
        boolean emXeque = estaEmXeque(vezDasBrancas);
        boolean temJogadas = temMovimentosLegais(vezDasBrancas);

        if (!temJogadas) {
            jogoEncerrado = true;
            repaint();
            if (emXeque) {
                // XEQUE-MATE! Quem acabou de jogar venceu
                boolean brancasVenceram = !vezDasBrancas;
                if (painelPai != null) {
                    painelPai.encerrarPartida("XEQUE-MATE!", brancasVenceram);
                }
            } else {
                // REI AFOGADO (Empate - não está em xeque, mas não pode mexer nada)
                if (painelPai != null) {
                    painelPai.encerrarPartidaEmpate("EMPATE POR REI AFOGADO!");
                }
            }
        } else if (emXeque) {
            // Apenas Xeque (jogo continua, mas avisa o jogador)
            if (painelPai != null) {
                painelPai.avisarXeque();
            }
        }

    }
    
    private String escolherPromocao(boolean branca) {
        String[] opcoes = branca
                ? new String[]{"\u2655 Rainha", "\u2656 Torre", "\u2657 Bispo", "\u2658 Cavalo"}
                : new String[]{"\u265B Rainha", "\u265C Torre", "\u265D Bispo", "\u265E Cavalo"};

        int escolha = JOptionPane.showOptionDialog(
                this,
                "Seu peão chegou ao final! Escolha uma peça para promoção:",
                "Promoção de Peão",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.QUESTION_MESSAGE,
                null,
                opcoes,
                opcoes[0]
        );

        // Retorna apenas o símbolo da peça escolhida (padrão: Rainha)
        if (escolha == 1) {
            return branca ? "\u2656" : "\u265C";
        }
        if (escolha == 2) {
            return branca ? "\u2657" : "\u265D";
        }
        if (escolha == 3) {
            return branca ? "\u2658" : "\u265E";
        }
        return branca ? "\u2655" : "\u265B";
    }

    
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
//        Coordenadas nas bordas
        g2.setColor(Color.WHITE);
        g2.setFont(new Font("Segoe UI", Font.BOLD, 14));
        String colunas = "ABCDEFGH";
        
        for(int i = 0; i < 8; i++) {
            int indice = i;
            String letra = String.valueOf(colunas.charAt(indice));
            String numero = String.valueOf(8 - indice);
            
            int pos = MARGEM + (i * TAMANHO_CASA) + (TAMANHO_CASA / 2) - 5;
            g2.drawString(letra, pos, 18);
            g2.drawString(letra, pos, MARGEM + (8 * TAMANHO_CASA) + 18);
            g2.drawString(numero, 8, pos + 5);
            g2.drawString(numero, MARGEM + (8 * TAMANHO_CASA) + 8, pos + 5);
        }
        
//        Casas e peças paradas
        g2.setFont(new Font("Segoe UI Symbol", Font.PLAIN, 55));
        
        for(int linhaVisual = 0; linhaVisual < 8; linhaVisual++) {
            for(int colunaVisual = 0; colunaVisual < 8; colunaVisual++) {
                int x = MARGEM + (colunaVisual * TAMANHO_CASA);
                int y = MARGEM + (linhaVisual * TAMANHO_CASA);
                
                int linhaReal = linhaVisual;
                int colunaReal = colunaVisual;
                
//                Cor da casa (destca em verde se estiver selecionada
                if (pecas[linhaReal][colunaReal].equals(vezDasBrancas ? "\u2654" : "\u265A") && estaEmXeque(vezDasBrancas)) {
                    g2.setColor(new Color(231, 76, 60)); // <-- ENTRA AQUI! Pinta a casa do Rei em vermelho se estiver em Xeque
                }
                else if(linhaReal == linhaSelecionada && colunaReal == colunaSelecionada) {
                    g2.setColor(new Color(246, 246, 105));
                } else if((linhaVisual + colunaVisual) % 2 == 0) {
                    g2.setColor(corCasaClara);
                } else {
                    g2.setColor(corCasaEscura);
                }
                
                g2.fillRect(x, y, TAMANHO_CASA, TAMANHO_CASA);
                
                if (linhaSelecionada != -1 && movimentoValido(linhaSelecionada, colunaSelecionada, linhaReal, colunaReal)) {
                   if (pecas[linhaReal][colunaReal].isEmpty()) {
                       // Bolinha verde semitransparente para casa livre
                       g2.setColor(new Color(46, 204, 113, 150));
                       g2.fillOval(x + 20, y + 20, 20, 20);
                   } else {
                       // Aro vermelho para peça inimiga que pode ser capturada
                       g2.setColor(new Color(231, 76, 60, 180));
                       g2.setStroke(new BasicStroke(3));
                       g2.drawOval(x + 6, y + 6, TAMANHO_CASA - 12, TAMANHO_CASA - 12);
                   }
                }
                
//                Desenba a peça (exceto se ela estuver sendo arrastada no momento)
                String peca = pecas[linhaReal][colunaReal];
                boolean estaSendoArrastada = arrastando && (linhaReal == linhaSelecionada && colunaReal == colunaSelecionada);
               
                if(!peca.isEmpty() && !estaSendoArrastada) {
                    g2.setColor(Color.BLACK);
                    g2.drawString(peca, x + 8, y + 55);
                }
            }
        }
        
//        Desenha a peça sendo arrastada por cima de tudo, seguindo o mouse
        if(arrastando && linhaSelecionada != -1) {
            String pecaArrastada = pecas[linhaSelecionada][colunaSelecionada];
            g2.setColor(Color.BLACK);
            g2.drawString(pecaArrastada, mouseX - 22, mouseY + 15);
        }
    }
    
    public void reiniciarTabuleiro() {
        // Recoloca todas as peças nas posições originais
        this.pecas = new String[][] {
            {"\u265C", "\u265E", "\u265D", "\u265B", "\u265A", "\u265D", "\u265E", "\u265C"},
            {"\u265F", "\u265F", "\u265F", "\u265F", "\u265F", "\u265F", "\u265F", "\u265F"},
            {"", "", "", "", "", "", "", ""},
            {"", "", "", "", "", "", "", ""},
            {"", "", "", "", "", "", "", ""},
            {"", "", "", "", "", "", "", ""},
            {"\u2659", "\u2659", "\u2659", "\u2659", "\u2659", "\u2659", "\u2659", "\u2659"},
            {"\u2656", "\u2658", "\u2657", "\u2655", "\u2654", "\u2657", "\u2656", "\u2658"}
        };
        
        // Reseta os controles de turno e seleção
        this.vezDasBrancas = true;
        this.linhaSelecionada = -1;
        this.colunaSelecionada = -1;
        this.arrastando = false;
        
        this.jogoEncerrado = false;
        
        repaint(); // Redesenha o tabuleiro zerado
    }
    
    // Carrega qualquer configuração de tabuleiro (usado nos Desafios)
    public void carregarTabuleiroPersonalizado(String[][] matrizDesafio, boolean comecamBrancas) {
        // Faz uma cópia limpa da matriz para não alterar o modelo original se reiniciar
        for (int i = 0; i < 8; i++) {
            for (int j = 0; j < 8; j++) {
                this.pecas[i][j] = matrizDesafio[i][j];
            }
        }

        this.vezDasBrancas = comecamBrancas;
        this.linhaSelecionada = -1;
        this.colunaSelecionada = -1;
        this.arrastando = false;
        
        this.jogoEncerrado = false;

        repaint(); // Desenha o desafio na tela
    }
    
    public void aplicarTemaCores(String tema) {
        if (tema.contains("Esverdeado")) {
            corCasaClara = new Color(238, 238, 210);
            corCasaEscura = new Color(118, 150, 86);
        } else if (tema.contains("Azulado")) {
            corCasaClara = new Color(222, 227, 230);
            corCasaEscura = new Color(140, 162, 173);
        } else { // Clássico (Marrom)
            corCasaClara = new Color(240, 217, 181);
            corCasaEscura = new Color(181, 136, 99);
        }
        repaint(); // Atualiza a cor do tabuleiro na hora
    }

    // 1. VALIDADOR OFICIAL: Verifica a geometria E garante que o próprio Rei não fique em Xeque
    private boolean movimentoValido(int lo, int co, int ld, int cd) {
        if (!movimentoGeometricoValido(lo, co, ld, cd, vezDasBrancas)) {
            return false;
        }

        // Simula a jogada temporariamente na matriz
        String pecaOrigem = pecas[lo][co];
        String pecaDestino = pecas[ld][cd];
        pecas[ld][cd] = pecaOrigem;
        pecas[lo][co] = "";

        // Verifica se o Rei do jogador atual ficou sob ataque após essa jogada
        boolean reiFicouEmXeque = estaEmXeque(vezDasBrancas);

        // Desfaz a simulação imediatamente
        pecas[lo][co] = pecaOrigem;
        pecas[ld][cd] = pecaDestino;

        // Só permite o movimento se o Rei estiver seguro
        return !reiFicouEmXeque;
    }

    // 2. VALIDADOR GEOMÉTRICO: Apenas regras de movimento de cada peça
    private boolean movimentoGeometricoValido(int lo, int co, int ld, int cd, boolean turnoBrancas) {
        if (lo == ld && co == cd) return false;

        String peca = pecas[lo][co];
        String destino = pecas[ld][cd];

        // Não pode capturar peça da própria cor
        if (!destino.isEmpty()) {
            boolean destinoEhBranca = "\u2659\u2658\u2657\u2656\u2655\u2657".contains(destino);
            if (turnoBrancas == destinoEhBranca) return false;
        }

        int dL = ld - lo;
        int dC = cd - co;
        int absL = Math.abs(dL);
        int absC = Math.abs(dC);

        switch (peca) {
            case "\u2659": // Peão Branco
                if (dC == 0 && dL == -1 && destino.isEmpty()) return true;
                if (lo == 6 && dC == 0 && dL == -2 && destino.isEmpty() && pecas[5][co].isEmpty()) return true;
                if (dL == -1 && absC == 1 && !destino.isEmpty()) return true;
                return false;

            case "\u265F": // Peão Preto
                if (dC == 0 && dL == 1 && destino.isEmpty()) return true;
                if (lo == 1 && dC == 0 && dL == 2 && destino.isEmpty() && pecas[2][co].isEmpty()) return true;
                if (dL == 1 && absC == 1 && !destino.isEmpty()) return true;
                return false;

            case "\u2656": case "\u265C":
                return (lo == ld || co == cd) && caminhoLivre(lo, co, ld, cd);

            case "\u2658": case "\u265E":
                return (absL == 2 && absC == 1) || (absL == 1 && absC == 2);

            case "\u2657": case "\u265D":
                return (absL == absC) && caminhoLivre(lo, co, ld, cd);

            case "\u2655": case "\u265B":
                return (lo == ld || co == cd || absL == absC) && caminhoLivre(lo, co, ld, cd);

            case "\u2654": case "\u265A":
                return absL <= 1 && absC <= 1;
        }
        return false;
    }

    // 3. VERIFICA SE O REI DA COR INFORMADA ESTÁ EM XEQUE
    public boolean estaEmXeque(boolean reiBranco) {
        String simboloRei = reiBranco ? "\u2654" : "\u265A";
        int linRei = -1, colRei = -1;

        // Encontra onde está o Rei no tabuleiro
        for (int l = 0; l < 8; l++) {
            for (int c = 0; c < 8; c++) {
                if (pecas[l][c].equals(simboloRei)) {
                    linRei = l;
                    colRei = c;
                    break;
                }
            }
        }
        if (linRei == -1) return false; // Segurança caso seja um desafio sem Rei

        // Testa se alguma peça adversária consegue atingir a casa do Rei
        for (int l = 0; l < 8; l++) {
            for (int c = 0; c < 8; c++) {
                String peca = pecas[l][c];
                if (!peca.isEmpty()) {
                    boolean pecaEhBranca = "\u2659\u2658\u2657\u2656\u2655\u2657".contains(peca);
                    if (pecaEhBranca != reiBranco) { // Se for inimiga
                        if (movimentoGeometricoValido(l, c, linRei, colRei, !reiBranco)) {
                            return true; // O Rei está sob ataque!
                        }
                    }
                }
            }
        }
        return false;
    }

    // 4. VERIFICA SE O JOGADOR TEM PELO MENOS UM MOVIMENTO LEGAL RESTANTE
    public boolean temMovimentosLegais(boolean turnoBrancas) {
        boolean backupTurno = this.vezDasBrancas;
        this.vezDasBrancas = turnoBrancas;

        for (int lo = 0; lo < 8; lo++) {
            for (int co = 0; co < 8; co++) {
                String peca = pecas[lo][co];
                if (!peca.isEmpty() && ("\u2659\u2658\u2657\u2656\u2655\u2657".contains(peca) == turnoBrancas)) {
                    // Testa todas as 64 casas de destino possíveis para esta peça
                    for (int ld = 0; ld < 8; ld++) {
                        for (int cd = 0; cd < 8; cd++) {
                            if (movimentoValido(lo, co, ld, cd)) {
                                this.vezDasBrancas = backupTurno;
                                return true; // Achou uma jogada que salva o Rei!
                            }
                        }
                    }
                }
            }
        }
        this.vezDasBrancas = backupTurno;
        return false; // Nenhuma jogada possível!
    }


    // Verifica se todas as casas intermediárias entre origem e destino estão vazias
    private boolean caminhoLivre(int lo, int co, int ld, int cd) {
        int passoL = Integer.compare(ld, lo); // Retorna -1, 0 ou 1
        int passoC = Integer.compare(cd, co); // Retorna -1, 0 ou 1

        int linAtual = lo + passoL;
        int colAtual = co + passoC;

        while (linAtual != ld || colAtual != cd) {
            if (!pecas[linAtual][colAtual].isEmpty()) {
                return false; // Encontrou uma peça bloqueando o caminho!
            }
            linAtual += passoL;
            colAtual += passoC;
        }
        return true;
    }

    
}
