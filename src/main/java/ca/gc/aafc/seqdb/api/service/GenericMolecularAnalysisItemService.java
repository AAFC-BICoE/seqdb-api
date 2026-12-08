package ca.gc.aafc.seqdb.api.service;

import ca.gc.aafc.seqdb.api.dto.GenericMolecularAnalysisItemDto;
import ca.gc.aafc.seqdb.api.dto.MolecularAnalysisRunItemDto;
import org.springframework.stereotype.Service;
import org.springframework.validation.SmartValidator;

import ca.gc.aafc.dina.jpa.BaseDAO;
import ca.gc.aafc.dina.messaging.DinaEventPublisher;
import ca.gc.aafc.dina.messaging.EntityChanged;
import ca.gc.aafc.dina.messaging.message.DocumentOperationType;
import ca.gc.aafc.dina.service.MessageProducingService;
import ca.gc.aafc.seqdb.api.entities.GenericMolecularAnalysisItem;

import java.util.UUID;
import lombok.NonNull;

@Service
public class GenericMolecularAnalysisItemService extends MessageProducingService<GenericMolecularAnalysisItem> {

  public static final String MATERIAL_SAMPLE_TYPENAME = "material-sample";

  public GenericMolecularAnalysisItemService(
    @NonNull BaseDAO baseDAO, DinaEventPublisher<EntityChanged> eventPublisher, @NonNull SmartValidator sv) {
    super(baseDAO, sv, GenericMolecularAnalysisItemDto.TYPENAME, eventPublisher);
  }

  @Override
  protected void preCreate(GenericMolecularAnalysisItem entity) {
    entity.setUuid(UUID.randomUUID());
  }

  @Override
  protected void triggerEvent(GenericMolecularAnalysisItem persisted, DocumentOperationType op) {
    // documents already embedding this item need to be updated
    if (op == DocumentOperationType.UPDATE) {
      super.triggerEvent(persisted, op);
    }

    if (persisted.getMaterialSample() != null) {
      publishRefresh(MATERIAL_SAMPLE_TYPENAME, persisted.getMaterialSample());
    }

    // the indexed run item embeds the item (reverse relationship), so it needs to be refreshed
    if (persisted.getMolecularAnalysisRunItem() != null) {
      publishRefresh(MolecularAnalysisRunItemDto.TYPENAME, persisted.getMolecularAnalysisRunItem().getUuid());
    }
  }

  private void publishRefresh(String resourceType, UUID uuid) {
    publishEvent(EntityChanged.builder()
      .op(DocumentOperationType.REFRESH)
      .resourceType(resourceType)
      .uuid(uuid)
      .build());
  }

}
