package com.clinica.infraestrutura.adaptador.notificacao;

import com.clinica.dominio.modelo.Animal;
import com.clinica.dominio.modelo.Consulta;
import com.clinica.dominio.porta.saida.PortaNotificacaoTutor;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime;

public class NotificacaoCsv implements PortaNotificacaoTutor {

    private static final String CABECALHO =
        "timestamp,tipo_evento,tutor,animal,veterinario,data_consulta";

    private final String caminhoArquivo;

    public NotificacaoCsv(String caminhoArquivo) {
        this.caminhoArquivo = caminhoArquivo;
        garantirCabecalho();
    }

    private void garantirCabecalho() {
        File arquivo = new File(caminhoArquivo);
        if (arquivo.exists() && arquivo.length() > 0) {
            return;
        }
        try (PrintWriter writer = new PrintWriter(new FileWriter(arquivo, true))) {
            writer.println(CABECALHO);
        } catch (IOException e) {
            throw new RuntimeException(
                "Falha ao criar cabeçalho em " + caminhoArquivo, e);
        }
    }

    @Override
    public void notificarAgendamento(String tutor, Animal animal, Consulta consulta) {
        String dataConsulta = consulta.getData().toString() + "T" + consulta.getHora().toString();
        String linha = String.join(",",
            LocalDateTime.now().toString(),
            "AGENDAMENTO",
            tutor,
            animal.getNome(),
            consulta.getVeterinario().getNome(),
            dataConsulta);
        escreverLinha(linha);
    }

    @Override
    public void notificarCancelamento(String tutor, Animal animal, String motivo) {
        String linha = String.join(",",
            LocalDateTime.now().toString(),
            "CANCELAMENTO",
            tutor,
            animal.getNome(),
            "-",
            motivo);
        escreverLinha(linha);
    }

    private void escreverLinha(String linha) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(caminhoArquivo, true))) {
            writer.println(linha);
        } catch (IOException e) {
            throw new RuntimeException(
                "Falha ao escrever notificação em " + caminhoArquivo, e);
        }
    }
}
