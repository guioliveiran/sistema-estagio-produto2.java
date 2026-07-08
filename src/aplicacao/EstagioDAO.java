package aplicacao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class EstagioDAO {

    public void cadastrarDiscente(String nome, String sobrenome, String cpf, String dataNascimento,
                                  String sexo, String email, int idEndereco, int matricula,
                                  String statusMatricula, int idCurso) {
        String sqlPessoa = "INSERT INTO Pessoa (nome, sobrenome, cpf, dataNascimento, sexo, email, idEndereco) VALUES (?,?,?,?,?,?,?)";
        String sqlDiscente = "INSERT INTO Discente (matricula, statusMatricula, idCurso, idPessoa) VALUES (?,?,?,?)";

        try (Connection conexao = Conexao.abrir()) {
            conexao.setAutoCommit(false);

            int idPessoa;
            try (PreparedStatement comando = conexao.prepareStatement(sqlPessoa, Statement.RETURN_GENERATED_KEYS)) {
                comando.setString(1, nome);
                comando.setString(2, sobrenome);
                comando.setString(3, cpf);
                comando.setString(4, dataNascimento);
                comando.setString(5, sexo);
                comando.setString(6, email);
                comando.setInt(7, idEndereco);
                comando.executeUpdate();
                idPessoa = pegarIdGerado(comando);
            }

            try (PreparedStatement comando = conexao.prepareStatement(sqlDiscente)) {
                comando.setInt(1, matricula);
                comando.setString(2, statusMatricula);
                comando.setInt(3, idCurso);
                comando.setInt(4, idPessoa);
                comando.executeUpdate();
            }

            conexao.commit();
            System.out.println("Aluno cadastrado com sucesso.");
        } catch (SQLException erro) {
            System.out.println("Erro ao cadastrar aluno: " + erro.getMessage());
        }
    }

    public void cadastrarConcedente(String razaoSocial, String cnpj, String tipoConcedente, int idEndereco) {
        String sql = "INSERT INTO Concedente (razaoSocial, cnpj, tipoConcedente, idEndereco) VALUES (?,?,?,?)";

        try (Connection conexao = Conexao.abrir(); PreparedStatement comando = conexao.prepareStatement(sql)) {
            comando.setString(1, razaoSocial);
            comando.setString(2, cnpj);
            comando.setString(3, tipoConcedente);
            comando.setInt(4, idEndereco);
            comando.executeUpdate();
            System.out.println("Instituição concedente cadastrada.");
        } catch (SQLException erro) {
            System.out.println("Erro ao cadastrar concedente: " + erro.getMessage());
        }
    }

    public void cadastrarSupervisor(String nome, String sobrenome, String cpf, String dataNascimento,
                                    String sexo, String email, int idEndereco) {
        String sqlPessoa = "INSERT INTO Pessoa (nome, sobrenome, cpf, dataNascimento, sexo, email, idEndereco) VALUES (?,?,?,?,?,?,?)";
        String sqlSupervisor = "INSERT INTO Supervisor (idPessoa) VALUES (?)";

        try (Connection conexao = Conexao.abrir()) {
            conexao.setAutoCommit(false);

            int idPessoa;
            try (PreparedStatement comando = conexao.prepareStatement(sqlPessoa, Statement.RETURN_GENERATED_KEYS)) {
                comando.setString(1, nome);
                comando.setString(2, sobrenome);
                comando.setString(3, cpf);
                comando.setString(4, dataNascimento);
                comando.setString(5, sexo);
                comando.setString(6, email);
                comando.setInt(7, idEndereco);
                comando.executeUpdate();
                idPessoa = pegarIdGerado(comando);
            }

            try (PreparedStatement comando = conexao.prepareStatement(sqlSupervisor)) {
                comando.setInt(1, idPessoa);
                comando.executeUpdate();
            }

            conexao.commit();
            System.out.println("Supervisor cadastrado com sucesso.");
        } catch (SQLException erro) {
            System.out.println("Erro ao cadastrar supervisor: " + erro.getMessage());
        }
    }

    public void cadastrarEstagio(String tipoEstagio, String dataInicio, String dataFimPrevisto,
                                 String dataFim, int cargaHoraria, int idDiscente,
                                 int idConcedente, int idSupervisor) {
        if (tipoEstagio.equalsIgnoreCase("OBRIGATÓRIO") && cargaHoraria < 170) {
            System.out.println("Cadastro recusado: estágio obrigatório deve ter no mínimo 170 horas.");
            return;
        }

        String sql = """
                INSERT INTO Estagio
                (tipoEstagio, dataInicio, dataFimPrevisto, dataFim, statusEstagio, cargaHoraria, idDiscente, idConcedente, idSupervisor, idApolice)
                VALUES (?,?,?,?,?,?,?,?,?,NULL)
                """;

        try (Connection conexao = Conexao.abrir(); PreparedStatement comando = conexao.prepareStatement(sql)) {
            comando.setString(1, tipoEstagio);
            comando.setString(2, dataInicio);
            comando.setString(3, dataFimPrevisto);
            comando.setString(4, dataFim);
            comando.setString(5, "Solicitado");
            comando.setInt(6, cargaHoraria);
            comando.setInt(7, idDiscente);
            comando.setInt(8, idConcedente);
            comando.setInt(9, idSupervisor);
            comando.executeUpdate();
            System.out.println("Estágio cadastrado como Solicitado.");
        } catch (SQLException erro) {
            System.out.println("Erro ao cadastrar estágio: " + erro.getMessage());
        }
    }

    public void cadastrarPlano(String descricao, String setor, String dataAssinatura, int idEstagio) {
        String sql = "INSERT INTO PlanoAtividades (descricaoAtividades, setorAtuacao, dataAssinatura, idEstagio) VALUES (?,?,?,?)";
        executarAtualizacao(sql, "Plano de atividades cadastrado.", descricao, setor, dataAssinatura, idEstagio);
    }

    public void cadastrarTermo(String dataInicio, String dataFim, String status, String link, int idEstagio) {
        String sql = "INSERT INTO TermoDeCompromisso (dataInicio, dataFim, status, linkTermoCompromisso, idEstagio) VALUES (?,?,?,?,?)";
        executarAtualizacao(sql, "Termo de compromisso cadastrado.", dataInicio, dataFim, status, link, idEstagio);
    }

    public void cadastrarApoliceEVincular(String seguradora, int numero, int idEstagio) {
        String sqlApolice = "INSERT INTO Apolice (nomeSeguradora, numero) VALUES (?,?)";
        String sqlVinculo = "UPDATE Estagio SET idApolice = ? WHERE idEstagio = ?";

        try (Connection conexao = Conexao.abrir()) {
            conexao.setAutoCommit(false);

            int idApolice;
            try (PreparedStatement comando = conexao.prepareStatement(sqlApolice, Statement.RETURN_GENERATED_KEYS)) {
                comando.setString(1, seguradora);
                comando.setInt(2, numero);
                comando.executeUpdate();
                idApolice = pegarIdGerado(comando);
            }

            try (PreparedStatement comando = conexao.prepareStatement(sqlVinculo)) {
                comando.setInt(1, idApolice);
                comando.setInt(2, idEstagio);
                comando.executeUpdate();
            }

            conexao.commit();
            System.out.println("Apólice cadastrada e vinculada ao estágio.");
        } catch (SQLException erro) {
            System.out.println("Erro ao cadastrar apólice: " + erro.getMessage());
        }
    }

    public void cadastrarResultado(double notaFrequencia, double notaRelatorio, String parecer,
                                   String conceito, String dataAvaliacao,
                                   int idCoordenadorEstagio, int idEstagio) {
        String sql = """
                INSERT INTO Avaliacao
                (notaFrequencia, notaRelatorio, parecerCoordenador, conceitoFinal, dataAvaliacao, idCoordenadorEstagio, idEstagio)
                VALUES (?,?,?,?,?,?,?)
                """;
        executarAtualizacao(sql, "Resultado do estagiário cadastrado.", notaFrequencia, notaRelatorio,
                parecer, conceito, dataAvaliacao, idCoordenadorEstagio, idEstagio);
    }

    public void alterarStatus(int idEstagio, String novoStatus) {
        if (novoStatus.equalsIgnoreCase("Ativo") || novoStatus.equalsIgnoreCase("Em Andamento")) {
            if (!podeAtivarEstagio(idEstagio)) {
                return;
            }
            novoStatus = "Em Andamento";
        }

        String sql = "UPDATE Estagio SET statusEstagio = ? WHERE idEstagio = ?";
        try (Connection conexao = Conexao.abrir(); PreparedStatement comando = conexao.prepareStatement(sql)) {
            comando.setString(1, novoStatus);
            comando.setInt(2, idEstagio);
            int linhas = comando.executeUpdate();

            if (linhas == 0) {
                System.out.println("Estágio não encontrado.");
            } else {
                System.out.println("Status do estágio atualizado.");
            }
        } catch (SQLException erro) {
            System.out.println("Erro ao alterar status: " + erro.getMessage());
        }
    }

    private boolean podeAtivarEstagio(int idEstagio) {
        String sql = """
                SELECT e.tipoEstagio, e.cargaHoraria, e.idApolice, tc.idTermoDeCompromisso
                FROM Estagio e
                LEFT JOIN TermoDeCompromisso tc ON tc.idEstagio = e.idEstagio
                WHERE e.idEstagio = ?
                """;

        try (Connection conexao = Conexao.abrir(); PreparedStatement comando = conexao.prepareStatement(sql)) {
            comando.setInt(1, idEstagio);

            try (ResultSet resultado = comando.executeQuery()) {
                if (!resultado.next()) {
                    System.out.println("Status não alterado: estágio não encontrado.");
                    return false;
                }

                String tipo = resultado.getString("tipoEstagio");
                int carga = resultado.getInt("cargaHoraria");
                Object apolice = resultado.getObject("idApolice");
                Object termo = resultado.getObject("idTermoDeCompromisso");

                if (tipo.equalsIgnoreCase("OBRIGATÓRIO") && carga < 170) {
                    System.out.println("Status não alterado: estágio obrigatório precisa ter pelo menos 170 horas.");
                    return false;
                }

                if (termo == null) {
                    System.out.println("Status não alterado: cadastre o Termo de Compromisso antes de ativar.");
                    return false;
                }

                if (apolice == null) {
                    System.out.println("Status não alterado: vincule uma Apólice antes de ativar.");
                    return false;
                }

                return true;
            }
        } catch (SQLException erro) {
            System.out.println("Erro ao conferir regras do estágio: " + erro.getMessage());
            return false;
        }
    }

    private void executarAtualizacao(String sql, String mensagem, Object... valores) {
        try (Connection conexao = Conexao.abrir(); PreparedStatement comando = conexao.prepareStatement(sql)) {
            for (int i = 0; i < valores.length; i++) {
                comando.setObject(i + 1, valores[i]);
            }
            comando.executeUpdate();
            System.out.println(mensagem);
        } catch (SQLException erro) {
            System.out.println("Erro: " + erro.getMessage());
        }
    }

    private int pegarIdGerado(PreparedStatement comando) throws SQLException {
        try (ResultSet resultado = comando.getGeneratedKeys()) {
            if (resultado.next()) {
                return resultado.getInt(1);
            }
        }
        throw new SQLException("O banco não retornou o código gerado.");
    }
}
