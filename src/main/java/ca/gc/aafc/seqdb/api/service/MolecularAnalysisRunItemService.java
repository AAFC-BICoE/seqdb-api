package ca.gc.aafc.seqdb.api.service;

import ca.gc.aafc.seqdb.api.dto.MolecularAnalysisRunItemDto;
import java.util.UUID;
import lombok.NonNull;

import org.springframework.stereotype.Service;
import org.springframework.validation.SmartValidator;

import ca.gc.aafc.dina.jpa.BaseDAO;
import ca.gc.aafc.dina.messaging.DinaEventPublisher;
import ca.gc.aafc.dina.messaging.EntityChanged;
import ca.gc.aafc.dina.messaging.message.DocumentOperationType;
import ca.gc.aafc.dina.service.MessageProducingService;
import ca.gc.aafc.seqdb.api.dto.RunSummaryDto;
import ca.gc.aafc.seqdb.api.entities.MolecularAnalysisRunItem;

@Service
public class MolecularAnalysisRunItemService extends MessageProducingService<MolecularAnalysisRunItem> {

  public static final String MESSAGE_TYPENAME = MolecularAnalysisRunItemDto.TYPENAME;

  public MolecularAnalysisRunItemService(
    @NonNull BaseDAO baseDAO,
    @NonNull SmartValidator sv,
    DinaEventPublisher<EntityChanged> eventPublisher) {
    super(baseDAO, sv, MESSAGE_TYPENAME, eventPublisher);
  }

  @Override
  protected void preCreate(MolecularAnalysisRunItem entity) {
    entity.setUuid(UUID.randomUUID());
  }

  @Override
  protected void triggerEvent(MolecularAnalysisRunItem persisted, DocumentOperationType op) {
    // the item itself is indexed
    super.triggerEvent(persisted, op);

    // the run summary of the run is also affected
    if (persisted.getRun() != null) {
      EntityChanged event = EntityChanged.builder()
        .op(DocumentOperationType.UPDATE)
        .resourceType(RunSummaryDto.TYPENAME)
        .uuid(persisted.getRun().getUuid())
        .build();

      publishEvent(event);
    }
  }
}
