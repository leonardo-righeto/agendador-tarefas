package com.leonardorigheto.agendadortarefas.bussiness;

import com.leonardorigheto.agendadortarefas.bussiness.dto.TarefasDTO;
import com.leonardorigheto.agendadortarefas.bussiness.mapper.TarefasConverter;
import com.leonardorigheto.agendadortarefas.infrastructure.entity.TarefasEntity;
import com.leonardorigheto.agendadortarefas.infrastructure.enums.StatusNotificacaoEnum;
import com.leonardorigheto.agendadortarefas.infrastructure.repository.TarefasRepository;
import com.leonardorigheto.agendadortarefas.infrastructure.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.cglib.core.Local;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TarefasService {

    private final TarefasRepository tarefasRepository;
    private final TarefasConverter tarefasConverter;
    private final JwtUtil jwtUtil;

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
                findByDataEventoBetween(dataInicial, dataFinal));
    }

    public List<TarefasDTO> buscaTarefasPorEmail(String token) {
        String email = jwtUtil.extrairEmailDoToken(token.substring(7));
        return tarefasConverter.paraListaTarefasDTO(tarefasRepository.findByEmailUsuario(email));
    }


}
