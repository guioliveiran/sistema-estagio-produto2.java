Sistema de Gestão de Estágio Supervisionado - Produto 2

Aplicação Java feita com JDBC puro.
Não usa Spring, JPA, Hibernate, Laravel, Django, Express, Loopback ou ORM.

Como abrir no IntelliJ:
1. Abra o IntelliJ IDEA.
2. Vá em File > Open.
3. Selecione a pasta sistema-estagio-produto2-ajustado.
4. Configure um SDK Java 17 ou superior.
5. Adicione o mysql-connector-j ao projeto:
   File > Project Structure > Libraries > + > Java > selecione o .jar do conector MySQL.
6. Edite o arquivo src/aplicacao/Conexao.java.
7. Coloque sua senha do MySQL na constante SENHA.
8. Confirme se o schema do banco é mydb.
9. Execute a classe aplicacao.Main.

O que a aplicação permite:
- cadastrar aluno;
- cadastrar instituição concedente;
- cadastrar supervisor;
- cadastrar estágio;
- cadastrar plano de atividades;
- cadastrar termo de compromisso;
- cadastrar apólice e vincular ao estágio;
- cadastrar resultado do estagiário;
- alterar status do estágio;
- acompanhar pendências de documentação;
- executar 10 consultas gerenciais.

Regras implementadas:
- estágio obrigatório deve ter carga horária mínima de 170 horas;
- estágio não muda para Ativo/Em Andamento sem TermoDeCompromisso cadastrado;
- estágio não muda para Ativo/Em Andamento sem Apolice vinculada.

Ajuste feito nesta versão:
- removidos CONCAT, CASE WHEN e COALESCE das consultas;
- removida a classe Leitor/Entrada separada;
- consultas ficaram intermediárias, usando principalmente JOIN, LEFT JOIN, GROUP BY, HAVING, COUNT, SUM, AVG, MIN, MAX, IN, YEAR e MONTH;
- menu sem enfeites com linhas de igual.
