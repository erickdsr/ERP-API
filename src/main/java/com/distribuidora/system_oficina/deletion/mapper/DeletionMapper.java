package com.distribuidora.system_oficina.deletion.mapper;

import com.distribuidora.system_oficina.deletion.DeletionReportDTO;
import com.distribuidora.system_oficina.deletion.DeletionResultDTO;
import com.distribuidora.system_oficina.deletion.enums.DeletionMode;
import com.distribuidora.system_oficina.deletion.enums.DeletionResource;
import java.util.Map;
import org.springframework.stereotype.Component;

@Component
public class DeletionMapper {

    public DeletionReportDTO toReport(DeletionResource resource, Long id, Map<String, Long> dependencies) {
        boolean canDelete = dependencies.values().stream().noneMatch(count -> count > 0);
        return new DeletionReportDTO(resource.name(), id, !canDelete, canDelete, Map.copyOf(dependencies));
    }

    public DeletionResultDTO toResult(
            DeletionResource resource, Long id, DeletionMode mode, DeletionReportDTO report) {
        boolean softDelete = mode == DeletionMode.SOFT_DELETE;
        return new DeletionResultDTO(
                resource.name(),
                id,
                mode,
                label(resource) + (softDelete ? " desativado com sucesso." : " excluído com sucesso."),
                softDelete ? "O histórico foi preservado." : "Nenhum vínculo histórico foi encontrado.",
                report);
    }

    private String label(DeletionResource resource) {
        return switch (resource) {
            case CATEGORY -> "Categoria";
            case CLIENT -> "Cliente";
            case EMPLOYEE -> "Funcionário";
            case PRODUCT -> "Produto";
            case SUPPLIER -> "Fornecedor";
        };
    }
}
