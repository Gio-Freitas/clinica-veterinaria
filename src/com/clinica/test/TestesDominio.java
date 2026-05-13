package com.clinica.test;

import com.clinica.dominio.excecao.AnimalNaoEncontradoException;
import com.clinica.dominio.excecao.VeterinarioIndisponivelException;
import com.clinica.dominio.modelo.Animal;
import com.clinica.dominio.modelo.Consulta;
import com.clinica.dominio.modelo.SituacaoConsulta;
import com.clinica.dominio.modelo.TipoConsulta;
import com.clinica.dominio.modelo.Veterinario;
import com.clinica.dominio.porta.entrada.PortaAgendaConsulta;
import com.clinica.dominio.porta.saida.PortaAnimalRepositorio;
import com.clinica.dominio.porta.saida.PortaConsultaRepositorio;
import com.clinica.dominio.porta.saida.PortaNotificacaoTutor;
import com.clinica.dominio.porta.saida.PortaVeterinarioRepositorio;
import com.clinica.dominio.servico.ServicoAgendaConsulta;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class TestesDominio {

    public static void main(String[] args) {
        int passados = 0;
        int falhados = 0;

        try {
            testarAgendamentoBemSucedido();
            System.out.println("[PASSOU] testarAgendamentoBemSucedido");
            passados++;
        } catch (AssertionError | Exception e) {
            System.out.println("[FALHOU] testarAgendamentoBemSucedido: " + e.getMessage());
            falhados++;
        }

        try {
            testarVeterinarioIndisponivel();
            System.out.println("[PASSOU] testarVeterinarioIndisponivel");
            passados++;
        } catch (AssertionError | Exception e) {
            System.out.println("[FALHOU] testarVeterinarioIndisponivel: " + e.getMessage());
            falhados++;
        }

        try {
            testarAnimalNaoEncontrado();
            System.out.println("[PASSOU] testarAnimalNaoEncontrado");
            passados++;
        } catch (AssertionError | Exception e) {
            System.out.println("[FALHOU] testarAnimalNaoEncontrado: " + e.getMessage());
            falhados++;
        }

        try {
            testarTransicaoInvalida();
            System.out.println("[PASSOU] testarTransicaoInvalida");
            passados++;
        } catch (AssertionError | Exception e) {
            System.out.println("[FALHOU] testarTransicaoInvalida: " + e.getMessage());
            falhados++;
        }

        try {
            testarCancelamentoLiberaVeterinario();
            System.out.println("[PASSOU] testarCancelamentoLiberaVeterinario");
            passados++;
        } catch (AssertionError | Exception e) {
            System.out.println("[FALHOU] testarCancelamentoLiberaVeterinario: " + e.getMessage());
            falhados++;
        }

        System.out.println();
        System.out.println("Resultado: " + passados + " passaram, " + falhados + " falharam.");
    }

    private static void testarAgendamentoBemSucedido() {
        FakeAnimalRepositorio animaisRepo = new FakeAnimalRepositorio();
        FakeVeterinarioRepositorio vetsRepo = new FakeVeterinarioRepositorio();
        FakeConsultaRepositorio consultasRepo = new FakeConsultaRepositorio();
        FakeNotificacao notif = new FakeNotificacao();

        Animal a = new Animal(1L, "Rex", "Cachorro", "Vira-lata",
            LocalDate.of(2021, 1, 1), "Ana");
        animaisRepo.salvar(a);
        Veterinario v = new Veterinario(1L, "Dr. Lucas", "CRMV 999", "Geral");
        vetsRepo.salvar(v);

        PortaAgendaConsulta agenda = new ServicoAgendaConsulta(
            animaisRepo, vetsRepo, consultasRepo, notif);

        Consulta c = agenda.agendarConsulta(1L, 1L,
            LocalDate.now(), LocalTime.of(10, 0), TipoConsulta.ROTINA);

        if (c.getSituacao() != SituacaoConsulta.AGENDADA) {
            throw new AssertionError("Consulta deveria estar AGENDADA.");
        }
        if (v.estaDisponivel()) {
            throw new AssertionError("Veterinário deveria estar OCUPADO.");
        }
    }

    private static void testarVeterinarioIndisponivel() {
        FakeAnimalRepositorio animaisRepo = new FakeAnimalRepositorio();
        FakeVeterinarioRepositorio vetsRepo = new FakeVeterinarioRepositorio();
        FakeConsultaRepositorio consultasRepo = new FakeConsultaRepositorio();
        FakeNotificacao notif = new FakeNotificacao();

        animaisRepo.salvar(new Animal(1L, "Rex", "Cachorro", "Vira-lata",
            LocalDate.of(2021, 1, 1), "Ana"));
        Veterinario v = new Veterinario(1L, "Dr. Lucas", "CRMV 999", "Geral");
        v.ocupar();
        vetsRepo.salvar(v);

        PortaAgendaConsulta agenda = new ServicoAgendaConsulta(
            animaisRepo, vetsRepo, consultasRepo, notif);

        try {
            agenda.agendarConsulta(1L, 1L,
                LocalDate.now(), LocalTime.of(10, 0), TipoConsulta.ROTINA);
            throw new AssertionError("Deveria ter lançado VeterinarioIndisponivelException.");
        } catch (VeterinarioIndisponivelException ok) {
        }
    }

    private static void testarAnimalNaoEncontrado() {
        FakeAnimalRepositorio animaisRepo = new FakeAnimalRepositorio();
        FakeVeterinarioRepositorio vetsRepo = new FakeVeterinarioRepositorio();
        FakeConsultaRepositorio consultasRepo = new FakeConsultaRepositorio();
        FakeNotificacao notif = new FakeNotificacao();

        vetsRepo.salvar(new Veterinario(1L, "Dr. Lucas", "CRMV 999", "Geral"));

        PortaAgendaConsulta agenda = new ServicoAgendaConsulta(
            animaisRepo, vetsRepo, consultasRepo, notif);

        try {
            agenda.agendarConsulta(99L, 1L,
                LocalDate.now(), LocalTime.of(10, 0), TipoConsulta.ROTINA);
            throw new AssertionError("Deveria ter lançado AnimalNaoEncontradoException.");
        } catch (AnimalNaoEncontradoException ok) {
        }
    }

    private static void testarTransicaoInvalida() {
        Animal a = new Animal(1L, "Rex", "Cachorro", "Vira-lata",
            LocalDate.of(2021, 1, 1), "Ana");
        Veterinario v = new Veterinario(1L, "Dr. Lucas", "CRMV 999", "Geral");
        Consulta c = new Consulta(1L, a, v, LocalDate.now(),
            LocalTime.of(10, 0), TipoConsulta.ROTINA);
        c.cancelar();

        try {
            c.realizar("não pode!");
            throw new AssertionError("Deveria ter lançado IllegalStateException.");
        } catch (IllegalStateException ok) {
        }
    }

    private static void testarCancelamentoLiberaVeterinario() {
        FakeAnimalRepositorio animaisRepo = new FakeAnimalRepositorio();
        FakeVeterinarioRepositorio vetsRepo = new FakeVeterinarioRepositorio();
        FakeConsultaRepositorio consultasRepo = new FakeConsultaRepositorio();
        FakeNotificacao notif = new FakeNotificacao();

        animaisRepo.salvar(new Animal(1L, "Rex", "Cachorro", "Vira-lata",
            LocalDate.of(2021, 1, 1), "Ana"));
        Veterinario v = new Veterinario(1L, "Dr. Lucas", "CRMV 999", "Geral");
        vetsRepo.salvar(v);

        PortaAgendaConsulta agenda = new ServicoAgendaConsulta(
            animaisRepo, vetsRepo, consultasRepo, notif);

        Consulta c = agenda.agendarConsulta(1L, 1L,
            LocalDate.now(), LocalTime.of(10, 0), TipoConsulta.ROTINA);
        agenda.cancelarConsulta(c.getId());

        if (!v.estaDisponivel()) {
            throw new AssertionError("Veterinário deveria estar DISPONIVEL após cancelamento.");
        }
    }

    static class FakeAnimalRepositorio implements PortaAnimalRepositorio {
        private final Map<Long, Animal> store = new HashMap<>();
        @Override public void salvar(Animal a) { store.put(a.getId(), a); }
        @Override public Optional<Animal> buscarPorId(Long id) { return Optional.ofNullable(store.get(id)); }
        @Override public List<Animal> listarPorTutor(String tutor) { return new ArrayList<>(); }
        @Override public List<Animal> listarTodos() { return new ArrayList<>(store.values()); }
        @Override public void remover(Long id) { store.remove(id); }
    }

    static class FakeVeterinarioRepositorio implements PortaVeterinarioRepositorio {
        private final Map<Long, Veterinario> store = new HashMap<>();
        @Override public void salvar(Veterinario v) { store.put(v.getId(), v); }
        @Override public Optional<Veterinario> buscarPorId(Long id) { return Optional.ofNullable(store.get(id)); }
        @Override public List<Veterinario> buscarDisponiveis() { return new ArrayList<>(); }
        @Override public List<Veterinario> buscarPorEspecialidade(String e) { return new ArrayList<>(); }
    }

    static class FakeConsultaRepositorio implements PortaConsultaRepositorio {
        private final Map<Long, Consulta> store = new HashMap<>();
        private long proximoId = 1L;
        @Override public void salvar(Consulta c) {
            if (c.getId() == null) c.setId(proximoId++);
            store.put(c.getId(), c);
        }
        @Override public Optional<Consulta> buscarPorId(Long id) { return Optional.ofNullable(store.get(id)); }
        @Override public List<Consulta> buscarPorAnimal(Long animalId) { return new ArrayList<>(); }
        @Override public List<Consulta> buscarPorVeterinario(Long vetId) { return new ArrayList<>(); }
        @Override public List<Consulta> listarAgendadas() { return new ArrayList<>(); }
    }

    static class FakeNotificacao implements PortaNotificacaoTutor {
        @Override public void notificarAgendamento(String tutor, Animal a, Consulta c) { }
        @Override public void notificarCancelamento(String tutor, Animal a, String motivo) { }
    }
}
