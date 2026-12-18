
package plataforma.service;

import plataforma.dto.DesempenhoTurmaResponse;
import plataforma.dto.SituacaoAtividadeResponse;

import plataforma.entidades.Atividade;
import plataforma.entidades.Estudante;
import plataforma.entidades.Turma;

import plataforma.repositorio.AtividadeRepository;
import plataforma.repositorio.TurmaRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import java.text.NumberFormat;
import java.util.Comparator;
import java.util.Locale;

@Service
public class ExportacaoService {

    private final TurmaRepository turmas;
    private final AtividadeRepository atividades;
    private final DesempenhoTurmaService desempenho;
    private final CsvService csv;

    private static final DateTimeFormatter FORMATO_DATA =
        DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    public ExportacaoService(
            TurmaRepository turmas,
            AtividadeRepository atividades,
            DesempenhoTurmaService desempenho,
            CsvService csv) {

        this.turmas = turmas;
        this.atividades = atividades;
        this.desempenho = desempenho;
        this.csv = csv;
    }

    
    @Transactional(readOnly = true)
    public byte[] exportarTurma(
            Long turmaId,
            Long professorId) {

        Turma turma = buscarTurmaDoProfessor(
            turmaId,
            professorId
        );

        return gerarCsv(turma, null);
    }

    
    @Transactional(readOnly = true)
    public byte[] exportarAtividade(
            Long atividadeId,
            Long professorId) {

        Atividade atividade = atividades
            .findById(atividadeId)
            .orElseThrow(() ->
                new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Atividade não encontrada"
                )
            );

        Turma turma = buscarTurmaDoProfessor(
            atividade.turma.id,
            professorId
        );

        return gerarCsv(turma, atividadeId);
    }

    // Gerar conteúdo para turma ou atividade
    private byte[] gerarCsv(
            Turma turma,
            Long atividadeId) {

        StringBuilder arquivo = csv.criarArquivo();

        
        csv.adicionarLinha(
            arquivo,
            "Estudante",
            "Matrícula",
            "Atividade",
            "Quantidade de submissões",
            "Última submissão ID",
            "Data da última submissão",
            "Versão",
            "Status",
            "Nota"
        );

        
        var estudantes = turma.estudantes.stream()
            .sorted(
                Comparator.comparing(
                    (Estudante e) -> e.nome,
                    Comparator.nullsLast(
                        String.CASE_INSENSITIVE_ORDER
                    )
                )
            )
            .toList();

        for (Estudante estudante : estudantes) {

            
            DesempenhoTurmaResponse resultado =
                desempenho.consultar(
                    turma.id,
                    estudante.id
                );

            for (SituacaoAtividadeResponse situacao :
                    resultado.atividades()) {

                // Na exportação de atividade,
                // ignorar as demais atividades
                if (atividadeId != null &&
                    !atividadeId.equals(
                        situacao.atividadeId())) {

                    continue;
                }

                adicionarResultado(
                    arquivo,
                    estudante,
                    situacao
                );
            }
        }

        return csv.gerarArquivo(arquivo);
    }

    
    private void adicionarResultado(
            StringBuilder arquivo,
            Estudante estudante,
            SituacaoAtividadeResponse situacao) {

        String status = situacao.statusUltimaSubmissao() == null
            ? "SEM_SUBMISSAO"
            : situacao.statusUltimaSubmissao().name();

        csv.adicionarLinha(
            arquivo,
            estudante.nome,
            estudante.matricula,
            situacao.atividadeTitulo(),
            situacao.quantidadeSubmissoes(),
            situacao.ultimaSubmissaoId(),
            formatarData(situacao.dataUltimaSubmissao()),
            situacao.ultimaVersao(),
            status,
            formatarNota(situacao.nota())
        );
    }

    
    private String formatarData(LocalDateTime data) {

        if (data == null) {
            return "";
        }

        return data.format(FORMATO_DATA);
    }

    
    private String formatarNota(Double nota) {

        if (nota == null) {
            return "";
        }

        NumberFormat formato =
            NumberFormat.getNumberInstance(
                Locale.forLanguageTag("pt-BR")
            );

        formato.setGroupingUsed(false);
        formato.setMinimumFractionDigits(2);
        formato.setMaximumFractionDigits(2);

        return formato.format(nota);
    }

    
    private Turma buscarTurmaDoProfessor(
            Long turmaId,
            Long professorId) {

        Turma turma = turmas
            .findById(turmaId)
            .orElseThrow(() ->
                new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Turma não encontrada"
                )
            );

        if (turma.professorResponsavel == null ||
            !turma.professorResponsavel.id
                .equals(professorId)) {

            throw new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "Professor não é responsável pela turma"
            );
        }

        return turma;
    }
}

