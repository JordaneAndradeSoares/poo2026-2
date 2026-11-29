package com.poo2026_2.controller;

import java.text.Normalizer;
import java.util.Random;
import java.util.concurrent.atomic.AtomicInteger;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;

import javafx.animation.KeyFrame;
import javafx.animation.PauseTransition;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.OverrunStyle;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.util.Duration;

import com.poo2026_2.model.Progressao;

/**
 * Terminal verde que guarda a fase final: o jogador precisa digitar "Sim" para
 * entrar. ESC (ou responder "Nao") volta para a selecao de fases.
 *
 * Todo texto do terminal e escrito letra por letra (com som de tecla retro) e o
 * campo de resposta so aparece depois que a pergunta termina de ser escrita.
 */

public class UltimaFaseController implements ControladorTela {

    private static final String PERGUNTA = "Você tem certeza que deseja jogar a última fase?\n"
            + "Digite \"Sim\" para prosseguir.";
    // sem "\n" no fim: o Label calcula a altura ignorando a quebra final e
    // desenha "..." na ultima linha visivel
    private static final String PERGUNTA2 = "Certeza absoluta?";
    private static final String PERGUNTA3 = "De verdade?";

    private static final int MS_POR_LETRA = 35;

    private int etapaConfirmacao = 1;

    @FXML
    private StackPane root;
    @FXML
    private Label lblTerminal;
    @FXML
    private HBox linhaEntrada;
    @FXML
    private TextField campoEntrada;

    private GerenciadorDeTelas gerenciadorDeTelas;
    private Timeline digitacao;
    private boolean entrando; // ja disse "Sim": ignora novas teclas

    // ---------------------------------------------------------------- som

    private Clip somTecla;
    private boolean somIndisponivel;

    /** Gera um "click" curto de maquina de escrever (ruido + batida grave). */
    private void prepararSom() {
        if (somTecla != null || somIndisponivel) {
            return;
        }
        try {
            float taxa = 44100f;
            int amostras = (int) (taxa * 0.045); // 45 ms
            byte[] dados = new byte[amostras * 2];
            Random rnd = new Random(7);

            for (int i = 0; i < amostras; i++) {
                double t = i / taxa;
                double envelope = Math.exp(-t / 0.007);
                double ruido = (rnd.nextDouble() * 2 - 1) * 0.55;
                double batida = Math.sin(2 * Math.PI * 170 * t) * 0.45;
                short valor = (short) ((ruido + batida) * envelope * 0.8 * Short.MAX_VALUE);
                dados[i * 2] = (byte) (valor & 0xFF);
                dados[i * 2 + 1] = (byte) ((valor >> 8) & 0xFF);
            }

            AudioFormat formato = new AudioFormat(taxa, 16, 1, true, false);
            Clip clip = AudioSystem.getClip();
            clip.open(formato, dados, 0, dados.length);
            somTecla = clip;
        } catch (Exception | Error e) {
            somIndisponivel = true; // sem som, o jogo segue normal
        }
    }

    private void tocarTecla() {
        prepararSom();
        if (somTecla == null) {
            return;
        }
        somTecla.stop();
        somTecla.setFramePosition(0);
        somTecla.start();
    }

    // ------------------------------------------------------------- setup

    @Override
    public void setGerenciadorDeTelas(GerenciadorDeTelas gerenciadorDeTelas) {
        this.gerenciadorDeTelas = gerenciadorDeTelas;
    }

    @FXML
    private void initialize() {
        campoEntrada.setOnAction(e -> aoConfirmar());

        // som tambem quando o jogador digita (so ao adicionar letras)
        campoEntrada.textProperty().addListener((obs, antigo, novo) -> {
            if (novo != null && antigo != null && novo.length() > antigo.length()) {
                tocarTecla();
            }
        });

        root.sceneProperty().addListener((obs, antiga, nova) -> {
            if (antiga != null) {
                antiga.removeEventFilter(KeyEvent.KEY_PRESSED, aoApertarTecla);
            }
            if (nova != null) {
                nova.addEventFilter(KeyEvent.KEY_PRESSED, aoApertarTecla);
            }
        });

        // nunca troca o texto cortado por "..."
        lblTerminal.setTextOverrun(OverrunStyle.CLIP);
        lblTerminal.setMinHeight(Region.USE_PREF_SIZE);

        lblTerminal.setText("");
        digitar(PERGUNTA, this::mostrarCampo);
    }

    private final javafx.event.EventHandler<KeyEvent> aoApertarTecla = e -> {
        if (e.getCode() == KeyCode.ESCAPE) {
            e.consume();
            voltar();
        }
    };

    // ---------------------------------------------------------- terminal

    /**
     * Acrescenta o texto ao terminal letra por letra, com som. O campo de
     * resposta fica escondido durante a digitacao; ao terminar roda aoFinal.
     */
    private void digitar(String texto, Runnable aoFinal) {
        if (digitacao != null) {
            digitacao.stop();
        }
        esconderCampo();

        if (texto.isEmpty()) {
            if (aoFinal != null) {
                aoFinal.run();
            }
            return;
        }

        String base = lblTerminal.getText();
        AtomicInteger indice = new AtomicInteger(0);

        digitacao = new Timeline(new KeyFrame(Duration.millis(MS_POR_LETRA), e -> {
            int n = indice.incrementAndGet();
            lblTerminal.setText(base + texto.substring(0, n));
            if (!Character.isWhitespace(texto.charAt(n - 1))) {
                tocarTecla();
            }
        }));
        digitacao.setCycleCount(texto.length());
        digitacao.setOnFinished(e -> {
            if (aoFinal != null) {
                aoFinal.run();
            }
        });
        digitacao.play();
    }

    private void esconderCampo() {
        linhaEntrada.setVisible(false);
        linhaEntrada.setManaged(false);
    }

    private void mostrarCampo() {
        linhaEntrada.setVisible(true);
        linhaEntrada.setManaged(true);
        campoEntrada.setDisable(false);
        Platform.runLater(campoEntrada::requestFocus);
    }

    private void aoConfirmar() {
        if (entrando) {
            return;
        }

        String resposta = normalizar(campoEntrada.getText());
        campoEntrada.clear();

        if (resposta.equals("nao")) {
            voltar();
            return;
        }

        if (!resposta.equals("sim")) {
            digitar("\n\nResposta inválida. Digite \"Sim\" ou \"Não\".", this::mostrarCampo);
            return;
        }

        if (etapaConfirmacao == 1) {
            etapaConfirmacao = 2;
            lblTerminal.setText(lblTerminal.getText() + "\n\n> Sim\n\n");
            digitar(PERGUNTA2, this::mostrarCampo);

        } else if (etapaConfirmacao == 2) {
            etapaConfirmacao = 3;
            lblTerminal.setText(lblTerminal.getText() + "\n> Sim\n\n");
            digitar(PERGUNTA3, this::mostrarCampo);

        } else {
            entrando = true;
            campoEntrada.setDisable(true);

            lblTerminal.setText(lblTerminal.getText() + "\n> Sim\n\n");
            digitar("Iniciando...", () -> {
                PauseTransition pausa = new PauseTransition(Duration.millis(900));
                pausa.setOnFinished(e -> {
                    SelecaoNivelController.faseSelecionada = Progressao.FASE_FINAL;
                    gerenciadorDeTelas.mudarTela("Jogo.fxml");
                });
                pausa.play();
            });
        }
    }

    private static String normalizar(String texto) {
        String semAcento = Normalizer.normalize(texto == null ? "" : texto, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "");
        return semAcento.strip().toLowerCase();
    }

    private void voltar() {
        if (digitacao != null) {
            digitacao.stop();
        }
        if (somTecla != null) {
            somTecla.close();
        }
        gerenciadorDeTelas.mudarTela("SelecaoNivel.fxml");
    }
}