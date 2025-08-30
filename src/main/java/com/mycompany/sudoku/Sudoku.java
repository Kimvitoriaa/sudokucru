/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package com.mycompany.sudoku;

import java.util.Scanner;

/**
 * Jogo Sudoku - Desafio DIO
 * @author vkimb
 */
public class Sudoku {
    
    private static final int TAMANHO = 9;
    private static final int VAZIO = 0;
    private int[][] tabuleiro;
    private boolean[][] celulasFixas;
    private Scanner scanner;
    
    public Sudoku() {
        tabuleiro = new int[TAMANHO][TAMANHO];
        celulasFixas = new boolean[TAMANHO][TAMANHO];
        scanner = new Scanner(System.in);
        inicializarTabuleiroVazio();
    }
    
    public static void main(String[] args) {
        System.out.println("🎮 SUDOKU - DESAFIO DIO");
        System.out.println("Desenvolvido em Java - Backend Focus");
        System.out.println("═".repeat(50));
        
        Sudoku jogo = new Sudoku();
        
        if (args.length > 0) {
            // Usar argumentos fornecidos da DIO
            String argumentos = String.join(" ", args);
            jogo.carregarDoTemplate(argumentos);
        } else {
            // Carregar puzzle de exemplo
            jogo.carregarPuzzleExemplo();
        }
        
        jogo.jogar();
    }
    
    private void inicializarTabuleiroVazio() {
        for (int i = 0; i < TAMANHO; i++) {
            for (int j = 0; j < TAMANHO; j++) {
                tabuleiro[i][j] = VAZIO;
                celulasFixas[i][j] = false;
            }
        }
    }
    
    private void carregarDoTemplate(String template) {
        System.out.println("🎯 Carregando puzzle dos argumentos fornecidos...");
        
        String[] celulas = template.split(" ");
        
        for (String celula : celulas) {
            if (celula.trim().isEmpty()) continue;
            
            try {
                String[] partes = celula.split("[,;]");
                if (partes.length >= 3) {
                    int linha = Integer.parseInt(partes[0]);
                    int coluna = Integer.parseInt(partes[1]);
                    int valor = Integer.parseInt(partes[2]);
                    
                    if (linha >= 0 && linha < 9 && coluna >= 0 && coluna < 9 && valor >= 1 && valor <= 9) {
                        tabuleiro[linha][coluna] = valor;
                        celulasFixas[linha][coluna] = true;
                    }
                }
            } catch (NumberFormatException e) {
                // Ignorar entradas inválidas
            }
        }
    }
    
    private void carregarPuzzleExemplo() {
        System.out.println("🎯 Carregando puzzle de exemplo...");
        
        int[][] exemplo = {
            {5, 3, 0, 0, 7, 0, 0, 0, 0},
            {6, 0, 0, 1, 9, 5, 0, 0, 0},
            {0, 9, 8, 0, 0, 0, 0, 6, 0},
            {8, 0, 0, 0, 6, 0, 0, 0, 3},
            {4, 0, 0, 8, 0, 3, 0, 0, 1},
            {7, 0, 0, 0, 2, 0, 0, 0, 6},
            {0, 6, 0, 0, 0, 0, 2, 8, 0},
            {0, 0, 0, 4, 1, 9, 0, 0, 5},
            {0, 0, 0, 0, 8, 0, 0, 7, 9}
        };
        
        for (int i = 0; i < TAMANHO; i++) {
            for (int j = 0; j < TAMANHO; j++) {
                tabuleiro[i][j] = exemplo[i][j];
                celulasFixas[i][j] = (exemplo[i][j] != VAZIO);
            }
        }
    }
    
    private void jogar() {
        boolean jogoAtivo = true;
        long tempoInicio = System.currentTimeMillis();
        
        while (jogoAtivo) {
            exibirTabuleiro();
            exibirMenu();
            
            String entrada = scanner.nextLine().trim().toLowerCase();
            
            switch (entrada) {
                case "sair":
                case "quit":
                    jogoAtivo = false;
                    System.out.println("👋 Obrigado por jogar!");
                    break;
                    
                case "novo":
                    carregarPuzzleExemplo();
                    tempoInicio = System.currentTimeMillis();
                    System.out.println("🆕 Novo jogo iniciado!");
                    break;
                    
                case "verificar":
                    verificarSolucao();
                    break;
                    
                case "resolver":
                    if (resolver()) {
                        System.out.println("🚀 Puzzle resolvido!");
                        exibirTabuleiro();
                        jogoAtivo = false;
                    } else {
                        System.out.println("❌ Não foi possível resolver este puzzle!");
                    }
                    break;
                    
                case "dica":
                    darDica();
                    break;
                    
                default:
                    if (entrada.contains(",")) {
                        processarMovimento(entrada);
                        
                        if (estaCompleto() && estaValido()) {
                            long tempoTotal = (System.currentTimeMillis() - tempoInicio) / 1000;
                            System.out.println("\n🎉 PARABÉNS! VOCÊ RESOLVEU O SUDOKU!");
                            System.out.printf("⏱️ Tempo total: %02d:%02d\n", tempoTotal / 60, tempoTotal % 60);
                            exibirTabuleiro();
                            jogoAtivo = false;
                        }
                    } else {
                        System.out.println("❌ Comando inválido!");
                    }
                    break;
            }
        }
        
        scanner.close();
    }
    
    private void exibirTabuleiro() {
        System.out.println("\n╔═══════════════════════════════╗");
        
        for (int linha = 0; linha < TAMANHO; linha++) {
            if (linha == 3 || linha == 6) {
                System.out.println("╠═══════════╬═══════════╬═══════════╣");
            }
            
            System.out.print("║ ");
            for (int coluna = 0; coluna < TAMANHO; coluna++) {
                if (coluna == 3 || coluna == 6) {
                    System.out.print("║ ");
                }
                
                if (tabuleiro[linha][coluna] == VAZIO) {
                    System.out.print(". ");
                } else {
                    if (celulasFixas[linha][coluna]) {
                        System.out.print(tabuleiro[linha][coluna] + " ");
                    } else {
                        System.out.print("\033[34m" + tabuleiro[linha][coluna] + "\033[0m ");
                    }
                }
                
                if (coluna < TAMANHO - 1 && coluna != 2 && coluna != 5) {
                    System.out.print("│ ");
                }
            }
            System.out.println("║");
            
            if (linha < TAMANHO - 1 && linha != 2 && linha != 5) {
                System.out.println("║───────────┼───────────┼───────────║");
            }
        }
        
        System.out.println("╚═══════════════════════════════╝");
        System.out.printf("\n🧩 Células vazias: %d\n", contarCelulasVazias());
    }
    
    private void exibirMenu() {
        System.out.println("\n🎯 COMANDOS:");
        System.out.println("📝 'linha,coluna,valor' - Inserir número (ex: 1,2,5)");
        System.out.println("🧹 'linha,coluna,0' - Limpar célula");
        System.out.println("✅ 'verificar' - Verificar solução");
        System.out.println("🚀 'resolver' - Resolver automaticamente");
        System.out.println("💡 'dica' - Obter dica");
        System.out.println("🆕 'novo' - Novo jogo");
        System.out.println("❌ 'sair' - Sair do jogo");
        System.out.print("\n➤ Digite seu comando: ");
    }
    
    private void processarMovimento(String entrada) {
        try {
            String[] partes = entrada.split(",");
            if (partes.length != 3) {
                System.out.println("❌ Formato inválido! Use: linha,coluna,valor");
                return;
            }
            
            int linha = Integer.parseInt(partes[0].trim()) - 1;
            int coluna = Integer.parseInt(partes[1].trim()) - 1;
            int valor = Integer.parseInt(partes[2].trim());
            
            if (linha < 0 || linha >= TAMANHO || coluna < 0 || coluna >= TAMANHO) {
                System.out.println("❌ Posição inválida! Use valores de 1-9.");
                return;
            }
            
            if (celulasFixas[linha][coluna]) {
                System.out.println("❌ Esta célula não pode ser modificada!");
                return;
            }
            
            if (valor == 0) {
                tabuleiro[linha][coluna] = VAZIO;
                System.out.println("🧹 Célula limpa!");
            } else if (valor >= 1 && valor <= 9) {
                if (ehMovimentoValido(linha, coluna, valor)) {
                    tabuleiro[linha][coluna] = valor;
                    System.out.println("✅ Movimento válido!");
                } else {
                    System.out.println("❌ Movimento inválido! Conflita com as regras do Sudoku.");
                }
            } else {
                System.out.println("❌ Valor inválido! Use números de 1-9 ou 0 para limpar.");
            }
            
        } catch (NumberFormatException e) {
            System.out.println("❌ Formato inválido! Use números separados por vírgula.");
        }
    }
    
    private boolean ehMovimentoValido(int linha, int coluna, int valor) {
        // Verificar linha
        for (int c = 0; c < TAMANHO; c++) {
            if (c != coluna && tabuleiro[linha][c] == valor) {
                return false;
            }
        }
        
        // Verificar coluna
        for (int l = 0; l < TAMANHO; l++) {
            if (l != linha && tabuleiro[l][coluna] == valor) {
                return false;
            }
        }
        
        // Verificar quadrante 3x3
        int startLinha = (linha / 3) * 3;
        int startColuna = (coluna / 3) * 3;
        
        for (int l = startLinha; l < startLinha + 3; l++) {
            for (int c = startColuna; c < startColuna + 3; c++) {
                if ((l != linha || c != coluna) && tabuleiro[l][c] == valor) {
                    return false;
                }
            }
        }
        
        return true;
    }
    
    private void verificarSolucao() {
        if (estaValido()) {
            if (estaCompleto()) {
                System.out.println("🎉 Solução correta e completa!");
            } else {
                System.out.println("✅ Até agora está correto! Continue...");
            }
        } else {
            System.out.println("❌ Há erros na solução atual!");
        }
    }
    
    private boolean estaCompleto() {
        for (int i = 0; i < TAMANHO; i++) {
            for (int j = 0; j < TAMANHO; j++) {
                if (tabuleiro[i][j] == VAZIO) {
                    return false;
                }
            }
        }
        return true;
    }
    
    private boolean estaValido() {
        for (int linha = 0; linha < TAMANHO; linha++) {
            for (int coluna = 0; coluna < TAMANHO; coluna++) {
                if (tabuleiro[linha][coluna] != VAZIO) {
                    int valor = tabuleiro[linha][coluna];
                    tabuleiro[linha][coluna] = VAZIO;
                    if (!ehMovimentoValido(linha, coluna, valor)) {
                        tabuleiro[linha][coluna] = valor;
                        return false;
                    }
                    tabuleiro[linha][coluna] = valor;
                }
            }
        }
        return true;
    }
    
    private int contarCelulasVazias() {
        int count = 0;
        for (int i = 0; i < TAMANHO; i++) {
            for (int j = 0; j < TAMANHO; j++) {
                if (tabuleiro[i][j] == VAZIO) {
                    count++;
                }
            }
        }
        return count;
    }
    
    private boolean resolver() {
        System.out.print("🤔 Tem certeza que deseja resolver automaticamente? (s/N): ");
        String confirmacao = scanner.nextLine().trim().toLowerCase();
        
        if (confirmacao.equals("s") || confirmacao.equals("sim")) {
            return resolverBacktracking();
        }
        return false;
    }
    
    private boolean resolverBacktracking() {
        for (int linha = 0; linha < TAMANHO; linha++) {
            for (int coluna = 0; coluna < TAMANHO; coluna++) {
                if (tabuleiro[linha][coluna] == VAZIO) {
                    for (int numero = 1; numero <= 9; numero++) {
                        if (ehMovimentoValido(linha, coluna, numero)) {
                            tabuleiro[linha][coluna] = numero;
                            
                            if (resolverBacktracking()) {
                                return true;
                            }
                            
                            tabuleiro[linha][coluna] = VAZIO;
                        }
                    }
                    return false;
                }
            }
        }
        return true;
    }
    
    private void darDica() {
        // Encontrar primeira célula vazia com menos possibilidades
        int melhorLinha = -1;
        int melhorColuna = -1;
        int menorPossibilidades = 10;
        
        for (int linha = 0; linha < TAMANHO; linha++) {
            for (int coluna = 0; coluna < TAMANHO; coluna++) {
                if (tabuleiro[linha][coluna] == VAZIO) {
                    int possibilidades = 0;
                    StringBuilder valores = new StringBuilder();
                    
                    for (int num = 1; num <= 9; num++) {
                        if (ehMovimentoValido(linha, coluna, num)) {
                            possibilidades++;
                            if (valores.length() > 0) {
                                valores.append(", ");
                            }
                            valores.append(num);
                        }
                    }
                    
                    if (possibilidades > 0 && possibilidades < menorPossibilidades) {
                        menorPossibilidades = possibilidades;
                        melhorLinha = linha;
                        melhorColuna = coluna;
                    }
                }
            }
        }
        
        if (melhorLinha != -1) {
            StringBuilder valoresPossiveis = new StringBuilder();
            for (int num = 1; num <= 9; num++) {
                if (ehMovimentoValido(melhorLinha, melhorColuna, num)) {
                    if (valoresPossiveis.length() > 0) {
                        valoresPossiveis.append(", ");
                    }
                    valoresPossiveis.append(num);
                }
            }
            
            System.out.printf("💡 DICA: Na posição (%d,%d) você pode colocar: %s\n", 
                            melhorLinha + 1, melhorColuna + 1, valoresPossiveis.toString());
        } else {
            System.out.println("❌ Não foi possível encontrar uma dica!");
        }
    }
}