package ca.gc.aafc.seqdb.api.service;

import ca.gc.aafc.seqdb.api.dto.MolecularAnalysisRunItemDto;
import ca.gc.aafc.seqdb.api.dto.QualityControlDto;
import ca.gc.aafc.dina.messaging.message.DocumentOperationType;
import ca.gc.aafc.dina.messaging.EntityChanged;
import ca.gc.aafc.dina.messaging.DinaEventPublisher;
import lombok.NonNull;

import org.springframework.stereotype.Service;
import org.springframework.validation.SmartValidator;

import ca.gc.aafc.dina.jpa.BaseDAO;
import ca.gc.aafc.dina.service.MessageProducingService;
import ca.gc.aafc.dina.util.UUIDHelper;
import ca.gc.aafc.seqdb.api.entities.QualityControl;
import ca.gc.aafc.seqdb.api.validation.QualityControlVocabularyValidator;

@Service
public class QualityControlService extends MessageProducingService<QualityControl> {

  private final QualityControlVocabularyValidator qualityControlVocabularyValidator;

  public QualityControlService(
    @NonNull BaseDAO baseDAO,
    QualityControlVocabularyValidator qualityControlVocabularyValidator,
    @NonNull SmartValidator sv,
    DinaEventPublisher<EntityChanged> eventPublisher) {
    super(baseDAO, sv, QualityControlDto.TYPENAME, eventPublisher);
    this.qualityControlVocabularyValidator = qualityControlVocabularyValidator;
  }

  @Override
  protected void preCreate(QualityControl entity) {
    entity.setUuid(UUIDHelper.generateUUIDv7());
  }

  @Override
  protected void triggerEvent(QualityControl persisted, DocumentOperationType op) {
    // documents already embedding this quality control need to be updated
    if (op == DocumentOperationType.UPDATE) {
      super.triggerEvent(persisted, op);
    }

    // the indexed run item embeds the quality control (reverse relationship), so it needs to be refreshed
    if (persisted.getMolecularAnalysisRunItem() != null) {
      publishEvent(EntityChanged.builder()
        .op(DocumentOperationType.REFRESH)
        .resourceType(MolecularAnalysisRunItemDto.TYPENAME)
        .uuid(persisted.getMolecularAnalysisRunItem().getUuid())
        .build());
    }
  }

  @Override
  public void validateBusinessRules(QualityControl entity) {
    applyBusinessRule(entity, qualityControlVocabularyValidator);
  }

}
