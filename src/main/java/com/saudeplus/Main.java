package main.java.com.saudeplus;

import main.java.com.saudeplus.banco.ConexaoBanco;
import main.java.com.saudeplus.dao.LembreteDAO;
import main.java.com.saudeplus.dao.MedicacaoDAO;
import main.java.com.saudeplus.dao.UsuarioDAO;
import main.java.com.saudeplus.modelo.Lembrete;
import main.java.com.saudeplus.modelo.LembreteMedicacao;
import main.java.com.saudeplus.modelo.Medicacao;
import main.java.com.saudeplus.modelo.Usuario;

import java.sql.SQLException;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

/**
 * Classe principal — login unificado, checklist de lembretes no menu principal,
 * cadastro de medicamentos com frequencia e multiplos horarios, relatorio mensal.
 */
public class Main {

    private static final Scanner      scanner      = new Scanner(System.in);
    private static final UsuarioDAO   usuarioDAO   = new UsuarioDAO();
    private static final MedicacaoDAO medicacaoDAO = new MedicacaoDAO();
    private static final LembreteDAO  lembreteDAO  = new LembreteDAO();

    private static final DateTimeFormatter FMT_DT  = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final DateTimeFormatter FMT_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private static final String[] MESES_PT = {
        "Janeiro", "Fevereiro", "Marco", "Abril", "Maio", "Junho",
        "Julho", "Agosto", "Setembro", "Outubro", "Novembro", "Dezembro"
    };

    private static final String[] ESPECIALIDADES = {
        "Cardiologista", "Oftalmologista", "Neurologista",
        "Ortopedista", "Clinico Geral", "Sem indicacao"
    };

    public static void main(String[] args) {
        try {
            ConexaoBanco.inicializarEstrutura();
        } catch (SQLException e) {
            System.err.println("Erro ao conectar ao banco de dados: " + e.getMessage());
            System.err.println("Verifique as configuracoes em banco/ConexaoBanco.java");
            return;
        }
        menuInicial();
        scanner.close();
    }

    // =========================================================================
    // UTILITARIOS DE TELA
    // =========================================================================

    private static void limparTela() {
        System.out.print("\033[H\033[2J");
        System.out.flush();
    }

    private static void cabecalhoLogin() {
        System.out.println();
        System.out.println("  +======================================+");
        System.out.println("  |           ** SAUDE+ **               |");
        System.out.println("  |   Sistema de Lembretes Medicos       |");
        System.out.println("  +======================================+");
        System.out.println();
    }

    private static void cabecalhoMenu(String nomeUsuario) {
        System.out.println();
        System.out.println("  +======================================+");
        System.out.println("  |           ** SAUDE+ **               |");
        System.out.println("  |   Sistema de Lembretes Medicos       |");
        System.out.println("  +======================================+");
        System.out.printf( "  |  Ola, %-32s|%n", nomeUsuario + "!");
        System.out.println("  +--------------------------------------+");
        System.out.println();
    }

    private static void cabecalho(String linha) {
        System.out.println("  +----- SAUDE+ -------------------------+");
        System.out.println("  | " + String.format("%-38s", linha) + "|");
        System.out.println("  +--------------------------------------+");
        System.out.println();
    }

    // =========================================================================
    // MENU INICIAL — LOGIN UNIFICADO
    // =========================================================================

    private static void menuInicial() {
        while (true) {
            limparTela();
            cabecalhoLogin();
            System.out.print("  Informe seu CPF: ");
            String cpf = scanner.nextLine().trim();

            Usuario encontrado = null;
            try {
                encontrado = usuarioDAO.buscarPorCpf(cpf);
            } catch (SQLException e) {
                System.out.println("\n  Erro ao acessar o banco: " + e.getMessage());
                System.out.println("  Pressione ENTER para tentar novamente.");
                scanner.nextLine();
                continue;
            }

            if (encontrado != null) {
                System.out.print("  Senha: ");
                String senha = scanner.nextLine().trim();
                if (encontrado.getSenha().equals(senha)) {
                    try {
                        carregarDadosUsuario(encontrado);
                    } catch (SQLException e) {
                        System.out.println("\n  Aviso: nao foi possivel carregar todos os dados: "
                                + e.getMessage());
                    }
                    menuPrincipal(encontrado);
                } else {
                    System.out.println("\n  Senha incorreta. Pressione ENTER para tentar novamente.");
                    scanner.nextLine();
                }
            } else {
                System.out.println("  CPF nao encontrado.");
                System.out.print("  Deseja se cadastrar? (s/n): ");
                if (scanner.nextLine().trim().equalsIgnoreCase("s")) {
                    System.out.print("  Nome completo: ");
                    String nome = scanner.nextLine().trim();
                    System.out.print("  Senha: ");
                    String senha = scanner.nextLine().trim();
                    Usuario novo = new Usuario(0, nome, cpf, senha);
                    try {
                        usuarioDAO.inserir(novo);
                        System.out.println("\n  Cadastro realizado! Bem-vindo(a), " + nome + "!");
                        System.out.println("  Pressione ENTER para continuar.");
                        scanner.nextLine();
                        menuPrincipal(novo);
                    } catch (SQLException e) {
                        System.out.println("\n  Erro ao cadastrar: " + e.getMessage());
                        System.out.println("  Pressione ENTER para continuar.");
                        scanner.nextLine();
                    }
                }
            }
        }
    }

    // =========================================================================
    // CARREGAR DADOS DO USUARIO DO BANCO
    // =========================================================================

    private static void carregarDadosUsuario(Usuario usuario) throws SQLException {
        List<Medicacao> medicacoes = medicacaoDAO.listarPorPaciente(usuario.getIdPaciente());
        usuario.setMedicacoes(medicacoes);

        List<Lembrete> lembretes = lembreteDAO.listarAvulsosPorPaciente(usuario.getIdPaciente());
        usuario.getLembretesAvulsos().addAll(lembretes);
    }

    // =========================================================================
    // MENU PRINCIPAL — CHECKLIST + ACOES
    // =========================================================================

    private static void menuPrincipal(Usuario usuario) {
        while (true) {
            limparTela();
            cabecalhoMenu(usuario.getNome());

            // --- Competencia ---
            LocalDate hoje = LocalDate.now();
            String competencia = MESES_PT[hoje.getMonthValue() - 1] + " de " + hoje.getYear();
            System.out.println("  Competencia: " + competencia);
            System.out.println();

            // --- Checklist de lembretes do mes atual, agrupados por especialidade ---
            List<Lembrete> todos = lembretesMesAtual(usuario, hoje);
            Map<String, List<Lembrete>> grupos = agruparPorEspecialidade(todos);

            int numeracao = 1;
            // Guarda a ordem global para indexacao pelo numero
            List<Lembrete> ordenados = new ArrayList<>();

            if (grupos.isEmpty()) {
                System.out.println("  Nenhum lembrete cadastrado para este mes.");
                System.out.println();
            } else {
                for (Map.Entry<String, List<Lembrete>> entry : grupos.entrySet()) {
                    System.out.println("  >> " + entry.getKey());
                    numeracao = imprimirGrade(entry.getValue(), numeracao, ordenados);
                }
            }

            // --- Rodape de acoes ---
            System.out.println("  " + "=".repeat(56));
            System.out.println("  [numero] Marcar / desmarcar lembrete");
            System.out.println("  [N] Novo medicamento    [R] Relatorio mensal");
            System.out.println("  [L] Limpar dados        [S] Sair");
            System.out.println();
            System.out.print("  Opcao: ");

            String entrada = scanner.nextLine().trim();

            if ("S".equalsIgnoreCase(entrada)) {
                System.out.println("\n  Ate logo!");
                return;
            }

            if ("N".equalsIgnoreCase(entrada)) {
                cadastrarMedicamento(usuario);
                continue;
            }

            if ("R".equalsIgnoreCase(entrada)) {
                relatorioMensal(usuario);
                continue;
            }

            if ("L".equalsIgnoreCase(entrada)) {
                limparDados(usuario);
                continue;
            }

            // Numero: toggle lembrete
            try {
                int idx = Integer.parseInt(entrada) - 1;
                if (idx >= 0 && idx < ordenados.size()) {
                    Lembrete l = ordenados.get(idx);
                    if ("CONCLUIDO".equals(l.getStatus())) {
                        l.setStatus("PENDENTE");
                    } else {
                        l.concluir();
                    }
                    try {
                        lembreteDAO.atualizarStatus(l.getIdLembrete(), l.getStatus());
                    } catch (SQLException e) {
                        System.out.println("  Erro ao atualizar status: " + e.getMessage());
                        System.out.println("  Pressione ENTER.");
                        scanner.nextLine();
                    }
                    // loop recomeça e re-renderiza o checklist
                } else {
                    System.out.println("  Numero invalido. Pressione ENTER.");
                    scanner.nextLine();
                }
            } catch (NumberFormatException e) {
                System.out.println("  Opcao invalida. Pressione ENTER.");
                scanner.nextLine();
            }
        }
    }

    // =========================================================================
    // HELPERS DO CHECKLIST
    // =========================================================================

    /** Retorna lembretes do mes/ano de referencia. */
    private static List<Lembrete> lembretesMesAtual(Usuario usuario, LocalDate ref) {
        List<Lembrete> resultado = new ArrayList<>();
        for (Lembrete l : usuario.getLembretesAvulsos()) {
            if (l.getDataHora() != null
                    && l.getDataHora().getMonthValue() == ref.getMonthValue()
                    && l.getDataHora().getYear() == ref.getYear()) {
                resultado.add(l);
            }
        }
        return resultado;
    }

    /** Agrupa lembretes pela especialidade do medicamento associado. */
    private static Map<String, List<Lembrete>> agruparPorEspecialidade(List<Lembrete> lembretes) {
        Map<String, List<Lembrete>> mapa = new LinkedHashMap<>();
        for (Lembrete l : lembretes) {
            String grupo = "Sem indicacao";
            if (l instanceof LembreteMedicacao) {
                Medicacao med = ((LembreteMedicacao) l).getMedicacao();
                if (med != null && med.getEspecialidade() != null
                        && !med.getEspecialidade().isBlank()) {
                    grupo = med.getEspecialidade();
                }
            }
            mapa.computeIfAbsent(grupo, k -> new ArrayList<>()).add(l);
        }
        return mapa;
    }

    /** Formata um LocalDateTime como data relativa ao dia de hoje. */
    private static String formatarDataRelativa(LocalDateTime dataHora) {
        if (dataHora == null) return "N/A";
        LocalDate hoje = LocalDate.now();
        LocalDate data = dataHora.toLocalDate();
        String hora = dataHora.format(DateTimeFormatter.ofPattern("HH:mm"));
        long dias = ChronoUnit.DAYS.between(hoje, data);
        if (dias == 0)  return "Hoje as " + hora;
        if (dias == -1) return "Ontem as " + hora;
        if (dias == 1)  return "Amanha as " + hora;
        String diaSemana = nomeDiaSemana(data.getDayOfWeek());
        if (dias > 1 && dias <= 6)  return diaSemana + " as " + hora;
        if (dias < -1 && dias >= -6) return diaSemana + " passado as " + hora;
        return data.format(DateTimeFormatter.ofPattern("dd/MM")) + " as " + hora;
    }

    /** Retorna o nome do dia da semana em portugues. */
    private static String nomeDiaSemana(DayOfWeek dow) {
        switch (dow) {
            case MONDAY:    return "Segunda";
            case TUESDAY:   return "Terca";
            case WEDNESDAY: return "Quarta";
            case THURSDAY:  return "Quinta";
            case FRIDAY:    return "Sexta";
            case SATURDAY:  return "Sabado";
            default:        return "Domingo";
        }
    }

    /**
     * Imprime lembretes em grade de 3 colunas. Adiciona cada lembrete a ordenados
     * e retorna o proximo numero de sequencia.
     */
    private static int imprimirGrade(List<Lembrete> lembretes, int numBase, List<Lembrete> ordenados) {
        final int COLS  = 3;
        final int INNER = 20; // chars internos de cada celula
        String borda = "+" + "-".repeat(INNER + 2) + "+"; // 24 chars totais

        for (int i = 0; i < lembretes.size(); i += COLS) {
            int count = Math.min(COLS, lembretes.size() - i);

            StringBuilder linTop = new StringBuilder("  ");
            StringBuilder linLn1 = new StringBuilder("  ");
            StringBuilder linLn2 = new StringBuilder("  ");
            StringBuilder linBot = new StringBuilder("  ");

            for (int c = 0; c < count; c++) {
                if (c > 0) {
                    linTop.append(" ");
                    linLn1.append(" ");
                    linLn2.append(" ");
                    linBot.append(" ");
                }
                Lembrete l = lembretes.get(i + c);
                int num = numBase + i + c;
                ordenados.add(l);

                String marcador = "CONCLUIDO".equals(l.getStatus()) ? "[x]" : "[ ]";
                String prefixo  = marcador + " " + num + ". ";
                int    espNome  = INNER - prefixo.length();
                String nome     = l.getDescricao();
                if (nome.length() > espNome) nome = nome.substring(0, espNome - 1) + ".";
                String linha1   = prefixo + String.format("%-" + espNome + "s", nome);

                String data = formatarDataRelativa(l.getDataHora());
                if (data.length() > INNER) data = data.substring(0, INNER);
                String linha2 = String.format("%-" + INNER + "s", data);

                linTop.append(borda);
                linLn1.append("| ").append(linha1).append(" |");
                linLn2.append("| ").append(linha2).append(" |");
                linBot.append(borda);
            }

            System.out.println(linTop);
            System.out.println(linLn1);
            System.out.println(linLn2);
            System.out.println(linBot);
        }
        System.out.println();
        return numBase + lembretes.size();
    }

    // =========================================================================
    // CADASTRAR MEDICAMENTO
    // =========================================================================

    private static void cadastrarMedicamento(Usuario usuario) {
        limparTela();
        cabecalho("NOVO MEDICAMENTO");

        System.out.print("  Nome do medicamento: ");
        String nome = scanner.nextLine().trim();
        if (nome.isEmpty()) return;

        // Especialidade
        System.out.println();
        System.out.println("  Indicacao medica:");
        for (int i = 0; i < ESPECIALIDADES.length; i++) {
            System.out.printf("    %d. %s%n", i + 1, ESPECIALIDADES[i]);
        }
        System.out.printf("    %d. Outra (digitar)%n", ESPECIALIDADES.length + 1);
        System.out.print("  Opcao: ");
        int opEsp = lerInteiro(1, ESPECIALIDADES.length + 1);
        String especialidade;
        if (opEsp <= ESPECIALIDADES.length) {
            especialidade = ESPECIALIDADES[opEsp - 1];
        } else {
            System.out.print("  Especialidade: ");
            especialidade = scanner.nextLine().trim();
        }

        // Frequencia — perguntas conversacionais
        System.out.println();
        System.out.println("  Voce toma esse medicamento:");
        System.out.println("    1. Todo dia   (Diariamente)");
        System.out.println("    2. Toda semana (Semanalmente)");
        System.out.println("    3. Todo mes   (Mensalmente)");
        System.out.println("    4. Uso unico  (Apenas uma vez)");
        System.out.print("  Opcao: ");
        int opFreq = lerInteiro(1, 4);
        String frequenciaUnidade;
        String labelUnidade;
        switch (opFreq) {
            case 2:  frequenciaUnidade = Medicacao.SEMANAL; labelUnidade = "semanas"; break;
            case 3:  frequenciaUnidade = Medicacao.MENSAL;  labelUnidade = "meses";   break;
            case 4:  frequenciaUnidade = Medicacao.UNICO;   labelUnidade = null;       break;
            default: frequenciaUnidade = Medicacao.DIARIA;  labelUnidade = "dias";
        }

        int intervalo = 1;
        if (labelUnidade != null) {
            System.out.print("  A cada quantos " + labelUnidade + "? (ENTER para 1): ");
            String entradaIntervalo = scanner.nextLine().trim();
            if (!entradaIntervalo.isEmpty()) {
                try {
                    intervalo = Math.max(1, Integer.parseInt(entradaIntervalo));
                } catch (NumberFormatException ignore) {}
            }
        }

        // Horarios
        System.out.println();
        System.out.println("  Informe os horarios de uso do medicamento (formato HH:mm).");
        System.out.println("  Voce pode cadastrar ate 5 horarios. Deixe em branco para encerrar.");
        String[] nomesHorario = {"Primeiro horario", "Segundo horario", "Terceiro horario",
                                 "Quarto horario",   "Quinto horario"};
        List<LocalTime> horarios = new ArrayList<>();
        for (int i = 0; i < 5; i++) {
            System.out.print("  " + nomesHorario[i] + ": ");
            String entrada = scanner.nextLine().trim();
            if (entrada.isEmpty()) {
                if (horarios.isEmpty()) {
                    System.out.println("  Informe ao menos um horario.");
                    i--;
                }
                break;
            }
            try {
                LocalTime t = LocalTime.parse(entrada, DateTimeFormatter.ofPattern("HH:mm"));
                horarios.add(t);
            } catch (DateTimeParseException e) {
                System.out.println("  Formato invalido. Use HH:mm (ex: 08:00).");
                i--;
            }
        }

        LocalDate dataInicio = LocalDate.now();

        Medicacao med = new Medicacao(0, nome, especialidade,
                frequenciaUnidade, intervalo, dataInicio);
        med.setHorarios(horarios);

        try {
            medicacaoDAO.inserir(med, usuario.getIdPaciente());
        } catch (SQLException e) {
            System.out.println("\n  Erro ao salvar medicamento: " + e.getMessage());
            System.out.println("  Pressione ENTER para continuar.");
            scanner.nextLine();
            return;
        }

        usuario.adicionarMedicacao(med);

        int gerados = gerarEInserirLembretes(usuario, med);
        System.out.println();
        System.out.printf("  Medicamento '%s' cadastrado com sucesso!%n", nome);
        System.out.printf("  Lembretes gerados para este mes: %d%n", gerados);
    }

    // =========================================================================
    // GERACAO DE LEMBRETES
    // =========================================================================

    /**
     * Gera e insere no banco os lembretes para o mes corrente com base
     * na frequencia e horarios da medicacao. Retorna o total gerado.
     */
    private static int gerarEInserirLembretes(Usuario usuario, Medicacao med) {
        LocalDate hoje   = LocalDate.now();
        LocalDate fimMes = hoje.withDayOfMonth(hoje.lengthOfMonth());
        LocalDate data   = med.getDataInicio().isBefore(hoje) ? hoje : med.getDataInicio();

        // Uso unico: gera apenas um lembrete no dia de inicio com o primeiro horario
        if (Medicacao.UNICO.equals(med.getFrequenciaUnidade())) {
            if (!med.getHorarios().isEmpty()) {
                LocalDateTime dataHora = LocalDateTime.of(data, med.getHorarios().get(0));
                LembreteMedicacao lembrete = new LembreteMedicacao(0, dataHora, med);
                try {
                    lembreteDAO.inserir(lembrete, usuario.getIdPaciente());
                    usuario.getLembretesAvulsos().add(lembrete);
                } catch (SQLException e) { /* ignora */ }
            }
            return 1;
        }

        int count = 0;
        while (!data.isAfter(fimMes)) {
            for (LocalTime horario : med.getHorarios()) {
                LocalDateTime dataHora = LocalDateTime.of(data, horario);
                LembreteMedicacao lembrete = new LembreteMedicacao(0, dataHora, med);
                try {
                    lembreteDAO.inserir(lembrete, usuario.getIdPaciente());
                    usuario.getLembretesAvulsos().add(lembrete);
                    count++;
                } catch (SQLException e) {
                    // Continua tentando os demais horarios
                }
            }
            switch (med.getFrequenciaUnidade()) {
                case Medicacao.DIARIA:  data = data.plusDays(med.getFrequenciaIntervalo());   break;
                case Medicacao.SEMANAL: data = data.plusWeeks(med.getFrequenciaIntervalo());  break;
                case Medicacao.MENSAL:  data = data.plusMonths(med.getFrequenciaIntervalo()); break;
                default: data = fimMes.plusDays(1); // sai do loop
            }
        }
        return count;
    }

    // =========================================================================
    // RELATORIO MENSAL
    // =========================================================================

    private static void relatorioMensal(Usuario usuario) {
        limparTela();
        LocalDate hoje = LocalDate.now();
        String[] MESES = {
            "", "Janeiro", "Fevereiro", "Marco", "Abril", "Maio", "Junho",
            "Julho", "Agosto", "Setembro", "Outubro", "Novembro", "Dezembro"
        };
        String titulo = "RELATORIO MENSAL — " + MESES[hoje.getMonthValue()] + "/" + hoje.getYear();

        System.out.println();
        System.out.println("  +======================================+");
        System.out.println("  | " + String.format("%-38s", titulo) + "|");
        System.out.println("  +======================================+");
        System.out.println();

        List<Medicacao> medicacoes = usuario.getMedicacoes();
        if (medicacoes.isEmpty()) {
            System.out.println("  Nenhum medicamento cadastrado.");
        } else {
            // Agrupar medicacoes por especialidade
            Map<String, List<Medicacao>> grupos = new LinkedHashMap<>();
            for (Medicacao med : medicacoes) {
                String grupo = (med.getEspecialidade() == null || med.getEspecialidade().isBlank())
                        ? "Sem indicacao" : med.getEspecialidade();
                grupos.computeIfAbsent(grupo, k -> new ArrayList<>()).add(med);
            }

            for (Map.Entry<String, List<Medicacao>> entry : grupos.entrySet()) {
                System.out.println("  >> " + entry.getKey());
                System.out.println("  " + "-".repeat(54));
                for (Medicacao med : entry.getValue()) {
                    // Contar lembretes do mes para esta medicacao
                    int total = 0, concluidos = 0, pendentes = 0;
                    for (Lembrete l : usuario.getLembretesAvulsos()) {
                        if (!(l instanceof LembreteMedicacao)) continue;
                        Medicacao lMed = ((LembreteMedicacao) l).getMedicacao();
                        if (lMed == null || lMed.getIdMedicacao() != med.getIdMedicacao()) continue;
                        if (l.getDataHora() == null) continue;
                        if (l.getDataHora().getMonthValue() != hoje.getMonthValue()
                                || l.getDataHora().getYear() != hoje.getYear()) continue;
                        total++;
                        if ("CONCLUIDO".equals(l.getStatus())) concluidos++;
                        else pendentes++;
                    }

                    System.out.printf("  %s%n", med.getNomeRemedio());
                    System.out.printf("    Frequencia : %s%n", med.getFrequenciaDescricao());
                    System.out.printf("    Horarios   : %s%n", med.getHorariosFormatados());
                    System.out.printf("    Lembretes  : %d total  |  %d concluidos  |  %d pendentes%n",
                            total, concluidos, pendentes);
                    System.out.println();
                }
            }
        }

        System.out.println("  " + "=".repeat(54));
        System.out.println("  Pressione ENTER para voltar.");
        scanner.nextLine();
    }

    // =========================================================================
    // LIMPAR DADOS
    // =========================================================================

    private static void limparDados(Usuario usuario) {
        limparTela();
        cabecalho("LIMPAR DADOS");
        System.out.println("  Isso vai remover TODOS os medicamentos e lembretes cadastrados.");
        System.out.print("  Confirma? (s/n): ");
        if (!scanner.nextLine().trim().equalsIgnoreCase("s")) return;

        try {
            lembreteDAO.deletarPorPaciente(usuario.getIdPaciente());
            medicacaoDAO.deletarPorPaciente(usuario.getIdPaciente());
        } catch (SQLException e) {
            System.out.println("  Erro ao limpar dados: " + e.getMessage());
            System.out.println("  Pressione ENTER.");
            scanner.nextLine();
            return;
        }

        usuario.getMedicacoes().clear();
        usuario.getLembretesAvulsos().clear();
        System.out.println("  Dados removidos com sucesso.");
        System.out.println("  Pressione ENTER para continuar.");
        scanner.nextLine();
    }

    // =========================================================================
    // UTILITARIOS DE LEITURA
    // =========================================================================

    private static LocalDate lerData(String mensagem) {
        while (true) {
            System.out.print(mensagem);
            try {
                return LocalDate.parse(scanner.nextLine().trim(), FMT_DATA);
            } catch (DateTimeParseException e) {
                System.out.println("  Formato invalido. Use dd/MM/yyyy.");
            }
        }
    }

    /** Le um inteiro dentro do intervalo [min, max] (inclusivo). */
    private static int lerInteiro(int min, int max) {
        while (true) {
            try {
                int v = Integer.parseInt(scanner.nextLine().trim());
                if (v >= min && v <= max) return v;
                System.out.printf("  Informe um numero entre %d e %d: ", min, max);
            } catch (NumberFormatException e) {
                System.out.print("  Valor invalido. Tente novamente: ");
            }
        }
    }
}