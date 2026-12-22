package com.leonardorigheto.agendadortarefas.bussiness;

import com.leonardorigheto.agendadortarefas.bussiness.dto.TarefasDTO;
import com.leonardorigheto.agendadortarefas.bussiness.mapper.TarefaUpdateCoverter;
import com.leonardorigheto.agendadortarefas.bussiness.mapper.TarefasConverter;
import com.leonardorigheto.agendadortarefas.infrastructure.entity.TarefasEntity;
import com.leonardorigheto.agendadortarefas.infrastructure.enums.StatusNotificacaoEnum;
import com.leonardorigheto.agendadortarefas.infrastructure.exceptions.ResourceNotFoundException;
import com.leonardorigheto.agendadortarefas.infrastructure.repository.TarefasRepository;
import com.leonardorigheto.agendadortarefas.infrastructure.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.client.ResourceAccessException;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TarefasService {

    private final TarefasRepository tarefasRepository;
    private final TarefasConverter tarefasConverter;
    private final JwtUtil jwtUtil;
    private final TarefaUpdateCoverter tarefaUpdateCoverter;

    public TarefasDTO gravarTarefa(String token, TarefasDTO dto) {
        String email = jwtUtil.extrairEmailDoToken(token.substring(7));
        dto.setEmailUsuario(email);
        dto.setDataCriacao(LocalDateTime.now());
        dto.setStatusNotificacaoEnum(StatusNotificacaoEnum.PENDENTE);
        TarefasEntity entity = tarefasConverter.paraTarefaEntity(dto);

        return tarefasConverter.paraTarefaDTO(tarefasRepository.save(entity));
    }

    public List<TarefasDTO> buscaTarefasPorPeriodo(LocalDateTime dataInicial,
                                                   LocalDateTime dataFinal) {
        return tarefasConverter.paraListaTarefasDTO(tarefasRepository.
                findByDataEventoBetweenAndStatusNotificacaoEnum(dataInicial, dataFinal,
                        StatusNotificacaoEnum.PENDENTE));
    }

    public List<TarefasDTO> buscaTarefasPorEmail(String token) {
        String email = jwtUtil.extrairEmailDoToken(token.substring(7));
        return tarefasConverter.paraListaTarefasDTO(tarefasRepository.findByEmailUsuario(email));
    }

    public void deletarTarefaPorId(String id) {
        tarefasRepository.deleteById(id);
    }

    public TarefasDTO alteraStatus(StatusNotificacaoEnum status, String id) {
        try {
            TarefasEntity entity = tarefasRepository.findById(id).orElseThrow(() ->
                    new ResourceNotFoundException("Tarefa não encontrada " + id));
            entity.setStatusNotificacaoEnum(status);
            return tarefasConverter.paraTarefaDTO(tarefasRepository.save(entity));

        } catch (ResourceNotFoundException ex) {
            throw new ResourceAccessException("Erro ao alterar o status da tarefa " + ex.getCause());
        }
    }

    public TarefasDTO updateTarefas(TarefasDTO dto, String id) {
        try {
            TarefasEntity entity = tarefasRepository.findById(id).orElseThrow(() ->
                    new ResourceNotFoundException("Tarefa não encontrada " + id));
            tarefaUpdateCoverter.updateTarefas(dto, entity);
            return tarefasConverter.paraTarefaDTO(tarefasRepository.save(entity));
        } catch (ResourceNotFoundException ex) {
            throw new ResourceAccessException("Erro ao alterar o status da tarefa " + ex.getCause());
        }
    }
}
