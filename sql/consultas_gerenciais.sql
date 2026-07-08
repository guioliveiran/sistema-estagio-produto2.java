-- Consultas gerenciais do Produto 2
-- Tema: Sistema de Gestão de Estágio Supervisionado
-- Foram evitados: CONCAT, CASE WHEN e COALESCE.

-- 1. Alunos por instituição concedente
SELECT p.nome, p.sobrenome, d.matricula,
       c.razaoSocial AS concedente,
       e.tipoEstagio, e.statusEstagio, e.cargaHoraria
FROM Estagio e
INNER JOIN Discente d ON d.idDiscente = e.idDiscente
INNER JOIN Pessoa p ON p.idPessoa = d.idPessoa
INNER JOIN Concedente c ON c.idConcedente = e.idConcedente
ORDER BY c.razaoSocial, p.nome, p.sobrenome;

-- 2. Instituições concedentes com mais estágios
SELECT c.razaoSocial AS concedente,
       c.tipoConcedente,
       COUNT(e.idEstagio) AS total_estagios,
       COUNT(DISTINCT e.idDiscente) AS total_alunos,
       AVG(e.cargaHoraria) AS media_carga_horaria
FROM Concedente c
INNER JOIN Estagio e ON e.idConcedente = c.idConcedente
GROUP BY c.idConcedente, c.razaoSocial, c.tipoConcedente
HAVING COUNT(e.idEstagio) >= 1
ORDER BY total_estagios DESC, c.razaoSocial;

-- 3. Alunos com estágio obrigatório pendente
SELECT p.nome, p.sobrenome, d.matricula, d.statusMatricula,
       e.statusEstagio, e.cargaHoraria
FROM Discente d
INNER JOIN Pessoa p ON p.idPessoa = d.idPessoa
LEFT JOIN Estagio e ON e.idDiscente = d.idDiscente
                   AND e.tipoEstagio = 'OBRIGATÓRIO'
WHERE d.statusMatricula = 'Ativo'
  AND (e.idEstagio IS NULL OR e.statusEstagio <> 'Concluído')
ORDER BY p.nome, p.sobrenome;

-- 4. Quantidade de estágios por status e tipo
SELECT e.statusEstagio, e.tipoEstagio,
       COUNT(e.idEstagio) AS quantidade,
       MIN(e.cargaHoraria) AS menor_carga,
       MAX(e.cargaHoraria) AS maior_carga,
       AVG(e.cargaHoraria) AS media_carga
FROM Estagio e
GROUP BY e.statusEstagio, e.tipoEstagio
ORDER BY e.statusEstagio, e.tipoEstagio;

-- 5. Documentação pendente por estágio
SELECT e.idEstagio, p.nome, p.sobrenome,
       c.razaoSocial AS concedente,
       tc.idTermoDeCompromisso AS termo,
       e.idApolice AS apolice,
       pa.idPlanoAtividades AS plano_atividades,
       rf.idRelatorioFinal AS relatorio_final
FROM Estagio e
INNER JOIN Discente d ON d.idDiscente = e.idDiscente
INNER JOIN Pessoa p ON p.idPessoa = d.idPessoa
INNER JOIN Concedente c ON c.idConcedente = e.idConcedente
LEFT JOIN TermoDeCompromisso tc ON tc.idEstagio = e.idEstagio
LEFT JOIN PlanoAtividades pa ON pa.idEstagio = e.idEstagio
LEFT JOIN RelatorioFinal rf ON rf.idEstagio = e.idEstagio
WHERE tc.idTermoDeCompromisso IS NULL
   OR e.idApolice IS NULL
   OR pa.idPlanoAtividades IS NULL
   OR rf.idRelatorioFinal IS NULL
ORDER BY p.nome, p.sobrenome;

-- 6. Supervisores com mais alunos acompanhados
SELECT ps.nome, ps.sobrenome,
       COUNT(e.idEstagio) AS total_estagios,
       COUNT(DISTINCT e.idDiscente) AS alunos_acompanhados,
       COUNT(DISTINCT e.idConcedente) AS concedentes_diferentes
FROM Supervisor s
INNER JOIN Pessoa ps ON ps.idPessoa = s.idPessoa
LEFT JOIN Estagio e ON e.idSupervisor = s.idSupervisor
GROUP BY s.idSupervisor, ps.nome, ps.sobrenome
ORDER BY alunos_acompanhados DESC, ps.nome;

-- 7. Distribuição dos estágios por mês e ano
SELECT YEAR(e.dataInicio) AS ano,
       MONTH(e.dataInicio) AS mes_inicio,
       e.tipoEstagio,
       COUNT(e.idEstagio) AS total_estagios,
       SUM(e.cargaHoraria) AS carga_total_prevista
FROM Estagio e
GROUP BY YEAR(e.dataInicio), MONTH(e.dataInicio), e.tipoEstagio
ORDER BY ano DESC, mes_inicio, e.tipoEstagio;

-- 8. Carga horária registrada por estágio
SELECT e.idEstagio, p.nome, p.sobrenome,
       e.cargaHoraria AS carga_prevista,
       SUM(f.horasRealizadas) AS horas_registradas
FROM Estagio e
INNER JOIN Discente d ON d.idDiscente = e.idDiscente
INNER JOIN Pessoa p ON p.idPessoa = d.idPessoa
LEFT JOIN Frequencia f ON f.idEstagio = e.idEstagio
WHERE e.statusEstagio IN ('Solicitado', 'Em Andamento', 'Ativo')
GROUP BY e.idEstagio, p.nome, p.sobrenome, e.cargaHoraria
ORDER BY e.cargaHoraria DESC, p.nome;

-- 9. Estágios aptos para ativação
SELECT e.idEstagio, p.nome, p.sobrenome,
       e.tipoEstagio, e.cargaHoraria,
       tc.idTermoDeCompromisso AS termo,
       e.idApolice AS apolice
FROM Estagio e
INNER JOIN Discente d ON d.idDiscente = e.idDiscente
INNER JOIN Pessoa p ON p.idPessoa = d.idPessoa
INNER JOIN TermoDeCompromisso tc ON tc.idEstagio = e.idEstagio
INNER JOIN Apolice a ON a.idApolice = e.idApolice
WHERE e.statusEstagio = 'Solicitado'
  AND (e.tipoEstagio <> 'OBRIGATÓRIO' OR e.cargaHoraria >= 170)
ORDER BY p.nome, p.sobrenome;

-- 10. Resultados obtidos pelos estagiários
SELECT p.nome, p.sobrenome, d.matricula,
       c.razaoSocial AS concedente,
       e.tipoEstagio,
       a.notaFrequencia,
       a.notaRelatorio,
       a.conceitoFinal,
       a.dataAvaliacao
FROM Avaliacao a
INNER JOIN Estagio e ON e.idEstagio = a.idEstagio
INNER JOIN Discente d ON d.idDiscente = e.idDiscente
INNER JOIN Pessoa p ON p.idPessoa = d.idPessoa
INNER JOIN Concedente c ON c.idConcedente = e.idConcedente
ORDER BY a.dataAvaliacao DESC, p.nome;
