package com.leonardorigheto.agendadortarefas.bussiness.mapper;

import com.leonardorigheto.agendadortarefas.bussiness.dto.TarefasDTO;
import com.leonardorigheto.agendadortarefas.infrastructure.entity.TarefasEntity;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.springframework.stereotype.Component;

@Mapper(componentModel = "spring", nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface TarefaUpdateCoverter {

    void updateTarefas(TarefasDTO dto, @MappingTarget TarefasEntity entity);
}
