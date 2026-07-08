package aplicacao;

import java.util.Scanner;

public class Main {
    private static final Scanner teclado = new Scanner(System.in);
    private static final EstagioDAO estagioDAO = new EstagioDAO();
    private static final ConsultaDAO consultaDAO = new ConsultaDAO();

    public static void main(String[] args) {
        System.out.println("Sistema de Gestão de Estágio Supervisionado");
        System.out.println("Aplicação Java com JDBC puro");

        int opcao;
        do {
            mostrarMenuPrincipal();
            opcao = lerInteiro("Escolha uma opção");

            switch (opcao) {
                case 1:
                    menuCadastros();
                    break;
                case 2:
                    menuAcompanhamento();
                    break;
                case 3:
                    menuConsultas();
                    break;
                case 0:
                    System.out.println("Aplicação encerrada.");
                    break;
                default:
                    System.out.println("Opção inválida.");
            }
        } while (opcao != 0);
    }

    private static void mostrarMenuPrincipal() {
        System.out.println();
        System.out.println("Menu principal");
        System.out.println("1. Cadastros");
        System.out.println("2. Acompanhamento do estágio");
        System.out.println("3. Consultas gerenciais");
        System.out.println("0. Sair");
    }

    private static void menuCadastros() {
        System.out.println();
        System.out.println("Cadastros");
        System.out.println("1. Aluno");
        System.out.println("2. Instituição concedente");
        System.out.println("3. Supervisor");
        System.out.println("4. Estágio");
        System.out.println("5. Plano de atividades");
        System.out.println("6. Termo de compromisso");
        System.out.println("7. Apólice");
        System.out.println("8. Resultado do estagiário");
        System.out.println("0. Voltar");

        int opcao = lerInteiro("Escolha uma opção");

        switch (opcao) {
            case 1:
                cadastrarAluno();
                break;
            case 2:
                cadastrarConcedente();
                break;
            case 3:
                cadastrarSupervisor();
                break;
            case 4:
                cadastrarEstagio();
                break;
            case 5:
                cadastrarPlano();
                break;
            case 6:
                cadastrarTermo();
                break;
            case 7:
                cadastrarApolice();
                break;
            case 8:
                cadastrarResultado();
                break;
            case 0:
                break;
            default:
                System.out.println("Opção inválida.");
        }
    }

    private static void menuAcompanhamento() {
        System.out.println();
        System.out.println("Acompanhamento do estágio");
        System.out.println("1. Alterar status do estágio");
        System.out.println("2. Ver estágios com documentação pendente");
        System.out.println("3. Ver estágios aptos para ativação");
        System.out.println("0. Voltar");

        int opcao = lerInteiro("Escolha uma opção");

        switch (opcao) {
            case 1:
                int idEstagio = lerInteiro("ID do estágio");
                String novoStatus = lerTexto("Novo status");
                estagioDAO.alterarStatus(idEstagio, novoStatus);
                break;
            case 2:
                consultaDAO.executarConsulta(5);
                break;
            case 3:
                consultaDAO.executarConsulta(9);
                break;
            case 0:
                break;
            default:
                System.out.println("Opção inválida.");
        }
    }

    private static void menuConsultas() {
        System.out.println();
        System.out.println("Consultas gerenciais");
        System.out.println("1. Alunos por instituição concedente");
        System.out.println("2. Instituições com mais estágios");
        System.out.println("3. Alunos com estágio obrigatório pendente");
        System.out.println("4. Quantidade de estágios por status e tipo");
        System.out.println("5. Documentação pendente por estágio");
        System.out.println("6. Supervisores com mais alunos acompanhados");
        System.out.println("7. Distribuição dos estágios por mês e ano");
        System.out.println("8. Carga horária registrada por estágio");
        System.out.println("9. Estágios aptos para ativação");
        System.out.println("10. Resultados obtidos pelos estagiários");
        System.out.println("0. Voltar");

        int opcao = lerInteiro("Escolha uma consulta");

        if (opcao >= 1 && opcao <= 10) {
            consultaDAO.executarConsulta(opcao);
        } else if (opcao != 0) {
            System.out.println("Opção inválida.");
        }
    }

    private static void cadastrarAluno() {
        String nome = lerTexto("Nome");
        String sobrenome = lerTexto("Sobrenome");
        String cpf = lerTexto("CPF");
        String dataNascimento = lerTexto("Data de nascimento [AAAA-MM-DD]");
        String sexo = lerTexto("Sexo");
        String email = lerTexto("E-mail");
        int idEndereco = lerInteiro("ID do endereço já cadastrado");
        int matricula = lerInteiro("Matrícula");
        String statusMatricula = lerTexto("Status da matrícula");
        int idCurso = lerInteiro("ID do curso");

        estagioDAO.cadastrarDiscente(nome, sobrenome, cpf, dataNascimento, sexo, email,
                idEndereco, matricula, statusMatricula, idCurso);
    }

    private static void cadastrarConcedente() {
        String razaoSocial = lerTexto("Razão social");
        String cnpj = lerTexto("CNPJ");
        String tipo = lerTexto("Tipo da concedente");
        int idEndereco = lerInteiro("ID do endereço já cadastrado");

        estagioDAO.cadastrarConcedente(razaoSocial, cnpj, tipo, idEndereco);
    }

    private static void cadastrarSupervisor() {
        String nome = lerTexto("Nome");
        String sobrenome = lerTexto("Sobrenome");
        String cpf = lerTexto("CPF");
        String dataNascimento = lerTexto("Data de nascimento [AAAA-MM-DD]");
        String sexo = lerTexto("Sexo");
        String email = lerTexto("E-mail");
        int idEndereco = lerInteiro("ID do endereço já cadastrado");

        estagioDAO.cadastrarSupervisor(nome, sobrenome, cpf, dataNascimento, sexo, email, idEndereco);
    }

    private static void cadastrarEstagio() {
        String tipo = lerTexto("Tipo [OBRIGATÓRIO/NÃO OBRIGATÓRIO]");
        String dataInicio = lerTexto("Data de início [AAAA-MM-DD]");
        String dataFimPrevisto = lerTexto("Data final prevista [AAAA-MM-DD]");
        String dataFim = lerTexto("Data final real [deixe vazio se não tiver]");
        if (dataFim.isBlank()) {
            dataFim = null;
        }
        int carga = lerInteiro("Carga horária prevista");
        int idDiscente = lerInteiro("ID do aluno/discente");
        int idConcedente = lerInteiro("ID da concedente");
        int idSupervisor = lerInteiro("ID do supervisor");

        estagioDAO.cadastrarEstagio(tipo, dataInicio, dataFimPrevisto, dataFim,
                carga, idDiscente, idConcedente, idSupervisor);
    }

    private static void cadastrarPlano() {
        String descricao = lerTexto("Descrição das atividades");
        String setor = lerTexto("Setor de atuação");
        String dataAssinatura = lerTexto("Data de assinatura [AAAA-MM-DD]");
        int idEstagio = lerInteiro("ID do estágio");

        estagioDAO.cadastrarPlano(descricao, setor, dataAssinatura, idEstagio);
    }

    private static void cadastrarTermo() {
        String dataInicio = lerTexto("Data de início [AAAA-MM-DD]");
        String dataFim = lerTexto("Data final [AAAA-MM-DD]");
        String status = lerTexto("Status do termo");
        String link = lerTexto("Link ou identificação do termo");
        int idEstagio = lerInteiro("ID do estágio");

        estagioDAO.cadastrarTermo(dataInicio, dataFim, status, link, idEstagio);
    }

    private static void cadastrarApolice() {
        String seguradora = lerTexto("Nome da seguradora");
        int numero = lerInteiro("Número da apólice");
        int idEstagio = lerInteiro("ID do estágio para vincular");

        estagioDAO.cadastrarApoliceEVincular(seguradora, numero, idEstagio);
    }

    private static void cadastrarResultado() {
        double notaFrequencia = lerDecimal("Nota de frequência");
        double notaRelatorio = lerDecimal("Nota do relatório");
        String parecer = lerTexto("Parecer do coordenador");
        String conceito = lerTexto("Conceito final");
        String dataAvaliacao = lerTexto("Data da avaliação [AAAA-MM-DD]");
        int idCoordenador = lerInteiro("ID do coordenador de estágio");
        int idEstagio = lerInteiro("ID do estágio");

        estagioDAO.cadastrarResultado(notaFrequencia, notaRelatorio, parecer,
                conceito, dataAvaliacao, idCoordenador, idEstagio);
    }

    private static String lerTexto(String mensagem) {
        System.out.print(mensagem + ": ");
        return teclado.nextLine().trim();
    }

    private static int lerInteiro(String mensagem) {
        while (true) {
            try {
                return Integer.parseInt(lerTexto(mensagem));
            } catch (NumberFormatException erro) {
                System.out.println("Informe um número inteiro válido.");
            }
        }
    }

    private static double lerDecimal(String mensagem) {
        while (true) {
            try {
                String texto = lerTexto(mensagem).replace(',', '.');
                return Double.parseDouble(texto);
            } catch (NumberFormatException erro) {
                System.out.println("Informe um número válido.");
            }
        }
    }
}
