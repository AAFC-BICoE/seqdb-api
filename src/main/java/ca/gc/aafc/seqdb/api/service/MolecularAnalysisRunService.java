package ca.gc.aafc.seqdb.api.service;

import ca.gc.aafc.dina.messaging.message.DocumentOperationType;
import ca.gc.aafc.seqdb.api.dto.MolecularAnalysisRunDto;
import org.springframework.stereotype.Service;
import org.springframework.validation.SmartValidator;

import ca.gc.aafc.dina.jpa.BaseDAO;
import ca.gc.aafc.dina.messaging.DinaEventPublisher;
import ca.gc.aafc.dina.messaging.EntityChanged;
import ca.gc.aafc.dina.service.MessageProducingService;
import ca.gc.aafc.seqdb.api.dto.RunSummaryDto;
import ca.gc.aafc.seqdb.api.entities.MolecularAnalysisRun;

import java.util.UUID;
import lombok.NonNull;

@Service
public class MolecularAnalysisRunService extends MessageProducingService<MolecularAnalysisRun> {

  public static final String MESSAGE_TYPENAME = MolecularAnalysisRunDto.TYPENAME;

  public MolecularAnalysisRunService(
    @NonNull BaseDAO baseDAO,
    @NonNull SmartValidator sv,
    DinaEventPublisher<EntityChanged> eventPublisher) {
    super(baseDAO, sv, MESSAGE_TYPENAME, eventPublisher);
  }

  @Override
  protected void preCreate(MolecularAnalysisRun entity) {
    entity.setUuid(UUID.randomUUID());
  }

  @Override
  protected void triggerEvent(MolecularAnalysisRun persisted, DocumentOperationType op) {
    // the run is embedded in the indexed run items
    super.triggerEvent(persisted, op);

    publishEvent(EntityChanged.builder()
      .op(op)
      .resourceType(RunSummaryDto.TYPENAME)
      .uuid(persisted.getUuid())
      .build());
  }

}
