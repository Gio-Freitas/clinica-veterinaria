package com.clinica.apresentacao;

import com.clinica.dominio.modelo.Animal;
import com.clinica.dominio.modelo.Consulta;
import com.clinica.dominio.modelo.TipoConsulta;
import com.clinica.dominio.modelo.Veterinario;
import com.clinica.dominio.porta.entrada.PortaAgendaConsulta;
import com.clinica.dominio.porta.saida.PortaAnimalRepositorio;
import com.clinica.dominio.porta.saida.PortaConsultaRepositorio;
import com.clinica.dominio.porta.saida.PortaNotificacaoTutor;
import com.clinica.dominio.porta.saida.PortaVeterinarioRepositorio;
import com.clinica.dominio.servico.ServicoAgendaConsulta;
import com.clinica.infraestrutura.adaptador.notificacao.NotificacaoConsole;
import com.clinica.infraestrutura.adaptador.notificacao.NotificacaoCsv;
import com.clinica.infraestrutura.adaptador.persistencia.AnimalRepositorioMemoria;
import com.clinica.infraestrutura.adaptador.persistencia.ConsultaRepositorioMemoria;
import com.clinica.infraestrutura.adaptador.persistencia.VeterinarioRepositorioMemoria;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class Main {

    private static final DateTimeFormatter DATA_FMT =
        DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter HORA_FMT =
        DateTimeFormatter.ofPattern("HH:mm");

    public static void main(String[] args) {

        PortaAnimalRepositorio animais = new AnimalRepositorioMemoria();
        PortaVeterinarioRepositorio vets = new VeterinarioRepositorioMemoria();
        PortaConsultaRepositorio consultas = new ConsultaRepositorioMemoria();

        PortaNotificacaoTutor notifConsole = new NotificacaoConsole();
        PortaNotificacaoTutor notifCsv = new NotificacaoCsv("notificacoes.csv");

        PortaAgendaConsulta agendaConsole = new ServicoAgendaConsulta(
            animais, vets, consultas, notifConsole);

        PortaAgendaConsulta agendaCsv = new ServicoAgendaConsulta(
            animais, vets, consultas, notifCsv);

        System.out.println("=== Sistema de Gerenciamento de Clínica Veterinária ===\n");

        Animal thor = new Animal(null, "Thor", "Cachorro", "Labrador",
            LocalDate.of(2020, 3, 10), "João Silva");
        Animal luna = new Animal(null, "Luna", "Gato", "Siamês",
            LocalDate.of(2022, 8, 22), "Maria Souza");
        animais.salvar(thor);
        animais.salvar(luna);

        Veterinario beatriz = new Veterinario(null, "Dra. Beatriz",
            "CRMV-GO 12345", "Clínica Geral");
        Veterinario marcos = new Veterinario(null, "Dr. Marcos",
            "CRMV-GO 67890", "Cirurgia");
        vets.salvar(beatriz);
        vets.salvar(marcos);

        System.out.println(">> Animais e veterinários cadastrados.\n");

        System.out.println(">> Agendando consulta de ROTINA (NotificacaoConsole):");
        Consulta consultaThor = agendaConsole.agendarConsulta(
            thor.getId(), beatriz.getId(),
            LocalDate.of(2025, 7, 15), LocalTime.of(14, 30),
            TipoConsulta.ROTINA);
        System.out.println();

        System.out.println(">> Agendando consulta de EMERGENCIA (NotificacaoCsv):");
        Consulta consultaLuna = agendaCsv.agendarConsulta(
            luna.getId(), marcos.getId(),
            LocalDate.of(2025, 7, 16), LocalTime.of(9, 0),
            TipoConsulta.EMERGENCIA);
        System.out.println("   (registro gravado em notificacoes.csv)\n");

        System.out.println(">> Realizando a primeira consulta:");
        agendaConsole.realizarConsulta(
            consultaThor.getId(),
            "Exame de rotina sem alterações.");
        System.out.println("[CONSULTA REALIZADA] Animal: " + thor.getNome()
            + " | Obs.: Exame de rotina sem alterações.\n");

        System.out.println(">> Cancelando a segunda consulta:");
        agendaCsv.cancelarConsulta(consultaLuna.getId());
        System.out.println("   Veterinário " + marcos.getNome()
            + " disponível novamente? " + marcos.estaDisponivel() + "\n");

        System.out.println("=== Histórico de " + thor.getNome() + " ===");
        imprimirConsultas(agendaConsole.obterHistoricoAnimal(thor.getId()));
        System.out.println();

        System.out.println("=== Agenda de " + beatriz.getNome() + " ===");
        imprimirConsultas(agendaConsole.obterAgendaVeterinario(beatriz.getId()));
    }

    private static void imprimirConsultas(List<Consulta> consultas) {
        if (consultas.isEmpty()) {
            System.out.println(" (nenhuma consulta registrada)");
            return;
        }
        for (Consulta c : consultas) {
            System.out.println(" Consulta #" + c.getId() + " — "
                + c.getData().format(DATA_FMT) + " "
                + c.getHora().format(HORA_FMT) + " | "
                + c.getTipo() + " | " + c.getSituacao());
        }
    }
}
