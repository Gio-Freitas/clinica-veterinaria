# Clínica Veterinária — Arquitetura Hexagonal

Atividade prática de Análise e Desenvolvimento de Sistemas (PUC Goiás).
Sistema em Java puro aplicando Ports and Adapters.

## Como compilar e rodar

A partir da pasta `src/`:

```bash
find . -name "*.java" > sources.txt
javac -d ../out @sources.txt
java -cp ../out com.clinica.apresentacao.Main
```

Testes opcionais com fakes:

```bash
java -ea -cp ../out com.clinica.test.TestesDominio
```

Requer Java 11+.

## Decisões arquiteturais

- O pacote `dominio` não importa nada de `infraestrutura` nem de `apresentacao`. As regras de negócio (transições de estado, validações) ficam nas próprias entidades, não no serviço.
- O `ServicoAgendaConsulta` depende apenas das 4 portas (interfaces), recebidas via construtor. Trocar adaptador é só passar outra implementação no `Main`.
- Repositórios usam `HashMap` em memória. Notificação tem dois adaptadores: console e CSV — escolhidos no `Main`, sem mexer no domínio.

## Portas e adaptadores

| Porta | Adaptador |
|-------|-----------|
| `PortaAgendaConsulta` (entrada) | `ServicoAgendaConsulta` |
| `PortaAnimalRepositorio` | `AnimalRepositorioMemoria` |
| `PortaVeterinarioRepositorio` | `VeterinarioRepositorioMemoria` |
| `PortaConsultaRepositorio` | `ConsultaRepositorioMemoria` |
| `PortaNotificacaoTutor` | `NotificacaoConsole` e `NotificacaoCsv` |
