package main.java.com.saudeplus;

import main.java.com.saudeplus.banco.ConexaoBanco;
import main.java.com.saudeplus.dao.LembreteDAO;
import main.java.com.saudeplus.dao.MedicacaoDAO;
import main.java.com.saudeplus.dao.TratamentoDAO;
import main.java.com.saudeplus.dao.UsuarioDAO;
import main.java.com.saudeplus.modelo.Lembrete;
import main.java.com.saudeplus.modelo.LembreteMedicacao;
import main.java.com.saudeplus.modelo.LembreteTratamento;
import main.java.com.saudeplus.modelo.Medicacao;
import main.java.com.saudeplus.modelo.Tratamento;
import main.java.com.saudeplus.modelo.Usuario;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * Classe principal interativa — login unificado, menu simplificado,
 * limpeza de tela e navegação com Scanner.
 */
public class Main {

    private static final Scanner       scanner       = new Scanner(System.in);
    private static final UsuarioDAO    usuarioDAO    = new UsuarioDAO();
    private static final TratamentoDAO tratamentoDAO = new TratamentoDAO();
    private static final MedicacaoDAO  medicacaoDAO  = new MedicacaoDAO();
    private static final LembreteDAO   lembreteDAO   = new LembreteDAO();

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
    // UTILITARIO: LIMPAR TELA
    // =========================================================================

    private static void limparTela() {
        System.out.print("\033[H\033[2J");
        System.out.flush();
    }

    /** Header genérico para seções internas (cadastros). */
    private static void cabecalho(String linha) {
        System.out.println("  +----- SAUDE+ -------------------------+");
        System.out.println("  | " + String.format("%-38s", linha) + "|");
        System.out.println("  +--------------------------------------+");
        System.out.println();
    }

    /** Header principal com branding SAUDE+ e nome do usuário. */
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

    /** Header da tela de login. */
    private static void cabecalhoLogin() {
        System.out.println();
        System.out.println("  +======================================+");
        System.out.println("  |           ** SAUDE+ **               |");
        System.out.println("  |   Sistema de Lembretes Medicos       |");
        System.out.println("  +======================================+");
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
                        System.out.println("\n  Aviso: nao foi possivel carregar todos os dados: " + e.getMessage());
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
        List<Tratamento> tratamentos = tratamentoDAO.listarPorPaciente(usuario);
        for (Tratamento t : tratamentos) {
            t.setMedicacoes(medicacaoDAO.listarPorTratamento(t.getIdTratamento()));
            List<Lembrete> lembretes = lembreteDAO.listarPorTratamento(t.getIdTratamento());
            for (Lembrete l : lembretes) {
                if (l instanceof LembreteTratamento) {
                    ((LembreteTratamento) l).setTratamento(t);
                }
            }
            t.setLembretes(lembretes);
        }
        usuario.setTratamentos(tratamentos);
        List<Lembrete> avulsos = lembreteDAO.listarAvulsosPorPaciente(usuario.getIdPaciente());
        usuario.getLembretesAvulsos().addAll(avulsos);
    }

    // =========================================================================
    // MENU PRINCIPAL
    // =========================================================================

    private static void menuPrincipal(Usuario usuario) {
        while (true) {
            limparTela();
            cabecalhoMenu(usuario.getNome());
            System.out.println("  1. Cadastrar Tratamento");
            System.out.println("  2. Cadastrar Medicamento");
            System.out.println("  3. Consultar Lembretes");
            System.out.println("  0. Logout");
            System.out.println();
            System.out.print("  Opcao: ");

            switch (scanner.nextLine().trim()) {
                case "1": cadastrarTratamento(usuario);  break;
                case "2": cadastrarMedicamento(usuario); break;
                case "3": consultarLembretes(usuario);   break;
                case "0":
                    System.out.println("\n  Logout realizado. Ate logo!");
                    return;
                default:
                    System.out.println("  Opcao invalida. Pressione ENTER.");
                    scanner.nextLine();
            }
        }
    }

    // =========================================================================
    // CADASTRAR TRATAMENTO
    // =========================================================================

    private static void cadastrarTratamento(Usuario usuario) {
        while (true) {
            limparTela();
            cabecalho("CADASTRAR TRATAMENTO");

            System.out.print("  Tipo de doenca: ");
            String doenca = scanner.nextLine().trim();
            LocalDate dataInicio = lerData("  Data de inicio (dd/MM/yyyy): ");
            LocalDate dataFim    = lerData("  Data de fim    (dd/MM/yyyy): ");

            if (!dataFim.isAfter(dataInicio)) {
                System.out.println("  Erro: data de fim deve ser posterior ao inicio.");
            } else {
                Tratamento t = new Tratamento(0, doenca, dataInicio, dataFim, usuario);
                try {
                    tratamentoDAO.inserir(t);
                } catch (SQLException e) {
                    System.out.println("  Erro ao salvar tratamento: " + e.getMessage());
                    System.out.println("  Pressione ENTER para continuar.");
                    scanner.nextLine();
                    continue;
                }
                usuario.adicionarTratamento(t);
                System.out.println("\n  Tratamento '" + doenca + "' cadastrado com sucesso!");

                System.out.print("  Deseja cadastrar um medicamento para este tratamento? (s/n): ");
                if (scanner.nextLine().trim().equalsIgnoreCase("s")) {
                    cadastrarMedicamentoPara(usuario, t);
                }
            }

            System.out.print("\n  Deseja voltar ao menu principal? (s/n): ");
            if (scanner.nextLine().trim().equalsIgnoreCase("s")) return;
        }
    }

    // =========================================================================
    // CADASTRAR MEDICAMENTO
    // =========================================================================

    private static void cadastrarMedicamento(Usuario usuario) {
        while (true) {
            limparTela();
            cabecalho("CADASTRAR MEDICAMENTO");

            Tratamento tratamento = null;
            System.out.print("  Deseja vincular a um tratamento? (s/n): ");
            if (scanner.nextLine().trim().equalsIgnoreCase("s")) {
                tratamento = selecionarTratamento(usuario);
                if (tratamento == null) {
                    System.out.print("\n  Deseja voltar ao menu principal? (s/n): ");
                    if (scanner.nextLine().trim().equalsIgnoreCase("s")) return;
                    continue;
                }
            }

            coletarECadastrarMedicamento(usuario, tratamento);

            System.out.print("\n  Deseja voltar ao menu principal? (s/n): ");
            if (scanner.nextLine().trim().equalsIgnoreCase("s")) return;
        }
    }

    /** Cadastra um medicamento para um tratamento pre-selecionado (chamado apos criar tratamento). */
    private static void cadastrarMedicamentoPara(Usuario usuario, Tratamento tratamento) {
        while (true) {
            limparTela();
            cabecalho("CADASTRAR MEDICAMENTO");
            System.out.println("  Tratamento: " + tratamento.getTipoDoenca());
            System.out.println();

            coletarECadastrarMedicamento(usuario, tratamento);

            System.out.print("\n  Deseja adicionar outro medicamento? (s/n): ");
            if (!scanner.nextLine().trim().equalsIgnoreCase("s")) return;
        }
    }

    /** Coleta dados do medicamento, cria Medicacao e LembreteMedicacao. */
    private static void coletarECadastrarMedicamento(Usuario usuario, Tratamento tratamento) {
        System.out.print("  Nome do medicamento: ");
        String nome = scanner.nextLine().trim();
        System.out.print("  Dosagem (ex: 50mg): ");
        String dosagem = scanner.nextLine().trim();
        LocalDate data = lerData("  Data de uso (dd/MM/yyyy): ");
        LocalTime hora = lerHorario("  Horario de uso (HH:mm): ");
        LocalDateTime dataHora = LocalDateTime.of(data, hora);

        Medicacao med = new Medicacao(0, nome, dosagem, dataHora);
        Integer idTratamento = tratamento != null ? tratamento.getIdTratamento() : null;
        try {
            medicacaoDAO.inserir(med, idTratamento);
        } catch (SQLException e) {
            System.out.println("\n  Erro ao salvar medicamento: " + e.getMessage());
            System.out.println("  Pressione ENTER para continuar.");
            scanner.nextLine();
            return;
        }

        LembreteMedicacao lembrete = new LembreteMedicacao(0, dataHora, med);
        Integer idPaciente = tratamento != null ? null : usuario.getIdPaciente();
        try {
            lembreteDAO.inserir(lembrete, idTratamento, idPaciente);
        } catch (SQLException e) {
            System.out.println("\n  Erro ao salvar lembrete: " + e.getMessage());
            System.out.println("  Pressione ENTER para continuar.");
            scanner.nextLine();
            return;
        }

        if (tratamento != null) {
            tratamento.adicionarMedicacao(med);
            tratamento.adicionarLembrete(lembrete);
            System.out.println("\n  Medicamento '" + nome + "' adicionado ao tratamento '"
                    + tratamento.getTipoDoenca() + "'.");
        } else {
            usuario.adicionarLembreteAvulso(lembrete);
            System.out.println("\n  Medicamento '" + nome + "' cadastrado sem tratamento.");
        }
        System.out.println("  Lembrete criado para "
                + dataHora.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")) + ".");
    }

    // =========================================================================
    // CONSULTAR LEMBRETES
    // =========================================================================

    private static void consultarLembretes(Usuario usuario) {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

        while (true) {
            limparTela();
            cabecalho("CONSULTAR LEMBRETES");

            // Monta lista plana de lembretes com seus grupos
            List<Lembrete> todos  = new ArrayList<>();
            List<String>   grupos = new ArrayList<>();

            for (Tratamento t : usuario.getTratamentos()) {
                for (Lembrete l : t.getLembretes()) {
                    todos.add(l);
                    grupos.add(t.getTipoDoenca());
                }
            }
            for (Lembrete l : usuario.getLembretesAvulsos()) {
                todos.add(l);
                grupos.add("Sem tratamento");
            }

            if (todos.isEmpty()) {
                System.out.println("  Nenhum lembrete cadastrado.");
            } else {
                String grupoAtual = "";
                for (int i = 0; i < todos.size(); i++) {
                    Lembrete l     = todos.get(i);
                    String grupo   = grupos.get(i);
                    if (!grupo.equals(grupoAtual)) {
                        System.out.println();
                        System.out.println("  >> " + grupo);
                        System.out.println("  " + "-".repeat(54));
                        grupoAtual = grupo;
                    }
                    String caixa   = "CONCLUIDO".equals(l.getStatus()) ? "[x]" : "[ ]";
                    String dataStr = l.getDataHora() != null ? l.getDataHora().format(fmt) : "N/A ";
                    System.out.printf("  %s %2d.  %-32s %s%n",
                            caixa, (i + 1), l.getDescricao(), dataStr);
                }
            }

            System.out.println();
            System.out.println("  " + "-".repeat(54));
            System.out.println("  [numero] Concluir / Reabrir lembrete");
            System.out.println("  [0]      Voltar ao menu");
            System.out.print("  Opcao: ");

            String entrada = scanner.nextLine().trim();
            if ("0".equals(entrada)) return;

            try {
                int idx = Integer.parseInt(entrada) - 1;
                if (idx >= 0 && idx < todos.size()) {
                    Lembrete l = todos.get(idx);
                    if ("CONCLUIDO".equals(l.getStatus())) {
                        l.setStatus("PENDENTE");
                    } else {
                        l.concluir();
                    }
                    try {
                        lembreteDAO.atualizarStatus(l.getIdLembrete(), l.getStatus());
                    } catch (SQLException e) {
                        System.out.println("  Erro ao atualizar status: " + e.getMessage());
                    }
                    // loop recomeça e rerenderiza o checklist
                } else {
                    System.out.println("  Numero invalido. Pressione ENTER.");
                    scanner.nextLine();
                }
            } catch (NumberFormatException e) {
                System.out.println("  Entrada invalida. Pressione ENTER.");
                scanner.nextLine();
            }
        }
    }

    // =========================================================================
    // UTILITARIOS
    // =========================================================================

    private static Tratamento selecionarTratamento(Usuario usuario) {
        List<Tratamento> lista = usuario.getTratamentos();
        if (lista.isEmpty()) {
            System.out.println("  Nenhum tratamento cadastrado.");
            return null;
        }
        System.out.println("  Selecione o tratamento:");
        for (int i = 0; i < lista.size(); i++) {
            System.out.println("    " + (i + 1) + ". " + lista.get(i).getTipoDoenca());
        }
        System.out.print("  Opcao: ");
        int idx = lerInteiro() - 1;
        if (idx < 0 || idx >= lista.size()) {
            System.out.println("  Opcao invalida.");
            return null;
        }
        return lista.get(idx);
    }

    private static LocalDate lerData(String mensagem) {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        while (true) {
            System.out.print(mensagem);
            try {
                return LocalDate.parse(scanner.nextLine().trim(), fmt);
            } catch (DateTimeParseException e) {
                System.out.println("  Formato invalido. Use dd/MM/yyyy.");
            }
        }
    }

    private static LocalTime lerHorario(String mensagem) {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("HH:mm");
        while (true) {
            System.out.print(mensagem);
            try {
                return LocalTime.parse(scanner.nextLine().trim(), fmt);
            } catch (DateTimeParseException e) {
                System.out.println("  Formato invalido. Use HH:mm.");
            }
        }
    }

    private static int lerInteiro() {
        while (true) {
            try {
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.print("  Valor invalido. Tente novamente: ");
            }
        }
    }
}
