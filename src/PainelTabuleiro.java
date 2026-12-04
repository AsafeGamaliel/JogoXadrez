

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */

/**
 *
 * @author Windows
 */
public class PainelTabuleiro extends javax.swing.JPanel {
    
    private JanelaPrincipal janela;
    private TabuleiroDesenhado tabuleiro;
    
    private javax.swing.Timer cronometro;
    private int segundosDecorridos = 0;
    
    private javax.swing.JLabel[] slotsBrancas = new javax.swing.JLabel[16];
    private javax.swing.JLabel[] slotsPretas = new javax.swing.JLabel[16];
    private int qtdCapturadasBrancas = 0;
    private int qtdCapturadasPretas = 0;
    
    private String telaOrigem = "menu";
    private String[][] desafioAtual = null;
    
    private String nomeBrancas = "Brancas";
    private String nomePretas = "Pretas";


    /**
     * Creates new form PainelTabuleiro
     */
    public PainelTabuleiro(JanelaPrincipal janela) {
        initComponents();
        this.janela = janela;
        
        tabuleiro = new TabuleiroDesenhado(this);
        painelCentral.add(tabuleiro);
        
        configurarCronometro();
        criarSlotsCapturadas();
        
        lblVezJogador.setFont(new java.awt.Font("Segoe UI Symbol", java.awt.Font.BOLD, 20));
        lblUltimoMovimento.setFont(new java.awt.Font("Segoe UI Symbol", java.awt.Font.BOLD, 20));
        lblStatusCorBranca.setFont(new java.awt.Font("Segoe UI Symbol", java.awt.Font.BOLD, 20));
        lblStatusCorPreta.setFont(new java.awt.Font("Segoe UI Symbol", java.awt.Font.BOLD, 20));
        
        aplicarHoverOpacidade(btnVoltar);
        aplicarHoverOpacidade(btnReiniciar);

    }
    
    private void aplicarHoverOpacidade(javax.swing.JButton botao) {
        java.awt.Color corOriginal = botao.getBackground();

        java.awt.Color corTransparente = new java.awt.Color(
            corOriginal.getRed(),
            corOriginal.getGreen(),
            corOriginal.getBlue(),
            170 
        );

        botao.setContentAreaFilled(false);
        botao.setOpaque(false);
        botao.setFocusPainted(false);
        botao.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));

        botao.setUI(new javax.swing.plaf.basic.BasicButtonUI() {
            @Override
            public void paint(java.awt.Graphics g, javax.swing.JComponent c) {
                g.setColor(botao.getBackground());
                g.fillRect(0, 0, c.getWidth(), c.getHeight());
                super.paint(g, c);
            }
        });
        
        botao.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                botao.setBackground(corTransparente);
                botao.repaint();
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent evt) {
                botao.setBackground(corOriginal);
                botao.repaint();
            }
        });
    }

    
    private void configurarCronometro() {
//        Dispara a cada 1000 milissegundos (1 segundo)
        cronometro = new javax.swing.Timer(1000, e -> {
            segundosDecorridos++;
            int minutos = segundosDecorridos / 60;
            int segundos = segundosDecorridos % 60;
            
            // formato com 00:00 e atualiza o JLabel do topo
            lblCronometro.setText(String.format("Tempo: %02d:%02d", minutos, segundos));
        });
    }
    
//    Método chamado automaticamente pelo TabuleiroPanel toda vez que uma peça se move
    public void atualizarStatusJogo(String textoMovimento, boolean vezDasBrancas, String pecaCapturada) {
        lblUltimoMovimento.setText("ÚLTIMO MOVIMENTO: " + textoMovimento);
        atualizarVisualTurno(vezDasBrancas);
        
        // Se capturou alguma peça, adiciona no painel lateral correspondente
        if(!pecaCapturada.isEmpty()) {
            if(!vezDasBrancas && qtdCapturadasBrancas < 16) { // Se agora é vez das pretas, quem acabou de capturar foram as brancas
                slotsPretas[qtdCapturadasBrancas].setText(pecaCapturada);
                qtdCapturadasBrancas++;
            } else if(vezDasBrancas && qtdCapturadasPretas < 16) {
                slotsBrancas[qtdCapturadasPretas].setText(pecaCapturada);
                qtdCapturadasPretas++;
            }
        }
    }
    
//    muda a cor do label de vez do jogador
    private void atualizarVisualTurno(boolean vezDasBrancas) {
        lblUltimoMovimento.setForeground(java.awt.Color.BLACK);
        lblVezJogador.setOpaque(true);

        if (vezDasBrancas) {
            lblVezJogador.setText("VEZ: " + nomeBrancas + " \u2659");
            lblVezJogador.setBackground(java.awt.Color.WHITE);
            lblVezJogador.setForeground(new java.awt.Color(70,160,240));
            painelInfo.setBackground(java.awt.Color.WHITE);
        } else {
            lblVezJogador.setText("VEZ: "+ nomePretas +" \u265F");
            lblVezJogador.setBackground(java.awt.Color.BLACK);
            lblVezJogador.setForeground(new java.awt.Color(70,160,240)); 
            painelInfo.setBackground(java.awt.Color.BLACK);
        }
    }
    
//    Verifica se já existe um jogo iniciado (tempo maior que 0)
    public boolean temJogoEmAndamento() {
        return segundosDecorridos > 0 && telaOrigem.equals("menu");
    }
    
//    Começa tudo do zero (Novo Jogo)
    public void iniciarNovoJogo() {
        this.telaOrigem = "menu";
        this.desafioAtual = null;
        
        atualizarVisualTurno(true);

        segundosDecorridos = 0;
        lblStatusCorBranca.setText("BRANCAS \u2659");
        lblCronometro.setText("Tempo: 00:00");
        lblStatusCorPreta.setText("PRETAS \u265F");
        lblUltimoMovimento.setText("ÚLTIMO MOVIMENTO: NENHUM");
        lblVezJogador.setText("VEZ: BRANCAS \u2659");
        qtdCapturadasBrancas = 0;
        qtdCapturadasPretas = 0;
        
        for(int i = 0; i < 16; i++) {
            slotsBrancas[i].setText("");
            slotsPretas[i].setText("");
        }
        
        tabuleiro.reiniciarTabuleiro();
        cronometro.start();
    }
    
//    Apenas despausa o cronômetro de onde parou (Continuar)
    public void continuarJogo() {
        cronometro.start();
    }
    
    private void criarSlotsCapturadas() {
        java.awt.Font fontePeca = new java.awt.Font("Segoe UI Symbol", java.awt.Font.PLAIN, 55);
//        javax.swing.border.Border bordaSlot = javax.swing.BorderFactory.createLineBorder(new java.awt.Color(200,200, 200));
        
        for(int i = 0; i < 16; i++) {
            //Slot para peças capturadas pelas Brancas
            slotsBrancas[i] = new javax.swing.JLabel("", javax.swing.SwingConstants.CENTER);
            slotsBrancas[i].setFont(fontePeca);
            painelGradeCapturadasBrancas.add(slotsBrancas[i]);
            
            //Slot para peças capturadas pelas Pretas
            slotsPretas[i] = new javax.swing.JLabel("", javax.swing.SwingConstants.CENTER);
            slotsPretas[i].setFont(fontePeca);
            painelGradeCapturadasPretas.add(slotsPretas[i]);
        }
    }
    
    public void iniciarDesafio(String[][] matrizDesafio, String nomeDesafio) {
        this.telaOrigem = "desafios"; // Avisa que o botão Voltar deve retornar para Desafios
        this.desafioAtual = matrizDesafio;

        // Reseta cronômetro, textos e peças capturadas
        segundosDecorridos = 0;
        lblCronometro.setText("Tempo: 00:00");
        lblUltimoMovimento.setText("Desafio: " + nomeDesafio);
        atualizarVisualTurno(true);

        qtdCapturadasBrancas = 0;
        qtdCapturadasPretas = 0;
        for (int i = 0; i < 16; i++) {
            slotsBrancas[i].setText("");
            slotsPretas[i].setText("");
        }

        // Carrega as peças do desafio e inicia o relógio
        tabuleiro.carregarTabuleiroPersonalizado(matrizDesafio, true);
        cronometro.start();
    }
    
    public void aplicarConfiguracoes(String apelido1, String apelido2, String tema) {
        this.nomeBrancas = apelido1;
        this.nomePretas = apelido2;
        tabuleiro.aplicarTemaCores(tema);

        // Atualiza os textos da tela de jogo imediatamente
        lblStatusNomeDoJogador1.setText(nomeBrancas); // Caso você tenha labels com os nomes no topo
        lblStatusNomeDoJogador2.setText(nomePretas);
        atualizarVisualTurno(true);
    }
    
    // 1. Avisa quando o Rei está em perigo
    public void avisarXeque() {
        lblUltimoMovimento.setText(lblUltimoMovimento.getText() + " XEQUE!");
        lblUltimoMovimento.setForeground(new java.awt.Color(231, 76, 60)); // Destaca em vermelho
    }

    // 2. Encerra a partida com um vencedor (Xeque-Mate)
    public void encerrarPartida(String motivo, boolean brancasVenceram) {
        cronometro.stop(); // Para o relógio da partida
        segundosDecorridos = 0; // Zera para o menu não achar que há jogo pausado

        String vencedor = brancasVenceram ? nomeBrancas : nomePretas;
        lblVezJogador.setText("Vencedor: " + vencedor);

        int opcao = javax.swing.JOptionPane.showOptionDialog(
            this,
            motivo + "\nParabéns, " + vencedor + " venceu a partida!",
            "Fim de Jogo",
            javax.swing.JOptionPane.YES_NO_OPTION,
            javax.swing.JOptionPane.INFORMATION_MESSAGE,
            null,
            new Object[]{"Jogar Novamente", "Voltar ao Menu"},
            "Jogar Novamente"
        );

        if (opcao == 0) {
            iniciarNovoJogo();
        } else {
            janela.mostrarTela(telaOrigem);
        }
    }

    // 3. Encerra a partida em Empate
    public void encerrarPartidaEmpate(String motivo) {
        cronometro.stop();
        segundosDecorridos = 0;
        lblVezJogador.setText("Empate!");

        javax.swing.JOptionPane.showMessageDialog(this, motivo, "Fim de Jogo", javax.swing.JOptionPane.INFORMATION_MESSAGE);
        janela.mostrarTela(telaOrigem);
    }

    
    

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        painelStatusJogadores = new javax.swing.JPanel();
        painelStatusJogador1 = new javax.swing.JPanel();
        lblStatusCorBranca = new javax.swing.JLabel();
        lblStatusNomeDoJogador1 = new javax.swing.JLabel();
        lblCronometro = new javax.swing.JLabel();
        painelStatusJogador2 = new javax.swing.JPanel();
        lblStatusCorPreta = new javax.swing.JLabel();
        lblStatusNomeDoJogador2 = new javax.swing.JLabel();
        painelEsquerda = new javax.swing.JPanel();
        painelGradeCapturadasPretas = new javax.swing.JPanel();
        painelDireita = new javax.swing.JPanel();
        painelGradeCapturadasBrancas = new javax.swing.JPanel();
        painelCentral = new javax.swing.JPanel();
        painelInfo = new javax.swing.JPanel();
        btnVoltar = new javax.swing.JButton();
        lblUltimoMovimento = new javax.swing.JLabel();
        lblVezJogador = new javax.swing.JLabel();
        btnReiniciar = new javax.swing.JButton();

        setBackground(new java.awt.Color(255, 255, 255));
        setOpaque(true);
        setPreferredSize(new java.awt.Dimension(950, 650));
        setLayout(new java.awt.BorderLayout());

        painelStatusJogadores.setBackground(new java.awt.Color(120, 200, 255));
        painelStatusJogadores.setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 20, 10, 20));
        painelStatusJogadores.setLayout(new java.awt.GridLayout(1, 0));

        painelStatusJogador1.setBackground(new java.awt.Color(120, 200, 255));
        painelStatusJogador1.setLayout(new java.awt.GridLayout(1, 0));

        lblStatusCorBranca.setBackground(new java.awt.Color(255, 255, 255));
        lblStatusCorBranca.setFont(new java.awt.Font("Segoe UI", 1, 20)); // NOI18N
        lblStatusCorBranca.setForeground(new java.awt.Color(120, 200, 255));
        lblStatusCorBranca.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblStatusCorBranca.setText("BRANCAS");
        lblStatusCorBranca.setBorder(javax.swing.BorderFactory.createEmptyBorder(6, 12, 6, 12));
        lblStatusCorBranca.setOpaque(true);
        painelStatusJogador1.add(lblStatusCorBranca);

        lblStatusNomeDoJogador1.setBackground(new java.awt.Color(70, 160, 240));
        lblStatusNomeDoJogador1.setFont(new java.awt.Font("Segoe UI", 1, 20)); // NOI18N
        lblStatusNomeDoJogador1.setForeground(new java.awt.Color(255, 255, 255));
        lblStatusNomeDoJogador1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblStatusNomeDoJogador1.setText("JOGADOR 1");
        lblStatusNomeDoJogador1.setBorder(javax.swing.BorderFactory.createEmptyBorder(6, 12, 6, 12));
        lblStatusNomeDoJogador1.setOpaque(true);
        painelStatusJogador1.add(lblStatusNomeDoJogador1);

        painelStatusJogadores.add(painelStatusJogador1);

        lblCronometro.setBackground(new java.awt.Color(120, 200, 255));
        lblCronometro.setFont(new java.awt.Font("Segoe UI", 1, 36)); // NOI18N
        lblCronometro.setForeground(new java.awt.Color(255, 255, 255));
        lblCronometro.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblCronometro.setText("00:00:00");
        painelStatusJogadores.add(lblCronometro);

        painelStatusJogador2.setBackground(new java.awt.Color(120, 200, 255));
        painelStatusJogador2.setLayout(new java.awt.GridLayout(1, 0));

        lblStatusCorPreta.setBackground(new java.awt.Color(0, 0, 0));
        lblStatusCorPreta.setFont(new java.awt.Font("Segoe UI", 1, 20)); // NOI18N
        lblStatusCorPreta.setForeground(new java.awt.Color(120, 200, 255));
        lblStatusCorPreta.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblStatusCorPreta.setText("PRETAS");
        lblStatusCorPreta.setBorder(javax.swing.BorderFactory.createEmptyBorder(6, 12, 6, 12));
        lblStatusCorPreta.setOpaque(true);
        painelStatusJogador2.add(lblStatusCorPreta);

        lblStatusNomeDoJogador2.setBackground(new java.awt.Color(70, 160, 240));
        lblStatusNomeDoJogador2.setFont(new java.awt.Font("Segoe UI", 1, 20)); // NOI18N
        lblStatusNomeDoJogador2.setForeground(new java.awt.Color(255, 255, 255));
        lblStatusNomeDoJogador2.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblStatusNomeDoJogador2.setText("JOGADOR 2");
        lblStatusNomeDoJogador2.setBorder(javax.swing.BorderFactory.createEmptyBorder(6, 12, 6, 12));
        lblStatusNomeDoJogador2.setOpaque(true);
        painelStatusJogador2.add(lblStatusNomeDoJogador2);

        painelStatusJogadores.add(painelStatusJogador2);

        add(painelStatusJogadores, java.awt.BorderLayout.PAGE_START);

        painelEsquerda.setPreferredSize(new java.awt.Dimension(150, 0));
        painelEsquerda.setLayout(new java.awt.BorderLayout());

        painelGradeCapturadasPretas.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 1, 1, 10));
        painelGradeCapturadasPretas.setLayout(new java.awt.GridLayout(8, 2, 4, 4));
        painelEsquerda.add(painelGradeCapturadasPretas, java.awt.BorderLayout.CENTER);

        add(painelEsquerda, java.awt.BorderLayout.LINE_START);

        painelDireita.setPreferredSize(new java.awt.Dimension(150, 0));
        painelDireita.setLayout(new java.awt.BorderLayout());

        painelGradeCapturadasBrancas.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 1, 1, 10));
        painelGradeCapturadasBrancas.setLayout(new java.awt.GridLayout(8, 2, 4, 4));
        painelDireita.add(painelGradeCapturadasBrancas, java.awt.BorderLayout.CENTER);

        add(painelDireita, java.awt.BorderLayout.LINE_END);

        painelCentral.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 1, 1, 1));
        painelCentral.setLayout(new java.awt.GridBagLayout());
        add(painelCentral, java.awt.BorderLayout.CENTER);

        painelInfo.setBackground(new java.awt.Color(255, 255, 255));
        painelInfo.setLayout(new java.awt.BorderLayout());

        btnVoltar.setFont(new java.awt.Font("Segoe UI", 1, 20)); // NOI18N
        btnVoltar.setText("VOLTAR");
        btnVoltar.setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 20, 10, 20));
        btnVoltar.setMargin(new java.awt.Insets(8, 20, 8, 20));
        btnVoltar.setPreferredSize(new java.awt.Dimension(150, 27));
        btnVoltar.addActionListener(this::btnVoltarActionPerformed);
        painelInfo.add(btnVoltar, java.awt.BorderLayout.WEST);

        lblUltimoMovimento.setBackground(new java.awt.Color(70, 160, 240));
        lblUltimoMovimento.setFont(new java.awt.Font("Segoe UI", 1, 20)); // NOI18N
        lblUltimoMovimento.setForeground(new java.awt.Color(255, 255, 255));
        lblUltimoMovimento.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblUltimoMovimento.setText("ÚLTIMO MOVIMENTO: NENHUM");
        lblUltimoMovimento.setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 20, 10, 20));
        lblUltimoMovimento.setOpaque(true);
        painelInfo.add(lblUltimoMovimento, java.awt.BorderLayout.PAGE_START);

        lblVezJogador.setBackground(new java.awt.Color(255, 255, 255));
        lblVezJogador.setFont(new java.awt.Font("Segoe UI", 1, 20)); // NOI18N
        lblVezJogador.setForeground(new java.awt.Color(120, 200, 255));
        lblVezJogador.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblVezJogador.setText("VEZ: BRANCAS ");
        lblVezJogador.setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 30, 10, 30));
        lblVezJogador.setOpaque(true);
        painelInfo.add(lblVezJogador, java.awt.BorderLayout.CENTER);

        btnReiniciar.setBackground(new java.awt.Color(255, 102, 102));
        btnReiniciar.setFont(new java.awt.Font("Segoe UI", 1, 20)); // NOI18N
        btnReiniciar.setForeground(new java.awt.Color(255, 255, 255));
        btnReiniciar.setText("REINICIAR");
        btnReiniciar.setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 20, 10, 20));
        btnReiniciar.setPreferredSize(new java.awt.Dimension(150, 42));
        btnReiniciar.addActionListener(this::btnReiniciarActionPerformed);
        painelInfo.add(btnReiniciar, java.awt.BorderLayout.EAST);

        add(painelInfo, java.awt.BorderLayout.PAGE_END);
    }// </editor-fold>//GEN-END:initComponents

    private void btnVoltarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnVoltarActionPerformed
        // TODO add your handling code here:
        int resposta = javax.swing.JOptionPane.showConfirmDialog(
            this,
            "Deseja sair da partida e voltar ao Menu Principal?\n(Seu progresso ficará pausado para continuar depois)",
            "Voltar ao Menu",
            javax.swing.JOptionPane.YES_NO_OPTION,
            javax.swing.JOptionPane.QUESTION_MESSAGE
        );
        
        if(resposta == javax.swing.JOptionPane.YES_OPTION) {
            cronometro.stop();
            janela.mostrarTela(telaOrigem);
        }
    }//GEN-LAST:event_btnVoltarActionPerformed

    private void btnReiniciarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnReiniciarActionPerformed
        // TODO add your handling code here:
        int resposta = javax.swing.JOptionPane.showConfirmDialog(
            this,
            "Tem certeza que deseja reiniciar a partida atual?\nTodo o progresso será perdido.",
            "Reiniciar Partida",
            javax.swing.JOptionPane.YES_NO_OPTION,
            javax.swing.JOptionPane.WARNING_MESSAGE
        );

        if (resposta == javax.swing.JOptionPane.YES_OPTION) {
            if(desafioAtual != null) {
                iniciarDesafio(desafioAtual, "Reiniciado");
            } else {
                iniciarNovoJogo();
            }
        }
    }//GEN-LAST:event_btnReiniciarActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnReiniciar;
    private javax.swing.JButton btnVoltar;
    private javax.swing.JLabel lblCronometro;
    private javax.swing.JLabel lblStatusCorBranca;
    private javax.swing.JLabel lblStatusCorPreta;
    private javax.swing.JLabel lblStatusNomeDoJogador1;
    private javax.swing.JLabel lblStatusNomeDoJogador2;
    private javax.swing.JLabel lblUltimoMovimento;
    private javax.swing.JLabel lblVezJogador;
    private javax.swing.JPanel painelCentral;
    private javax.swing.JPanel painelDireita;
    private javax.swing.JPanel painelEsquerda;
    private javax.swing.JPanel painelGradeCapturadasBrancas;
    private javax.swing.JPanel painelGradeCapturadasPretas;
    private javax.swing.JPanel painelInfo;
    private javax.swing.JPanel painelStatusJogador1;
    private javax.swing.JPanel painelStatusJogador2;
    private javax.swing.JPanel painelStatusJogadores;
    // End of variables declaration//GEN-END:variables
}
