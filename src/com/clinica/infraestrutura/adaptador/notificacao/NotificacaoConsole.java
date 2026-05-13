package com.clinica.infraestrutura.adaptador.notificacao;

import com.clinica.dominio.modelo.Animal;
import com.clinica.dominio.modelo.Consulta;
import com.clinica.dominio.porta.saida.PortaNotificacaoTutor;

import java.time.format.DateTimeFormatter;

public class NotificacaoConsole implements PortaNotificacaoTutor {

    private static final DateTimeFormatter DATA_FMT =
        DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter HORA_FMT =
        DateTimeFormatter.ofPattern("HH:mm");

    @Override
    public void notificarAgendamento(String tutor, Animal animal, Consulta consulta) {
        String especialidade = consulta.getVeterinario().getEspecialidade();
        System.out.println("[AGENDAMENTO] Tutor: " + tutor
            + " | Animal: " + animal.getNome()
            + " (" + animal.getRaca() + ")");
        System.out.println("              Veterinário: "
            + consulta.getVeterinario().getNome()
            + " (" + (especialidade == null ? "Geral" : especialidade) + ")");
        System.out.println("              Data: "
            + consulta.getData().format(DATA_FMT)
            + " às " + consulta.getHora().format(HORA_FMT)
            + " | Tipo: " + consulta.getTipo());
    }

    @Override
    public void notificarCancelamento(String tutor, Animal animal, String motivo) {
        System.out.println("[CANCELAMENTO] Tutor: " + tutor
            + " | Animal: " + animal.getNome()
            + " | Motivo: " + motivo);
    }
}
